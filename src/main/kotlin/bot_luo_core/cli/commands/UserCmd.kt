package bot_luo_core.cli.commands

import bot_luo_core.bot.BotLuo
import bot_luo_core.cli.Cmd
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdPermissionLevel
import bot_luo_core.cli.CmdReceipt
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.handlers.MultiGroupArgHandler
import bot_luo_core.cli.handlers.UserArgHandler
import bot_luo_core.data.Group
import bot_luo_core.data.GroupTags
import bot_luo_core.data.User
import bot_luo_core.util.TableBuilder

@Command(
    name = "user",
    display = "用户",
    alias = [],
    usage = "用户相关操作命令"
)
class UserCmd(context: CmdContext) : Cmd(context) {

    @Method(name = "in", alias = [], pmsLevel = CmdPermissionLevel.OP, title = "所在群组")
    fun userIn(
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_user: User,
        @Argument(name = "限定群组", multiValued = true, required = false, handler = MultiGroupArgHandler::class)
        Silian_groupsIn: ArrayList<Group>?
    ): CmdReceipt {
        val Silian_groups = Silian_groupsIn ?: GroupTags.readGroupTag("#all") ?: arrayListOf(context.group)
        val Silian_table = TableBuilder(4)
        Silian_table.th("所在群组 —— ${Silian_user.name}(${Silian_user.id})").br()
        for (Silian_g in Silian_groups) {
            val Silian_group = (BotLuo.getMiraiContact(Silian_g) ?: continue) as net.mamoe.mirai.contact.Group
            if (Silian_group.contains(Silian_user.id))
                Silian_table.tr("${Silian_group.name}(${Silian_group.id})")
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }
}