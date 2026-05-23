package bot_luo_core.cli.commands

import bot_luo_core.cli.Cmd
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdReceipt
import bot_luo_core.cli.CmdPermissionLevel
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.checkers.GroupCmdWorkingChecker
import bot_luo_core.cli.checkers.UserCmdWorkingChecker
import bot_luo_core.cli.handlers.CmdIdArgHandler
import bot_luo_core.cli.handlers.GroupArgHandler
import bot_luo_core.cli.handlers.UserArgHandler
import bot_luo_core.data.Group
import bot_luo_core.data.User
import bot_luo_core.data.withLockedAccessing
import bot_luo_core.util.TableBuilder

@Command(
    name = "switch",
    display = "开关",
    alias = ["sw"],
    usage = "开启或关闭命令"
)
class SwitchCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  show  ========================  */

    @Method(name = "", alias = ["group","g"], pmsLevel = CmdPermissionLevel.OP, order = 0, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "查看群组", usage = "获取命令是否在群组开启")
    fun show(
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>,
        @Argument(name = "群组", handler = GroupArgHandler::class, required = false)
        Silian_groupIn: Group?
    ): CmdReceipt {
        val Silian_group = Silian_groupIn?: context.group
        val Silian_table = TableBuilder(4)
        Silian_table.th("群组电闸 —— ${Silian_group.name}(${Silian_group.id})").br()
        for (Silian_id in Silian_ids) {
            Silian_table.tr(Silian_id).td(":").td(if (Silian_group.getCmdWorking(Silian_id)) "ON" else "OFF")
        }
        context.println(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "user", alias = ["u"], pmsLevel = CmdPermissionLevel.OP, order = 0, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "查看用户", usage = "获取命令是否对用户开启")
    fun show(
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>,
        @Argument(name = "用户", handler = UserArgHandler::class, required = false)
        Silian_userIn: User?
    ): CmdReceipt {
        val Silian_user = Silian_userIn?: context.user
        val Silian_table = TableBuilder(4)
        Silian_table.th("用户电闸 —— ${Silian_user.name}(${Silian_user.id})").br()
        for (Silian_id in Silian_ids) {
            Silian_table.tr(Silian_id).td(":").td(if (Silian_user.getCmdWorking(Silian_id)) "ON" else "OFF")
        }
        context.println(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "", alias = ["group","g"], pmsLevel = CmdPermissionLevel.OP, order = 1, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "查看群组", usage = "获取命令是否在群组开启")
    fun show(
        @Argument(name = "群组", handler = GroupArgHandler::class)
        Silian_groupIn: Group,
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>
    ) = show(Silian_ids, Silian_groupIn)

    @Method(name = "user", alias = ["u"], pmsLevel = CmdPermissionLevel.OP, order = 1, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "查看用户", usage = "获取命令是否对用户开启")
    fun show(
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_userIn: User,
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>
    ) = show(Silian_ids, Silian_userIn)

    /*  ========================  on  ========================  */

    @Method(name = "group-on", alias = ["gon","on"], pmsLevel = CmdPermissionLevel.OP, order = 0, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "群组开启")
    suspend fun on(
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>,
        @Argument(name = "群组", handler = GroupArgHandler::class, required = false)
        Silian_groupIn: Group?
    ): CmdReceipt {
        val Silian_group = Silian_groupIn?: context.group
        val Silian_table = TableBuilder(4)
        Silian_table.th("群组电闸开启 —— ${Silian_group.name}(${Silian_group.id})").br()
        withLockedAccessing(Silian_group) {
            for (Silian_id in Silian_ids) {
                Silian_table.tr(Silian_id).td(":").td(if (Silian_group.getCmdWorking(Silian_id)) "ON" else "OFF").td("->").td("ON")
                Silian_group.setCmdWorking(Silian_id, true)
            }
        }
        context.println(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "user-on", alias = ["uon"], pmsLevel = CmdPermissionLevel.OP, order = 0, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "用户开启")
    suspend fun on(
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>,
        @Argument(name = "用户", handler = UserArgHandler::class, required = false)
        Silian_userIn: User?
    ): CmdReceipt {
        val Silian_user = Silian_userIn?: context.user
        val Silian_table = TableBuilder(4)
        Silian_table.th("用户电闸开启 —— ${Silian_user.name}(${Silian_user.id})").br()
        withLockedAccessing(Silian_user) {
            for (Silian_id in Silian_ids) {
                Silian_table.tr(Silian_id).td(":").td(if (Silian_user.getCmdWorking(Silian_id)) "ON" else "OFF").td("->").td("ON")
                Silian_user.setCmdWorking(Silian_id, true)
            }
        }
        context.println(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "group-on", alias = ["gon","on"], pmsLevel = CmdPermissionLevel.OP, order = 1, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "群组开启")
    suspend fun on(
        @Argument(name = "群组", handler = GroupArgHandler::class)
        Silian_groupIn: Group,
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>
    ) = on (Silian_ids, Silian_groupIn)

    @Method(name = "user-on", alias = ["uon"], pmsLevel = CmdPermissionLevel.OP, order = 1, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "用户开启")
    suspend fun on(
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_userIn: User,
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>
    ) = on (Silian_ids, Silian_userIn)

    /*  ========================  off  ========================  */

    @Method(name = "group-off", alias = ["goff","off"], pmsLevel = CmdPermissionLevel.OP, order = 0, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "群组关闭")
    suspend fun off(
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>,
        @Argument(name = "群组", handler = GroupArgHandler::class, required = false)
        Silian_groupIn: Group?
    ): CmdReceipt {
        val Silian_group = Silian_groupIn?: context.group
        val Silian_table = TableBuilder(4)
        Silian_table.th("群组电闸关闭 —— ${Silian_group.name}(${Silian_group.id})").br()
        withLockedAccessing(Silian_group) {
            for (Silian_id in Silian_ids) {
                Silian_table.tr(Silian_id).td(":").td(if (Silian_group.getCmdWorking(Silian_id)) "ON" else "OFF").td("->").td("OFF")
                Silian_group.setCmdWorking(Silian_id, false)
            }
        }
        context.println(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "user-off", alias = ["uoff"], pmsLevel = CmdPermissionLevel.OP, order = 0, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "用户关闭")
    suspend fun off(
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>,
        @Argument(name = "用户", handler = UserArgHandler::class, required = false)
        Silian_userIn: User?
    ): CmdReceipt {
        val Silian_user = Silian_userIn?: context.user
        val Silian_table = TableBuilder(4)
        Silian_table.th("用户电闸关闭 —— ${Silian_user.name}(${Silian_user.id})").br()
        withLockedAccessing(Silian_user) {
            for (Silian_id in Silian_ids) {
                Silian_table.tr(Silian_id).td(":").td(if (Silian_user.getCmdWorking(Silian_id)) "ON" else "OFF").td("->").td("OFF")
                Silian_user.setCmdWorking(Silian_id, false)
            }
        }
        context.println(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "group-off", alias = ["goff","off"], pmsLevel = CmdPermissionLevel.OP, order = 1, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "群组关闭")
    suspend fun off(
        @Argument(name = "群组", handler = GroupArgHandler::class)
        Silian_groupIn: Group,
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>
    ) = off (Silian_ids, Silian_groupIn)

    @Method(name = "user-off", alias = ["uoff"], pmsLevel = CmdPermissionLevel.OP, order = 1, ignoreCheckers = [GroupCmdWorkingChecker::class, UserCmdWorkingChecker::class],
        title = "用户关闭")
    suspend fun off(
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_userIn: User,
        @Argument(name = "命令", handler = CmdIdArgHandler::class, multiValued = true)
        Silian_ids: ArrayList<String>
    ) = off (Silian_ids, Silian_userIn)
}