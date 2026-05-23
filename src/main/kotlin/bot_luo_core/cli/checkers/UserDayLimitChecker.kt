package bot_luo_core.cli.checkers

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable
import bot_luo_core.util.Time.isSameDayTo
import net.mamoe.mirai.message.data.toPlainText

class UserDayLimitChecker: Checker {

    override val name = "用户当日次数检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) { with(Silian_context) {
        val Silian_limit = group.getObj<Long>("${Silian_cmd.id}_userDayLimit")?: 0
        val Silian_data = user.readCmdData(Silian_cmd)
        if (Silian_limit > 0) {
            if (time isSameDayTo Silian_data.lastTime) {
                if (Silian_data.dayCount >= Silian_limit) throw CheckerFatal(
                    "恁改天吧".toPlainText(),
                    "达到当日次数限制 $Silian_limit"
                )
            }
        }
    } }
}