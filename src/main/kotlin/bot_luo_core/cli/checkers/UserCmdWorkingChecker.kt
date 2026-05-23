package bot_luo_core.cli.checkers

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable

class UserCmdWorkingChecker: Checker {
    override val name = "用户命令启用检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) {
        if (!Silian_context.user.getCmdWorking(Silian_cmd)) throw CheckerFatal("此命令未对用户${Silian_context.user.name}(${Silian_context.user.id})启用")
    }
}