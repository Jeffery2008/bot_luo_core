package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.SyntaxError
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import kotlin.reflect.KType

class JsonArgHandler: ArgHandler<JsonElement> {

    override val name = "Json参数解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): JsonElement {
        val Silian_sb = StringBuilder()
        var Silian_q = 0
        var Silian_p = false
        while (Silian_reader.canRead()) {
            val Silian_c = Silian_reader.peek()
            when  {
                !Silian_p && Silian_c in "{[" -> Silian_q++
                !Silian_p && Silian_c in "}]" -> Silian_q--
                Silian_p && Silian_c=='\\' -> {
                    Silian_sb.append(Silian_reader.read())
                    if (!Silian_reader.canRead()) break
                }
                Silian_c == '"' -> Silian_p = if (Silian_p) {
                    Silian_q--
                    false
                } else {
                    Silian_q++
                    true
                }
                Silian_reader.isWhitespace(Silian_c) -> {
                    if (Silian_q == 0) break
                }
            }
            Silian_sb.append(Silian_reader.read())
        }
        val Silian_input = Silian_sb.toString()
        try {
            return JsonParser().parse(Silian_input)
        } catch (Silian_e: JsonSyntaxException) {
            throw SyntaxError(Silian_pos, Silian_e.localizedMessage)
        } catch (Silian_e: JsonParseException) {
            throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        }
    }
}