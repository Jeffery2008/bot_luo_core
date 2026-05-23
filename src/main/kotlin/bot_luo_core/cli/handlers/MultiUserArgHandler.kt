package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.ContextNeeded
import bot_luo_core.cli.exceptions.EmptyTag
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.data.User
import bot_luo_core.data.UserTags
import bot_luo_core.data.Users
import kotlin.collections.ArrayList
import kotlin.reflect.KType

/**
 * 可以处理QQ号，At，以#开头的标签
 */
class MultiUserArgHandler: ArgHandler<ArrayList<User>> {

    override val name = "多用户参数解析器"

    override val multiValued = true

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): ArrayList<User> {
        Silian_reader.skipWhitespace()
        val Silian_at = Silian_reader.readAt()
        if (Silian_at != null) return arrayListOf(Users.readUser(Silian_at.target))

        if (Silian_reader.canRead() && Silian_reader.peek() == '#') {
            val Silian_tag = Silian_reader.readString()
            val Silian_res = UserTags.readUserTag(Silian_tag, Silian_context) ?: throw ContextNeeded(Silian_pos, Silian_argName)
            if (Silian_res.isNotEmpty())
                return Silian_res
            else
                throw EmptyTag(Silian_pos, Silian_tag)
        }

        val Silian_input = Silian_reader.readString()
        val Silian_id = Silian_input.toLongOrNull() ?: throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        return arrayListOf(Users.readUser(Silian_id))
    }
}