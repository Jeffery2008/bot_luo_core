package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import kotlin.reflect.KType

class GreedyStringArgHandler: ArgHandler<String> {

    override val name = "贪婪字符串参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): String {
        val Silian_input = Silian_reader.readRemaining()
        if (Silian_input.isNotBlank()) return Silian_input
        else throw HandlerFatal(Silian_input, Silian_argName, Silian_pos,  Silian_type)
    }

}