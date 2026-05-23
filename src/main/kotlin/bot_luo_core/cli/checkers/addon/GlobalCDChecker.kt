package bot_luo_core.cli.checkers.addon

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable
import bot_luo_core.data.Cmds
import bot_luo_core.util.Time
import net.mamoe.mirai.message.data.toPlainText

class GlobalCDChecker: Checker {

    override val name = "命令冷却检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) { with(Silian_context) {
        val Silian_cd = Cmds.getObj<Long>("${Silian_cmd.id}_CD") ?: 0
        val Silian_wait = Silian_cd + Cmds[Silian_cmd].lastTime - time
        if (Silian_cd > 0 && Silian_wait > 0) throw CheckerFatal(
            "等${Time.formatSpanE(Silian_wait)}吧，命令全局冷却中".toPlainText(),
            "命令全局冷却中"
        )
    } }
}