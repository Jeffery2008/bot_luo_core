package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.checkers.PermissionChecker
import bot_luo_core.cli.checkers.addon.GroupPermissionChecker
import bot_luo_core.cli.exceptions.CheckerFatal
import bot_luo_core.cli.handlers.CmdExArgHandler
import bot_luo_core.util.TableBuilder
import kotlin.reflect.full.createInstance

/**
 * ## 使用自定义帮助 ##
 *
 * 自定义一个有相同[Command]注解的命令类并注册以定义帮助
 *
 * 例如：
 *
 * ```
 *
 * @Command(
 *  name = "help",
 *  display = "帮助",
 *  alias = ["?","？"]
 *  )
 *  class HelpCmd(context: CmdContext) : Cmd(context) {
 *
 *      @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.NORMAL, order = 0)
 *      suspend fun help(): CmdReceipt {
 *          context.sendMessage("这是您点的帮助")
 *          return SUCCESS
 *      }
 *  }
 *
 * ```
 */
@Command(
    name = "help",
    display = "帮助",
    alias = ["?","？"]
)
class HelpCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  cmd  ========================  */

    @Method(name = "cmd", alias = ["c"], pmsLevel = CmdPermissionLevel.NORMAL)
    suspend fun helpCmd(
        @Argument(name = "命令", required = true, handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>
    ): CmdReceipt {

        val Silian_filtered = Silian_cmds.filter { Silian_it ->
            try {
                justCheck.forEach{Silian_checker -> Silian_checker.createInstance().check(Silian_it,context)}
                true
            } catch (Silian_ignore: CheckerFatal) {
                false
            }
        }

        return if (Silian_filtered.isEmpty()) {
            context.sendMessageWithLog("帮助 —— 403 Forbidden")
            FATAL
        } else {
            context.sendMessageWithLog(cmdHelpGen(Silian_filtered)!!)
            SUCCESS
        }
    }

    companion object {

        val justCheck = arrayOf(
            GroupPermissionChecker::class
        )

        fun cmdHelpGen(Silian_cmds: List<CmdExecutable>): String? {
            if (Silian_cmds.isEmpty()) return null
            val Silian_table = TableBuilder(4)
            Silian_cmds.groupBy { Silian_it -> Silian_it.cmdName }.forEach{ (Silian_k ,Silian_v ) ->
                val Silian_map = HashMap<String, ArrayList<CmdExecutable>>()
                val Silian_spl = ArrayList<String>()
                for (Silian_c in Silian_v) {
                    if (Silian_map[Silian_c.methName] == null) Silian_map[Silian_c.methName] = ArrayList()
                    Silian_map[Silian_c.methName]!!.add(Silian_c)
                    Silian_c.simples.forEach { Silian_it ->
                        Silian_spl.add(Silian_c.head+"  "+Silian_it)
                    }
                }
                Silian_table.th("帮助 —— 命令($Silian_k)[${Silian_v[0].cmdHead.joinToString(",")}]").br()
                Silian_table.p(Silian_v[0].usage).br().br()
                Silian_map.forEach { (_ ,Silian_value ) ->
                    Silian_table.prettyLines(Silian_value[0].subTitle, Silian_value) { Silian_item, Silian_builder ->
                        Silian_builder.td(Silian_item.headPara).td(Silian_item.getParasFormat())
                    }.td(Silian_value[0].subUsage)
                }
                Silian_table.th().prettyLines("示例：",Silian_spl) { Silian_item, Silian_builder ->
                    Silian_builder.td(Silian_item)
                }
                Silian_table.th().prettyLines("说明：",Silian_v[0].caption.toList()) { Silian_item, Silian_builder ->
                    Silian_builder.td(Silian_item)
                }
                Silian_table.th().prettyLines("注意：",Silian_v[0].notice.toList()) { Silian_item, Silian_builder ->
                    Silian_builder.td(Silian_item)
                }
            }
            return Silian_table.toString()
        }
    }
}