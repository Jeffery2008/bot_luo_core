package bot_luo_core.cli.commands

import bot_luo_core.cli.Cmd
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdPermissionLevel
import bot_luo_core.cli.CmdReceipt
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.handlers.GroupArgHandler
import bot_luo_core.cli.handlers.TagArgHandler
import bot_luo_core.cli.handlers.UserArgHandler
import bot_luo_core.data.*
import bot_luo_core.data.GroupTags.BUILTIN_GROUP_TAGS
import bot_luo_core.data.GroupTags.addToGroupTag
import bot_luo_core.data.GroupTags.readGroupTag
import bot_luo_core.data.GroupTags.remFromGroupTag
import bot_luo_core.data.GroupTags.remGroupTag
import bot_luo_core.data.UserTags.BUILTIN_USER_TAGS
import bot_luo_core.data.UserTags.addToUserTag
import bot_luo_core.data.UserTags.readUserTag
import bot_luo_core.data.UserTags.remFromUserTag
import bot_luo_core.data.UserTags.remUserTag
import bot_luo_core.util.TableBuilder
import bot_luo_core.util.Tag.tree
import bot_luo_core.util.Text.toLowercase
import kotlin.collections.ArrayList

@Command(
    name = "tag",
    display = "标签",
    alias = [],
    usage = "管理用户和群组标签"
)
class TagCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  add  ========================  */

    @Method(name = "group-add", alias = ["ga"], pmsLevel = CmdPermissionLevel.OP, title = "添加群组标签", order = 0)
    suspend fun groupAdd(
        @Argument(name = "被操作标签", handler = TagArgHandler::class)
        Silian_tag: String,
        @Argument(name = "待加入标签", handler = TagArgHandler::class, multiValued = true)
        Silian_tagIn: ArrayList<String>
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_GROUP_TAGS) {
            context.print("不允许修改内建标签“$Silian_tag”")
            return FATAL
        }

        var Silian_suc = 0
        val Silian_table = TableBuilder(4)
        Silian_table.th("群组标签添加 —— 标签($Silian_tag)").br()

        withLockedAccessing(GroupTags) {
            for (Silian_t in Silian_tagIn) {
                if (addToGroupTag(Silian_tag, Silian_t)) {
                    Silian_table.tr().td(Silian_t).td("[√] success added")
                    Silian_suc++
                } else {
                    Silian_table.tr().td(Silian_t).td("[×] duplicated item or circulated tag")
                }
            }
        }
        context.print(Silian_table.toString())
        return if (Silian_suc > 0) SUCCESS else FATAL
    }

    @Method(name = "group-add", alias = ["ga"], pmsLevel = CmdPermissionLevel.OP, title = "添加群组标签", order = 1)
    suspend fun groupAdd1(
        @Argument(name = "被操作标签", handler = TagArgHandler::class)
        Silian_tag: String,
        @Argument(name = "待加入群组", handler = GroupArgHandler::class, multiValued = true)
        Silian_groupIn: ArrayList<Group>
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_GROUP_TAGS) {
            context.print("不允许修改内建标签“$Silian_tag”")
            return FATAL
        }

        var Silian_suc = 0
        val Silian_table = TableBuilder(4)
        Silian_table.th("群组标签添加 —— 标签($Silian_tag)").br()

        withLockedAccessing(GroupTags) {
            for (Silian_g in Silian_groupIn) {
                if (addToGroupTag(Silian_tag, Silian_g.id.toString())) {
                    Silian_table.tr(Silian_g.name).td("(${Silian_g.id})").td("[√] success added")
                    Silian_suc++
                } else {
                    Silian_table.tr(Silian_g.name).td("(${Silian_g.id})").td("[×] duplicated item")
                }
            }
        }
        context.print(Silian_table.toString())
        return if (Silian_suc > 0) SUCCESS else FATAL
    }

    @Method(name = "user-add", alias = ["ua"], pmsLevel = CmdPermissionLevel.OP, title = "添加用户标签", order = 0)
    suspend fun userAdd(
        @Argument(name = "被操作标签", handler = TagArgHandler::class)
        Silian_tag: String,
        @Argument(name = "待加入标签", handler = TagArgHandler::class, multiValued = true)
        Silian_tagIn: ArrayList<String>
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_USER_TAGS) {
            context.print("不允许修改内建标签“$Silian_tag”")
            return FATAL
        }

        var Silian_suc = 0
        val Silian_table = TableBuilder(4)
        Silian_table.th("用户标签添加 —— 标签($Silian_tag)").br()

        withLockedAccessing(UserTags) {
            for (Silian_t in Silian_tagIn) {
                if (addToUserTag(Silian_tag, Silian_t)) {
                    Silian_table.tr().td(Silian_t).td("[√] success added")
                    Silian_suc++
                } else {
                    Silian_table.tr().td(Silian_t).td("[×] duplicated item or circulated tag")
                }
            }
        }
        context.print(Silian_table.toString())
        return if (Silian_suc > 0) SUCCESS else FATAL
    }

    @Method(name = "user-add", alias = ["ua"], pmsLevel = CmdPermissionLevel.OP, title = "添加用户标签", order = 1)
    suspend fun userAdd1(
        @Argument(name = "被操作标签", handler = TagArgHandler::class)
        Silian_tag: String,
        @Argument(name = "待加入用户", handler = UserArgHandler::class, multiValued = true)
        Silian_userIn: ArrayList<User>
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_GROUP_TAGS) {
            context.print("不允许修改内建标签“$Silian_tag”")
            return FATAL
        }

        var Silian_suc = 0
        val Silian_table = TableBuilder(4)
        Silian_table.th("用户标签添加 —— 标签($Silian_tag)").br()

        withLockedAccessing(UserTags) {
            for (Silian_u in Silian_userIn) {
                if (addToUserTag(Silian_tag, Silian_u.id.toString())) {
                    Silian_table.tr(Silian_u.name).td("(${Silian_u.id})").td("[√] success added")
                    Silian_suc++
                } else {
                    Silian_table.tr(Silian_u.name).td("(${Silian_u.id})").td("[×] duplicated item")
                }
            }
        }
        context.print(Silian_table.toString())
        return if (Silian_suc > 0) SUCCESS else FATAL
    }

    /*  ========================  list  ========================  */

    @Method(name = "group-list", alias = ["gl"], pmsLevel = CmdPermissionLevel.OP, title = "列出群组标签")
    fun groupList(
        @Argument(name = "标签", handler = TagArgHandler::class, required = false)
        Silian_tag: String?
    ): CmdReceipt {
        val Silian_table = TableBuilder(4)
        if (Silian_tag == null) {
            Silian_table.th("群组标签 —— 所有标签").br()
            for (Silian_t in GroupTags.tags.keys) {
                Silian_table.tr(Silian_t)
            }
            for (Silian_t in BUILTIN_GROUP_TAGS) {
                Silian_table.tr(Silian_t).td("*")
            }
            context.print(Silian_table.toString())
            return SUCCESS
        } else {
            Silian_table.th("群组标签 —— 标签($Silian_tag)").br()
            for (Silian_g in readGroupTag(Silian_tag, context)!!) {
                Silian_table.tr("G(${Silian_g.id})").td(Silian_g.name)
            }
            context.print(Silian_table.toString())
            return SUCCESS
        }
    }

    @Method(name = "user-list", alias = ["ul"], pmsLevel = CmdPermissionLevel.OP, title = "列出用户标签")
    fun userList(
        @Argument(name = "标签", handler = TagArgHandler::class, required = false)
        Silian_tag: String?
    ): CmdReceipt {
        val Silian_table = TableBuilder(4)
        if (Silian_tag == null) {
            Silian_table.th("用户标签 —— 所有标签").br()
            for (Silian_t in UserTags.tags.keys) {
                Silian_table.tr(Silian_t)
            }
            for (Silian_t in BUILTIN_USER_TAGS) {
                Silian_table.tr(Silian_t).td("*")
            }
            context.print(Silian_table.toString())
            return SUCCESS
        } else {
            Silian_table.th("用户标签 —— 标签($Silian_tag)").br()
            for (Silian_u in readUserTag(Silian_tag, context)!!) {
                Silian_table.tr("U(${Silian_u.id})")
            }
            context.print(Silian_table.toString())
            return SUCCESS
        }
    }

    /*  ========================  tree  ========================  */

    @Method(name = "group-tree", alias = ["gt"], pmsLevel = CmdPermissionLevel.OP, title = "展开群组标签")
    fun groupTree(
        @Argument(name = "标签", handler = TagArgHandler::class)
        Silian_tag: String
    ): CmdReceipt {
        val Silian_table = TableBuilder(1)
        Silian_table.th("展开群组标签 —— 标签($Silian_tag)")
        tree(Silian_tag, Silian_table) { GroupTags.tags[it] ?: ArrayList() }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "user-tree", alias = ["ut"], pmsLevel = CmdPermissionLevel.OP, title = "展开用户标签")
    fun userTree(
        @Argument(name = "标签", handler = TagArgHandler::class)
        Silian_tag: String
    ): CmdReceipt {
        val Silian_table = TableBuilder(1)
        Silian_table.th("展开用户标签 —— 标签($Silian_tag)")
        tree(Silian_tag, Silian_table) { UserTags.tags[it] ?: ArrayList() }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  remove  ========================  */

    @Method(name = "group-remove", alias = ["gr"], pmsLevel = CmdPermissionLevel.OP, title = "删除群组标签", order = 0)
    suspend fun groupRem(
        @Argument(name = "待删除标签", handler = TagArgHandler::class)
        Silian_tag: String
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_GROUP_TAGS) {
            context.print("不允许修改内建标签")
            return FATAL
        }
        context.sendMessageWithLog(context.user.getAt() + "是否要删除整个 $Silian_tag 标签及其引用（y/n）")
        return if (context.nextYorN(timeoutMillis = 15000) {
            context.print("操作超时，")
            false
        }) {
            if (withLockedAccessing(GroupTags) { remGroupTag(Silian_tag) }) {
                context.print("已移除标签 $Silian_tag 及其引用")
                SUCCESS
            } else {
                context.print("标签 $Silian_tag 不存在且未被引用")
                FATAL
            }
        } else {
            context.print("已放弃操作")
            FATAL
        }
    }

    @Method(name = "user-remove", alias = ["ur"], pmsLevel = CmdPermissionLevel.OP, title = "删除用户标签", order = 0)
    suspend fun userRem(
        @Argument(name = "待删除标签", handler = TagArgHandler::class)
        Silian_tag: String
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_USER_TAGS) {
            context.print("不允许修改内建标签")
            return FATAL
        }
        context.sendMessageWithLog(context.user.getAt() + "是否要删除整个 $Silian_tag 标签及其引用（y/n）")
        return if (context.nextYorN(timeoutMillis = 15000) {
                context.print("操作超时，")
                false
            }) {
            if (withLockedAccessing(UserTags) { remUserTag(Silian_tag) }) {
                context.print("已移除标签 $Silian_tag 及其引用")
                SUCCESS
            } else {
                context.print("标签 $Silian_tag 不存在且未被引用")
                FATAL
            }
        } else {
            context.print("已放弃操作")
            FATAL
        }
    }

    @Method(name = "group-remove", alias = ["gr"], pmsLevel = CmdPermissionLevel.OP, title = "移除群组标签", order = 1)
    suspend fun groupRem(
        @Argument(name = "被操作标签", handler = TagArgHandler::class)
        Silian_tag: String,
        @Argument(name = "待移除群组或标签", multiValued = true)
        Silian_itemsIn: ArrayList<String>
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_GROUP_TAGS) {
            context.print("不允许修改内建标签")
            return FATAL
        }
        val Silian_table = TableBuilder(4)
        Silian_table.th("移除群组标签 —— 标签($Silian_tag)")
        withLockedAccessing(GroupTags) {
            for (Silian_i in Silian_itemsIn) {
                if (remFromGroupTag(Silian_tag, Silian_i.toLowercase()))
                    Silian_table.tr().td(Silian_i).td("[√] success removed")
                else
                    Silian_table.tr().td(Silian_i).td("[×] tag or item not found")
            }
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "group-remove", alias = ["gr"], pmsLevel = CmdPermissionLevel.OP, title = "移除群组标签", order = 1)
    suspend fun userRem(
        @Argument(name = "被操作标签", handler = TagArgHandler::class)
        Silian_tag: String,
        @Argument(name = "待移除用户或标签", multiValued = true)
        Silian_itemsIn: ArrayList<String>
    ): CmdReceipt {
        if (Silian_tag in BUILTIN_GROUP_TAGS) {
            context.print("不允许修改内建标签")
            return FATAL
        }
        val Silian_table = TableBuilder(4)
        Silian_table.th("移除用户标签 —— 标签($Silian_tag)")
        withLockedAccessing(UserTags) {
            for (Silian_i in Silian_itemsIn) {
                if (remFromUserTag(Silian_tag, Silian_i.toLowercase()))
                    Silian_table.tr().td(Silian_i).td("[√] success removed")
                else
                    Silian_table.tr().td(Silian_i).td("[×] tag or item not found")
            }
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }
}