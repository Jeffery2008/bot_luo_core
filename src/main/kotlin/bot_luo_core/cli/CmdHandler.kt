package bot_luo_core.cli

import bot_luo_core.bot.VirtualMessageEvent
import bot_luo_core.cli.Checker.Companion.order
import bot_luo_core.cli.commands.DumpFileCmd
import bot_luo_core.cli.exceptions.*
import bot_luo_core.data.*
import bot_luo_core.data.Config.CMD_PREFIX
import bot_luo_core.data.Config.MAX_OUTPUT_LEN
import bot_luo_core.util.Logger
import bot_luo_core.util.Text.firstNotWhitespace
import bot_luo_core.util.Text.limitEnd
import bot_luo_core.util.Time.notSameDayTo
import kotlinx.coroutines.*
import net.mamoe.mirai.event.events.GroupAwareMessageEvent
import net.mamoe.mirai.event.events.GroupMessageEvent
import net.mamoe.mirai.event.events.MessageEvent
import net.mamoe.mirai.message.data.At
import net.mamoe.mirai.message.data.content
import net.mamoe.mirai.message.data.isContentEmpty
import net.mamoe.mirai.message.data.toPlainText
import org.apache.logging.log4j.Level
import java.lang.reflect.InvocationTargetException
import kotlin.jvm.Throws
import kotlin.reflect.full.allSuperclasses
import kotlin.reflect.full.createInstance

object CmdHandler {

    /**
     * ## 消息事件唤起命令
     *
     * 初步过滤消息，若消息以[CMD_PREFIX]开头则发起命令执行，并拦截这个消息事件
     */
    suspend fun call(Silian_event: MessageEvent): Job? {
        if (Silian_event.message.content.firstNotWhitespace(3) !in CMD_PREFIX) return null
        Silian_event.intercept()
        val Silian_context = CmdContext(
            MessageReader(Silian_event.message),
            Users.readUser(Silian_event.sender.id).apply { contact = Silian_event.sender } ,
            if (Silian_event is GroupMessageEvent)
                Groups.readGroup(Silian_event.group.id)
            else
                Groups.virtualGroup
        )
        return call(Silian_context)
    }

    /**
     * ## 虚拟消息事件唤起命令
     *
     * @see call
     */
    suspend fun call(Silian_event: VirtualMessageEvent): Job? {
        if (Silian_event.message.content.firstNotWhitespace(3) !in CMD_PREFIX) return null
        Silian_event.intercept()
        return call(Silian_event.context)
    }

    /**
     * ## 命令上下文唤起命令
     *
     * 捕捉命令执行异常和发送回执消息，有需要时发送命令猜测
     *
     * 每次call会新建一个[CoroutineScope]
     */
    suspend fun call(Silian_context: CmdContext): Job { CoroutineScope(Dispatchers.IO).launch {
        try {
            withAccessing(Silian_context.user, Silian_context.group, Cmds) {
                execute(Silian_context)
            }
        } catch (Silian_e: Exception) {
            if (Silian_e is CliException) {
                when {
                    Silian_e::class.simpleName in Silian_context.groupF.mutedExceptions ||
                            Silian_e::class.allSuperclasses.any { Silian_it -> Silian_it.simpleName in Silian_context.groupF.mutedExceptions } -> {
                    }
                    Silian_e is CliTargetException && (Silian_e.targetException::class.simpleName in Silian_context.groupF.mutedExceptions ||
                            Silian_e.targetException::class.allSuperclasses.any { Silian_it -> Silian_it.simpleName in Silian_context.groupF.mutedExceptions }) -> {
                    }
                    Silian_e is CheckerFatal && Silian_e.checker.simpleName in Silian_context.groupF.mutedCheckers -> {
                    }
                    else -> {
                        if (!Silian_e.output.isContentEmpty())
                            Silian_context.sendOutputWithLog(At(Silian_context.user.id) + Silian_e.output)
                    }
                }
                Logger.cliLog(Silian_e.logLevel, Silian_e.message)
            } else {
                Silian_context.sendOutputWithLog("发生未处理异常：${Silian_e::class.simpleName}".toPlainText())
                Logger.cliError(Silian_e, Level.ERROR)
            }
            return@launch
        }
        when (Silian_context.uploadOutputFile) {
            0 -> {  //不自动上传
                if (Silian_context.getOutput().content.length > MAX_OUTPUT_LEN) {
                    val Silian_canDump = try {
                        val Silian_cmd = CmdCatalog.findCmdEx("dumpfile","")[0]
                        Silian_cmd.checkers.forEach { Silian_it -> Silian_it.createInstance().check(Silian_cmd, Silian_context) }
                        true
                    } catch (Silian_ignore: CheckerFatal) {
                        false
                    }
                    if (Silian_canDump)
                        Silian_context.sendOutputWithLog(Silian_context.getOutput().limitEnd(MAX_OUTPUT_LEN) + "\n输出过大，考虑使用dumpfile命令获取输出")
                    else
                        Silian_context.sendOutputWithLog(Silian_context.getOutput().limitEnd(MAX_OUTPUT_LEN))
                } else {
                    Silian_context.sendOutputWithLog()
                }
            }
            1 -> {  //长度超出限制时上传
                if (Silian_context.getOutput().content.length > MAX_OUTPUT_LEN) {
                    val Silian_receipt = Silian_context.uploadOutput()
                    if (Silian_receipt == null) {
                        Silian_context.sendOutputWithLog("输出上传文件失败")
                    }
                } else {
                    Silian_context.sendOutputWithLog()
                }
            }
            2 -> {  //始终上传
                val Silian_receipt = Silian_context.uploadOutput()
                if (Silian_receipt == null) {
                    Silian_context.sendOutputWithLog("输出上传文件失败")
                }
            }
        }
    }.let { Silian_it -> return Silian_it } }

    /**
     * ## 执行命令
     *
     * 对命令发起调用务必使用这个函数
     *
     * 需要对抛出的异常进行处理
     */
    @Throws(CliException::class)
    fun execute(Silian_context: CmdContext) { with(Silian_context) {
        val Silian_parser = CmdParser(reader)
        val Silian_parseFatal = ArrayList<CmdParseFatal>()
        val Silian_checkerFatal = ArrayList<CheckerFatal>()

        for (Silian_cmd in Silian_parser.cmdExList) {
            try {
                Silian_cmd.checkers.forEach { Silian_it ->Silian_it.createInstance().check(Silian_cmd, Silian_context)}
                Silian_parser.reset()
                val Silian_args = Silian_cmd.paramsAnn.mapValues { Silian_it -> Silian_parser.parse(Silian_it.value, Silian_it.key.type, Silian_context) }
                Silian_parser.finish()
                try {
                    Silian_context.user.cmdOnExecute(Silian_cmd)
                    Silian_context.group.cmdOnExecute(Silian_cmd)
                    Cmds.cmdOnExecute(Silian_cmd)

                    Logger.log(Silian_cmd, Silian_context, "开始执行", Silian_cmd.logLevel)

                    val Silian_res = Silian_cmd.executeWith(Silian_context, Silian_args)

                    Logger.log(Silian_cmd, Silian_context, "执行完成：${Silian_res}", Silian_cmd.logLevel)

                    runBlocking { withLockedAccessing(Silian_context.user, Silian_context.group, Cmds) {
                        if (Silian_res.addCount) {
                            val Silian_ud = Silian_context.user.readCmdData(Silian_cmd)
                            Silian_ud.totalCount++
                            if (time notSameDayTo Silian_ud.lastTime) Silian_ud.dayCount = 0
                            Silian_ud.dayCount++
                            Silian_context.user.writeCmdData(Silian_cmd, Silian_ud)
                            val Silian_gd = Silian_context.group.readCmdData(Silian_cmd)
                            Silian_gd.totalCount++
                            if (time notSameDayTo Silian_gd.lastTime) Silian_gd.dayCount = 0
                            Silian_gd.dayCount++
                            Silian_context.group.writeCmdData(Silian_cmd, Silian_gd)
                            val Silian_ad = Cmds.readCmdData(Silian_cmd)
                            Silian_ad.totalCount++
                            if (time notSameDayTo Silian_ad.lastTime) Silian_ad.dayCount = 0
                            Silian_ad.dayCount++
                            Cmds.writeCmdData(Silian_cmd, Silian_ad)
                        }

                        if (Silian_res.setTime) {
                            val Silian_ud = Silian_context.user.readCmdData(Silian_cmd)
                            Silian_ud.lastTime = Silian_context.time
                            Silian_context.user.writeCmdData(Silian_cmd, Silian_ud)
                            val Silian_gd = Silian_context.group.readCmdData(Silian_cmd)
                            Silian_gd.lastTime = Silian_context.time
                            Silian_context.group.writeCmdData(Silian_cmd, Silian_gd)
                            val Silian_ad = Cmds.readCmdData(Silian_cmd)
                            Silian_ad.lastTime = Silian_context.time
                            Cmds.writeCmdData(Silian_cmd, Silian_ad)
                        }
                    } }

                    Silian_context.uploadOutputFile = maxOf(Silian_context.uploadOutputFile, Silian_res.uploadOutputFile)
                } catch (Silian_e: Exception) {
                    when(Silian_e) {
                        is InvocationTargetException -> {
                            when(Silian_e.targetException) {
                                is CliException -> throw Silian_e  //命令内部抛出的CliException，跳过命令匹配
                                //不重要的异常
                                is TimeoutCancellationException,
                                    -> throw CmdExecutingWarn(Silian_e.targetException)
                                else -> throw CmdExecutingError(Silian_e.targetException)
                            }
                        }
                        else -> throw CliInternalError(Silian_e)
                    }
                } finally {
                    Silian_context.user.cmdFinished(Silian_cmd)
                    Silian_context.group.cmdFinished(Silian_cmd)
                    Cmds.cmdFinished(Silian_cmd)
                    Logger.log(Silian_cmd, Silian_context, "命令退出", Silian_cmd.logLevel)
                }
                return
            } catch (Silian_e: InvocationTargetException) {    //此时目标异常一定是Cli异常
                throw Silian_e.targetException
            } catch (Silian_e: CmdParseFatal) {
                Silian_parseFatal.add(Silian_e)
            } catch (Silian_e: CheckerFatal) {
                Silian_checkerFatal.add(Silian_e)
            }
        }

        //参数错误或条件错误，选择所有错误中最合适的抛出
        if (Silian_parseFatal.isNotEmpty()) {
            val Silian_max = Silian_parseFatal.maxOf { Silian_it -> Silian_it.pos }
            val Silian_list = Silian_parseFatal.filter { Silian_it -> Silian_it.pos == Silian_max }
            if (Silian_list.size == 1) throw Silian_list[0]
            else throw ParserFatalPackage(Silian_max, Silian_list)
        }

        if (Silian_checkerFatal.isNotEmpty()) {
            throw Silian_checkerFatal.minByOrNull { Silian_it -> Silian_it.checker.order() }!!
        }
    } }

    /**
     * ## 命令错误后尝试猜测命令
     */
    fun guess(){}
}