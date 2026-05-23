package bot_luo_core.cli.commands

import bot_luo_core.bot.BotLuo
import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.data.*
import bot_luo_core.util.TableBuilder
import bot_luo_core.util.Text.limitStart
import bot_luo_core.util.Time.relativeTo
import java.text.DecimalFormat

@Command(
    name = "debug",
    display = "调试",
    alias = ["dbg","打不过"],
    usage = "显示调试信息，调试命令"
)
class DebugCmd(context: CmdContext) : Cmd(context) {

    @Suppress("UNCHECKED_CAST")
    @Method(name = "", alias = ["show"], pmsLevel = CmdPermissionLevel.DEBUG)
    fun show (): CmdReceipt {
        val Silian_table = TableBuilder(2)
        Silian_table.th("调试信息 ——").br()
        Silian_table.tr("ST:").td( BotLuo.startAt relativeTo context.time)
        Silian_table.tr("MEM:").td(formatMem(Runtime.getRuntime().totalMemory()))
        Silian_table.th()
        val Silian_gs = Groups.groups.clone() as HashMap<Long, Group>
        Silian_table.prettyLines("AG(${Silian_gs.size}):", Silian_gs.values) { Silian_item, Silian_builder ->
            Silian_builder.td("${Silian_item.name}(${Silian_item.id})")
        }
        Silian_table.th()
        val Silian_us = Users.users.clone() as HashMap<Long, User>
        Silian_table.prettyLines("AU(${Silian_us.size}):", Silian_us.values) { Silian_item, Silian_builder ->
            Silian_builder.td("${Silian_item.name}(${Silian_item.id})")
        }
        Silian_table.th()
        val Silian_sj = Data.savingJobs.clone() as HashMap<out Data, *>
        Silian_table.prettyLines("SD(${Silian_sj.size}):",Silian_sj.keys) { Silian_item, Silian_builder ->
            if (Silian_item.isChanged()) Silian_builder.td("*") else Silian_builder.td()
            Silian_builder.td(Silian_item::class.simpleName).td(Silian_item.filePath.limitStart(20))
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    companion object {
        fun formatMem(Silian_sizeIn: Long): String {
            val Silian_format = DecimalFormat(",###.##")
            var Silian_size = Silian_sizeIn.toDouble()
            if (Silian_size < 1024) return Silian_format.format(Silian_size) + "B"
            Silian_size /= 1024
            if (Silian_size < 1024) return Silian_format.format(Silian_size) + "KB"
            Silian_size /= 1024
            if (Silian_size < 1024) return Silian_format.format(Silian_size) + "MB"
            Silian_size /= 1024
            return Silian_format.format(Silian_size) + "GB"
        }
    }
}
