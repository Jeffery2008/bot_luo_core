package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.ContextNeeded
import bot_luo_core.cli.exceptions.EmptyTag
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.TagMultiValued
import bot_luo_core.data.User
import bot_luo_core.data.UserTags
import bot_luo_core.data.Users
import kotlin.reflect.KType

/**
 * 可以处理QQ号，At，和以#开头的单值标签
 */
class UserArgHandler: ArgHandler<User> {

    override val name = "用户参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): User {
        Silian_reader.skipWhitespace()
        val Silian_at = Silian_reader.readAt()
        if (Silian_at != null) return Users.readUser(Silian_at.target)

        if (Silian_reader.canRead() && Silian_reader.peek() == '#') {
            val Silian_tag = Silian_reader.readString()
            val Silian_res = UserTags.readUserTag(Silian_tag, Silian_context) ?: throw ContextNeeded(Silian_pos, Silian_argName)
            when (Silian_res.size) {
                0 -> throw EmptyTag(Silian_pos, Silian_tag)
                1 -> return  Silian_res[0]
                else -> throw TagMultiValued(Silian_pos, Silian_tag)
            }
        }

        val Silian_input = Silian_reader.readString()
        val Silian_id = Silian_input.toLongOrNull() ?: throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        return Users.readUser(Silian_id)
    }
}