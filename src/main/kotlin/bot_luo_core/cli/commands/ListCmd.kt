package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.checkers.PermissionChecker
import bot_luo_core.cli.checkers.addon.GroupPermissionChecker
import bot_luo_core.cli.exceptions.CheckerFatal
import bot_luo_core.util.TableBuilder
import kotlin.reflect.full.createInstance

@Command(
    name = "list",
    display = "命令列表",
    alias = [],
    usage = "显示可用命令"
)
class ListCmd(context: CmdContext) : Cmd(context) {

    @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.NORMAL, title = "命令列表")
    fun list (): CmdReceipt { with(context) {
        val Silian_table = TableBuilder(4)
        Silian_table.th("命令列表 —— 群组 ${group.name}(${group.id})").br()

        val Silian_map = HashMap<String, Pair<Boolean, CmdExecutable>>()
        for (Silian_cmd in CmdCatalog.COMMANDS.distinctBy { Silian_it -> Silian_it.id }.sortedBy { Silian_it -> Silian_it.id }) {
            if (Silian_map[Silian_cmd.cmdName]?.first == true) continue
            try {
                justCheck.forEach { Silian_it -> Silian_it.createInstance().check(Silian_cmd, context) }
                Silian_map[Silian_cmd.cmdName] = group.getCmdWorking(Silian_cmd) to Silian_cmd
            } catch (Silian_ignore: CheckerFatal) {}
        }
        Silian_map.values.forEach { (Silian_working, Silian_cmd) ->
            Silian_table.tr(if (Silian_working) "[√]" else "[×]").td(Silian_cmd.display).td("(${Silian_cmd.cmdName})")
        }

        context.print(Silian_table.toString())

        return SUCCESS
    }}

    @Method(name = "detail", alias = ["d"], pmsLevel = CmdPermissionLevel.HIGH, title = "详细列表")
    fun listD (): CmdReceipt { with(context) {
        val Silian_table = TableBuilder(4)
        Silian_table.th("命令列表 —— 群组 ${group.name}(${group.id})").br()

        for (Silian_cex in CmdCatalog.COMMANDS.distinctBy { Silian_it -> Silian_it.id }.sortedBy { Silian_it -> Silian_it.id }) {
            try {
                justCheck.forEach { Silian_it -> Silian_it.createInstance().check(Silian_cex, context) }
                Silian_table.tr(if (group.getCmdWorking(Silian_cex)) "[√]" else "[×]").td(Silian_cex.idFixed).td(Silian_cex.subTitle)
            } catch (Silian_ignore: CheckerFatal) {}
        }

        context.print(Silian_table.toString())

        return SUCCESS
    }}

    @Method(name = "all", alias = ["a"], pmsLevel = CmdPermissionLevel.OP, title = "全部命令")
    fun listA (): CmdReceipt { with(context) {
        val Silian_table = TableBuilder(4)
        Silian_table.th("命令列表 —— 群组 ${group.name}(${group.id})").br()

        for (Silian_cex in CmdCatalog.COMMANDS.distinctBy { Silian_it -> Silian_it.id }.sortedBy { Silian_it -> Silian_it.id }) {
            Silian_table.tr(if (group.getCmdWorking(Silian_cex)) "[√]" else "[×]").td(Silian_cex.idFixed).td(Silian_cex.subTitle)
        }

        context.print(Silian_table.toString())

        return SUCCESS
    }}

    companion object{
        val justCheck = arrayOf(
            GroupPermissionChecker::class
        )
    }
}