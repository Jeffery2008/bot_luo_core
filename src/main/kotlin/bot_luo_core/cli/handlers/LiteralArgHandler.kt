package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.CliInternalError
import bot_luo_core.cli.exceptions.HandlerFatal
import kotlin.reflect.KType

class LiteralArgHandler: ArgHandler<Unit> {

    override val name = "字面量参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?) {
        Silian_argName?: throw CliInternalError(NullPointerException ("缺少字面量名称"))
        val Silian_input = Silian_reader.readUnquotedString()
        if (Silian_input != Silian_argName) throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
    }
}