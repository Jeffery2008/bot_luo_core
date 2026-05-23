package bot_luo_core.cli.checkers

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable
import bot_luo_core.util.Time
import net.mamoe.mirai.message.data.toPlainText

class UserCDChecker: Checker {

    override val name = "用户冷却检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) { with(Silian_context) {
        val Silian_cd = group.getObj<Long>("${Silian_cmd.id}_userCD")?: 0
        val Silian_wait = Silian_cd + user.readCmdData(Silian_cmd).lastTime - time
        if (Silian_cd > 0 && Silian_wait > 0) throw CheckerFatal(
            "恁缓${Time.formatSpanE(Silian_wait)}吧".toPlainText(),
            "用户冷却中"
        )
    } }
}