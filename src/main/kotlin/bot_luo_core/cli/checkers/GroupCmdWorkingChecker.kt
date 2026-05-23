package bot_luo_core.cli.checkers

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable

class GroupCmdWorkingChecker: Checker {
    override val name = "群组命令启用检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) {
        if (!Silian_context.group.getCmdWorking(Silian_cmd)) throw CheckerFatal("此命令未在群组${Silian_context.group.name}(${Silian_context.group.id})启用")
    }
}