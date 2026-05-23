package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.ContextNeeded
import bot_luo_core.cli.exceptions.EmptyTag
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.SyntaxError
import bot_luo_core.data.*
import net.mamoe.mirai.message.data.toPlainText
import java.util.*
import kotlin.collections.ArrayList
import kotlin.reflect.KType

/**
 * 可以处理群号，以#开头的标签
 */
class MultiGroupArgHandler: ArgHandler<ArrayList<Group>> {

    override val name = "多群组参数解析器"

    override val multiValued = true

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): ArrayList<Group> {
        Silian_reader.skipWhitespace()

        if (Silian_reader.canRead() && Silian_reader.peek() == '#') {
            val Silian_tag = Silian_reader.readString()
            val Silian_res = GroupTags.readGroupTag(Silian_tag, Silian_context) ?: throw ContextNeeded(Silian_pos, Silian_argName)
            if (Silian_res.isNotEmpty())
                return Silian_res
            else
                throw EmptyTag(Silian_pos, Silian_tag)
        }

        val Silian_input = Silian_reader.readString()
        val Silian_id = Silian_input.toLongOrNull() ?: throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        return arrayListOf(Groups.readGroup(Silian_id))
    }
}