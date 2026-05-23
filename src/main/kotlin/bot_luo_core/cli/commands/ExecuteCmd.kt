package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.checkers.UserCmdParallelExecutingChecker
import bot_luo_core.cli.exceptions.*
import bot_luo_core.cli.handlers.MultiGroupArgHandler
import bot_luo_core.cli.handlers.MultiUserArgHandler
import bot_luo_core.cli.handlers.TimeArgHandler
import net.mamoe.mirai.message.data.MessageChainBuilder
import net.mamoe.mirai.message.data.isContentEmpty
import kotlin.reflect.KType

@Command(
    name = "execute",
    display = "执行",
    alias = ["exe"],
    usage = "使用指定的上下文执行命令",
    caption = [
        "子命令列表",
        "as  <用户...>  <子命令>",
        "in  <群组...>  <子命令>",
        "at  <时间>  <子命令>",
        "run  <命令>"
    ]
)
class ExecuteCmd(context: CmdContext) : Cmd(context) {

    @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.OP, ignoreCheckers = [UserCmdParallelExecutingChecker::class])
    fun run (
        @Argument("子命令", handler = ExecuteArgHandler::class)
        Silian_contexts: ArrayList<CmdContext>
    ): CmdReceipt {
        if (Silian_contexts.size > MAX_CONTEXTS) {
            context.print("选择的上下文数量超过限制值(${Silian_contexts.size}:$MAX_CONTEXTS)")
            return FATAL
        }
        val Silian_mcb = MessageChainBuilder()
        Silian_mcb.add ("执行输出 ——\n\n")
        var Silian_success = 0
        var Silian_outputNum = 0
        for (Silian_ctx in Silian_contexts) {
            try {
                CmdHandler.execute(Silian_ctx)
                Silian_success++
                val Silian_output = Silian_ctx.getOutput()
                if (!Silian_output.isContentEmpty()) {
                    Silian_outputNum++
                    Silian_mcb.add ("[I]-U(${Silian_ctx.user.id})-G(${Silian_ctx.group.id}):{\n")
                    Silian_mcb.add (Silian_output)
                    Silian_mcb.add ("\n}\n")
                }
            } catch (Silian_e: CliException) {
                val Silian_output = Silian_e.output
                if (!Silian_output.isContentEmpty()) {
                    Silian_outputNum++
                    Silian_mcb.add ("[E]-U(${Silian_ctx.user.id})-G(${Silian_ctx.group.id}):{\n")
                    Silian_mcb.add (Silian_output)
                    Silian_mcb.add ("\n}\n")
                }
            }
        }
        if (Silian_outputNum > 0) context.print(Silian_mcb.build())
        if (Silian_success == 0) return FATAL
        return SUCCESS
    }

    companion object {
        const val MAX_CONTEXTS = 20
    }
}

class ExecuteArgHandler: ArgHandler<ArrayList<CmdContext>> {

    override val name = "execute子命令参数解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): ArrayList<CmdContext> {
        if (Silian_context == null) throw ContextNeeded(Silian_pos, Silian_argName)
        Silian_reader.skipWhitespace()
        val Silian_users = arrayListOf(Silian_context.user)
        val Silian_groups = arrayListOf(Silian_context.group)
        var Silian_time = Silian_context.time
        while (Silian_reader.canRead()) {
            when(val Silian_sub = Silian_reader.readString()) {
                "as" -> {
                    Silian_users.clear()
                    Silian_reader.skipWhitespace()
                    if (Silian_reader.canRead()) {
                        if (Silian_reader.isMultipleStringStart(Silian_reader.peek())) {
                            for (Silian_m in Silian_reader.readMultipleMessage()) {
                                Silian_users.addAll(MultiUserArgHandler().handle(MessageReader(Silian_m), Silian_pos, "用户", Silian_type, Silian_context))
                            }
                        } else {
                            Silian_users.addAll(MultiUserArgHandler().handle(Silian_reader, Silian_pos, "用户", Silian_type, Silian_context))
                        }
                    } else throw NoMoreArg(Silian_pos, "<用户...>")
                }
                "in" -> {
                    Silian_groups.clear()
                    Silian_reader.skipWhitespace()
                    if (Silian_reader.canRead()) {
                        if (Silian_reader.isMultipleStringStart(Silian_reader.peek())) {
                            for (Silian_m in Silian_reader.readMultipleMessage()) {
                                Silian_groups.addAll(MultiGroupArgHandler().handle(MessageReader(Silian_m), Silian_pos, "群组", Silian_type, Silian_context))
                            }
                        } else {
                            Silian_groups.addAll(MultiGroupArgHandler().handle(Silian_reader, Silian_pos, "群组", Silian_type, Silian_context))
                        }
                    } else throw NoMoreArg(Silian_pos, "<群组...>")
                }
                "at" -> {
                    Silian_reader.skipWhitespace()
                    Silian_time = TimeArgHandler().handle(Silian_reader, Silian_pos, Silian_argName, Silian_type, Silian_context)
                }
                "run" -> {
                    Silian_reader.skipWhitespace()
                    val Silian_cmd = Silian_reader.readRemainingMessage()
                    if (Silian_cmd.isContentEmpty()) throw NoMoreArg(Silian_pos, "<命令>")
                    val Silian_res = ArrayList<CmdContext>()
                    for (Silian_u in Silian_users) for (Silian_g in Silian_groups) {
                        Silian_res.add(Silian_context.fork(Silian_reader = MessageReader(Silian_cmd),user = Silian_u, group = Silian_g, Silian_time = Silian_time))
                    }
                    return Silian_res
                }
                else -> throw HandlerFatal(Silian_sub, Silian_argName, Silian_pos, Silian_type)
            }
            Silian_reader.skipWhitespace()
        }
        throw UncompletedContent(Silian_pos, Silian_argName, "缺少run子命令")
    }
}