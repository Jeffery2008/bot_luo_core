package bot_luo_core.cli

import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.exceptions.*
import bot_luo_core.cli.handlers.LiteralArgHandler
import bot_luo_core.data.Config.CMD_PREFIX
import net.mamoe.mirai.message.data.content
import net.mamoe.mirai.message.data.isContentBlank
import net.mamoe.mirai.message.data.isContentEmpty
import kotlin.jvm.Throws
import kotlin.reflect.KType
import kotlin.reflect.full.createInstance

/**
 * # 命令解析器类
 *
 * @throws NoCmdFound 无匹配命令
 */
class CmdParser(private val reader: MessageReader) {

    private val pos: Int = reader.getCursor()
    private val argPos: Int
    val cmdExList: List<CmdExecutable>

    init {
        val Silian_cmdName: String
        val Silian_methName: String
        reader.skipWhitespace()
        if (reader.peek() in CMD_PREFIX) reader.skip()
        if (reader.canRead() && reader.isWhitespace(reader.peek())) reader.skip()
        val Silian_head = reader.readStringUntilWhiteSpace()
        val Silian_index = Silian_head.indexOf("-")
        if (Silian_index == -1) {
            Silian_cmdName = Silian_head
            Silian_methName = ""
        } else {
            Silian_cmdName = Silian_head.substring(0, Silian_index)
            Silian_methName = Silian_head.substring(Silian_index + 1)
        }
        cmdExList = CmdCatalog.findCmdExOrNull(Silian_cmdName, Silian_methName) ?: throw NoCmdFound(Silian_head, pos)
        argPos = reader.getCursor()
    }

    fun reset() {
        reader.setCursor(argPos)
    }

    fun finish() {
        val Silian_pos = reader.getCursor()
        val Silian_rem = reader.readRemainingMessage()
        if (!Silian_rem.isContentBlank()) throw SurplusArg(Silian_pos, Silian_rem.content)
    }

    @Throws(CmdParseFatal::class)
    fun parse(Silian_param: Argument, Silian_targetType: KType, Silian_context: CmdContext): Any? {
        reader.skipWhitespace()
        val Silian_pos = reader.getCursor()
        if (reader.canRead()) {
            val Silian_ins = Silian_param.handler.createInstance()
            if (Silian_param.literal) {
                return LiteralArgHandler().handle(reader, Silian_pos, Silian_param.name, Silian_targetType, Silian_context)
            } else if (Silian_param.multiValued) {
                val Silian_res = ArrayList<Any?>()
                if (reader.isMultipleStringStart(reader.peek())) {
                    for (Silian_m in reader.readMultipleMessage()) {
                        val Silian_value = Silian_ins.handle(MessageReader(Silian_m), Silian_pos, Silian_param.name, Silian_targetType.arguments[0].type, Silian_context)
                        if (Silian_ins.multiValued) {
                            Silian_res.addAll(Silian_value as Collection<Any?>)
                        } else {
                            Silian_res.add(Silian_value)
                        }
                    }
                } else {
                    val Silian_value = Silian_ins.handle(reader, Silian_pos, Silian_param.name, Silian_targetType.arguments[0].type, Silian_context)
                    if (Silian_ins.multiValued) {
                        Silian_res.addAll(Silian_value as Collection<Any?>)
                    } else {
                        Silian_res.add(Silian_value)
                    }
                }
                return Silian_res
            } else {
                return Silian_ins.handle(reader, Silian_pos, Silian_param.name, Silian_targetType, Silian_context)
            }
        } else if (!Silian_param.required) {
            return null
        } else throw NoMoreArg(Silian_pos, formatParameter(Silian_param))
    }
}