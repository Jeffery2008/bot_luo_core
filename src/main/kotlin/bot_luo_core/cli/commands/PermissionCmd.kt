package bot_luo_core.cli.commands

import bot_luo_core.cli.Cmd
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdReceipt
import bot_luo_core.cli.CmdPermissionLevel
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.handlers.*
import bot_luo_core.data.Group
import bot_luo_core.data.PmsGroup
import bot_luo_core.data.User
import bot_luo_core.data.withLockedAccessing
import bot_luo_core.util.TableBuilder

@Command(
    name = "permission",
    display = "权限",
    alias = ["pms"],
    usage = "查看或设置权限",
    caption = [
        "使用pg命令查看或编辑权限组"
    ]
)
class PermissionCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  get  ========================  */

    @Method(name = "",alias = ["get-group","gg","g"],pmsLevel = CmdPermissionLevel.OP,title = "查看群组")
    fun getG(
        @Argument(name = "群组", required = false, handler = GroupArgHandler::class)
        Silian_groupIn: Group?
    ): CmdReceipt {
        val Silian_group = Silian_groupIn?: context.group
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限 —— 群组 ${Silian_group.name}(${Silian_group.id})").br()
        Silian_table.tr("权限组：").td(Silian_group.pmsGroup.name)
        Silian_table.tr("描述：").td(Silian_group.pmsGroup.description)
        context.print(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "get-user",alias = ["gu","u"],pmsLevel = CmdPermissionLevel.OP,title = "查看用户")
    fun getU(
        @Argument(name = "用户", required = false, handler = UserArgHandler::class)
        Silian_userIn: User?
    ): CmdReceipt {
        val Silian_user = Silian_userIn?: context.user
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限 —— 用户 ${Silian_user.name}(${Silian_user.id})").br()
        Silian_table.tr("权限组：").td(Silian_user.pmsGroup.name)
        Silian_table.tr("描述：").td(Silian_user.pmsGroup.description)
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  set  ========================  */

    @Method(name = "set-group",alias = ["sg"],pmsLevel = CmdPermissionLevel.OP,title = "设置群组", order = 0)
    suspend fun setG(
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pms: PmsGroup,
        @Argument(name = "群组", required = false, multiValued = true, handler = MultiGroupArgHandler::class)
        Silian_groupsIn: ArrayList<Group>?
    ): CmdReceipt {
        val Silian_groups = Silian_groupsIn?: arrayListOf(context.group)
        val Silian_table = TableBuilder(4)
        Silian_table.th("更改权限组 —— 群组").br()
        for (Silian_group in Silian_groups) { withLockedAccessing(Silian_group) {
            Silian_table.tr("${Silian_group.name}(${Silian_group.id})").td(Silian_group.pmsGroup.name).td("->").td(Silian_pms.name)
            Silian_group.pmsGroup = Silian_pms
        } }
        context.print(Silian_table.toString())
        return SUCCESS
    }
    @Method(name = "set-group",alias = ["sg"],pmsLevel = CmdPermissionLevel.OP,title = "设置群组", order = 1)
    suspend fun setG(
        @Argument(name = "群组", required = false, multiValued = true, handler = MultiGroupArgHandler::class)
        Silian_groupsIn: ArrayList<Group>?,
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pms: PmsGroup
    ): CmdReceipt = setG(Silian_pms, Silian_groupsIn)

    @Method(name = "set-user",alias = ["su"],pmsLevel = CmdPermissionLevel.OP,title = "设置用户",order = 0)
    suspend fun setU(
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pms: PmsGroup,
        @Argument(name = "用户", required = false, multiValued = true, handler = MultiUserArgHandler::class)
        Silian_usersIn: ArrayList<User>?
    ): CmdReceipt {
        val Silian_users = Silian_usersIn?: arrayListOf(context.user)
        val Silian_table = TableBuilder(4)
        Silian_table.th("更改权限组 —— 用户").br()
        for (Silian_user in Silian_users) { withLockedAccessing(Silian_user) {
            Silian_table.tr("${Silian_user.name}(${Silian_user.id})").td(Silian_user.pmsGroup.name).td("->").td(Silian_pms.name)
            Silian_user.pmsGroup = Silian_pms
        } }
        context.print(Silian_table.toString())
        return SUCCESS
    }
    @Method(name = "set-user",alias = ["su"],pmsLevel = CmdPermissionLevel.OP,title = "设置用户",order = 1)
    suspend fun setU(
        @Argument(name = "用户", required = false, multiValued = true, handler = MultiUserArgHandler::class)
        Silian_usersIn: ArrayList<User>?,
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pms: PmsGroup
    ): CmdReceipt = setU(Silian_pms, Silian_usersIn)
}