package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.CmdCatalog.COMMANDS
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.checkers.PermissionChecker
import bot_luo_core.cli.checkers.addon.GroupPermissionChecker
import bot_luo_core.cli.exceptions.CheckerFatal
import bot_luo_core.cli.handlers.CmdExArgHandler
import bot_luo_core.data.CmdDataObj
import bot_luo_core.data.Cmds
import bot_luo_core.util.TableBuilder
import bot_luo_core.util.Time.relativeToE
import kotlin.reflect.full.createInstance

@Command(
    name = "stat",
    display = "统计",
    alias = [],
    usage = "查看罗伯特业绩"
)
class StatCmd(context: CmdContext) : Cmd(context) {

    fun getDetail(Silian_carrier: CmdDataObj, Silian_name: String, Silian_id: String, Silian_cmds: List<CmdExecutable>): CmdReceipt {
        val Silian_filtered = Silian_cmds.filter { Silian_it ->
            try {
                justCheck.forEach { Silian_checker -> Silian_checker.createInstance().check(Silian_it, context) }
                true
            } catch (Silian_ignore: CheckerFatal) {
                false
            }
        }

        return if (Silian_filtered.isEmpty()) {
            context.print("${Silian_name}统计 —— 403 Forbidden")
            FATAL
        } else {
            val Silian_table = TableBuilder(4)
            Silian_filtered.groupBy { Silian_it -> Silian_it.cmdName }.forEach { (Silian_k, Silian_v) ->
                Silian_table.th("${Silian_name}统计 —— $Silian_id").br()
                val Silian_map = Silian_v.associateBy { Silian_it -> Silian_it.methName }
                Silian_table.prettyLines(
                    "${Silian_k}：${Silian_map.values.sumOf { Silian_carrier.readCmdData(it).totalCount }}次",
                    Silian_map.entries
                ) { (Silian_key, Silian_value), Silian_builder ->
                        Silian_builder.td("-$Silian_key:")
                        .td("${Silian_carrier.readCmdData(Silian_value).totalCount}次")
                        .td(Silian_carrier.readCmdData(Silian_value).lastTime relativeToE context.time)
                }
            }
            context.print(Silian_table.toString())
            SUCCESS
        }
    }

    fun getGeneral(Silian_carrier: CmdDataObj, Silian_name: String, Silian_id: String, Silian_cmds: ArrayList<CmdExecutable>): CmdReceipt {
        val Silian_filtered = Silian_cmds.filter { Silian_it ->
            try {
                justCheck.forEach { Silian_checker -> Silian_checker.createInstance().check(Silian_it, context) }
                true
            } catch (Silian_ignore: CheckerFatal) {
                false
            }
        }

        return if (Silian_filtered.isEmpty()) {
            context.print("${Silian_name}统计 —— 403 Forbidden")
            FATAL
        } else {
            val Silian_table = TableBuilder(4)
            Silian_table.th("${Silian_name}统计 —— $Silian_id").br()
            Silian_filtered.groupBy { Silian_it -> Silian_it.cmdName }.forEach { (Silian_k, Silian_v) ->
                val Silian_map = Silian_v.associateBy { Silian_it -> Silian_it.methName }
                val Silian_total = Silian_map.values.sumOf { Silian_carrier.readCmdData(it).totalCount }
                if (Silian_total > 0)
                Silian_table.tr("$Silian_k:")
                    .td("${Silian_total}次")
                    .td(Silian_map.values.maxOf { Silian_it -> Silian_carrier.readCmdData(Silian_it).lastTime } relativeToE context.time)
            }
            context.print(Silian_table.toString())
            SUCCESS
        }
    }

    /*  ========================  cmd  ========================  */

    @Method(name = "", alias = ["cmd", "c"], pmsLevel = CmdPermissionLevel.HIGH, title = "全局统计", order = 0)
    fun cmd (
        @Argument(name = "命令", handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>
    ): CmdReceipt = getDetail(Cmds, "全局命令", "", Silian_cmds)

    @Method(name = "", alias = ["cmd", "c"], pmsLevel = CmdPermissionLevel.HIGH, title = "全局统计", order = 1)
    fun cmd (): CmdReceipt = getGeneral(Cmds, "全局命令", "", COMMANDS)

    /*  ========================  group  ========================  */

    @Method(name = "group", alias = ["g"], pmsLevel = CmdPermissionLevel.HIGH, title = "群组统计", order = 0)
    fun group (
        @Argument(name = "命令", handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>
    ): CmdReceipt = getDetail(context.group, "群组", "${context.group.name}(${context.group.id})", Silian_cmds)

    @Method(name = "group", alias = ["g"], pmsLevel = CmdPermissionLevel.HIGH, title = "群组统计", order = 1)
    fun group (): CmdReceipt = getGeneral(context.group, "群组", "${context.group.name}(${context.group.id})", COMMANDS)

    /*  ========================  user  ========================  */

    @Method(name = "user", alias = ["u"], pmsLevel = CmdPermissionLevel.HIGH, title = "用户统计", order = 0)
    fun user (
        @Argument(name = "命令", handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>
    ): CmdReceipt = getDetail(context.user, "用户", "${context.user.name}(${context.user.id})", Silian_cmds)

    @Method(name = "user", alias = ["u"], pmsLevel = CmdPermissionLevel.HIGH, title = "用户统计", order = 1)
    fun user (): CmdReceipt = getGeneral(context.user, "用户", "${context.user.name}(${context.user.id})", COMMANDS)

    companion object {

        val justCheck = arrayOf(
            GroupPermissionChecker::class
        )
    }
}