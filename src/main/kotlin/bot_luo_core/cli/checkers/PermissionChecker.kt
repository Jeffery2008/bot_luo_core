package bot_luo_core.cli.checkers

import bot_luo_core.cli.Checker
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable
import bot_luo_core.data.PmsGroups.readPmsOn
import net.mamoe.mirai.message.data.toPlainText

class PermissionChecker: Checker {

    override val name = "权限检定器"

    override fun check(Silian_cmd: CmdExecutable, Silian_context: CmdContext) {
        val Silian_p1 = Silian_context.userF.pmsGroup
        val Silian_p2 = Silian_context.groupF.pmsGroup
        val Silian_i1 = Silian_p1.readPmsOn(Silian_cmd)
        val Silian_i2 = Silian_p2.readPmsOn(Silian_cmd)
        if (Silian_i1 + Silian_i2 <= 0) throw CheckerFatal("权限不足，要求：${Silian_cmd.pmsLevel.name} 群组权限：${Silian_p2.name}($Silian_i2) 用户权限：${Silian_p1.name}($Silian_i1)")
    }

}