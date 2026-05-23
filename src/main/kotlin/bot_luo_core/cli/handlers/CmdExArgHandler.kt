package bot_luo_core.cli.handlers

import bot_luo_core.cli.*
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.data.Config.CMD_PREFIX
import kotlin.reflect.KType

class CmdExArgHandler: ArgHandler<List<CmdExecutable>> {

    override val name = "命令方法参数解析器"
    override val multiValued = true

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): List<CmdExecutable> {
        val Silian_cmdName: String
        val Silian_methName: String
        if (Silian_reader.peek() in CMD_PREFIX) Silian_reader.skip()
        if (Silian_reader.isWhitespace(Silian_reader.peek())) Silian_reader.skip()
        val Silian_head = Silian_reader.readStringUntilWhiteSpace()
        val Silian_index = Silian_head.indexOf("-")
        if (Silian_index == -1) {
            Silian_cmdName = Silian_head
            Silian_methName = "*"
        } else {
            Silian_cmdName = Silian_head.substring(0,Silian_index)
            Silian_methName = Silian_head.substring(Silian_index+1)
        }
        return CmdCatalog.matchCmdExOrNull(Silian_cmdName, Silian_methName)?: throw HandlerFatal(Silian_head, Silian_argName, Silian_pos, Silian_type)
    }
}