package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.ContextNeeded
import bot_luo_core.cli.exceptions.EmptyTag
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.TagMultiValued
import bot_luo_core.data.Group
import bot_luo_core.data.GroupTags
import bot_luo_core.data.Groups
import kotlin.reflect.KType

class GroupArgHandler: ArgHandler<Group> {

    override val name = "群组参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Group {
        Silian_reader.skipWhitespace()

        if (Silian_reader.canRead() && Silian_reader.peek() == '#') {
            val Silian_tag = Silian_reader.readString()
            val Silian_res = GroupTags.readGroupTag(Silian_tag, Silian_context) ?: throw ContextNeeded(Silian_pos, Silian_argName)
            when (Silian_res.size) {
                0 -> throw EmptyTag(Silian_pos, Silian_tag)
                1 -> return  Silian_res[0]
                else -> throw TagMultiValued(Silian_pos, Silian_tag)
            }
        }

        val Silian_input = Silian_reader.readString()
        val Silian_id = Silian_input.toLongOrNull()?: throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        return Groups.readGroup(Silian_id)
    }
}