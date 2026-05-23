package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import java.util.regex.PatternSyntaxException
import kotlin.reflect.KType

class RegexArgHandler: ArgHandler<Regex> {

    override val name = "正则表达式参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Regex {
        val Silian_input = Silian_reader.readString()
        try {
            return Regex(Silian_input)
        } catch (Silian_e: PatternSyntaxException) {
            throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        }
    }
}
