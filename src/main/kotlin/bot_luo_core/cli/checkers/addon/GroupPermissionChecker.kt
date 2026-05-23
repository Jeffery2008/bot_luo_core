package bot_luo_core.cli.checkers.addon

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable
import bot_luo_core.data.PmsGroups.readPmsOn

class GroupPermissionChecker: Checker {

    override val name = "群组权限检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) {
        val Silian_p = Silian_context.group.pmsGroup
        val Silian_i = Silian_p.readPmsOn(Silian_cmd)
        if (Silian_i <= 0) throw CheckerFatal("群组权限不足，要求：${Silian_cmd.pmsLevel.name} 群组权限：${Silian_p.name}($Silian_i)")
    }
}