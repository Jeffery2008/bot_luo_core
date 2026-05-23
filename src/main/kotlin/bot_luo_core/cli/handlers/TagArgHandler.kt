package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.SyntaxError
import java.util.*
import kotlin.reflect.KType

class TagArgHandler: ArgHandler<String> {

    override val name = "标签参数处理器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): String {
        val Silian_tag = Silian_reader.readString()
        if (!Regex("#[a-zA-Z0-9_-]+").matches(Silian_tag)) throw SyntaxError(Silian_pos, "标签结构错误或包含非法字符")
        return Silian_tag.lowercase(Locale.getDefault())
    }
}