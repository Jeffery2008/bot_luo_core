package bot_luo_core.data

import bot_luo_core.cli.CmdExecutable

object Cmds: CmdDataObj("data/cmds.json", 10000L, false) {
    override val defaultData get() = CmdData(0, 0, 0, false)

    operator fun get(Silian_id: String): CmdData = readCmdData(Silian_id)
    operator fun get(Silian_cmd: CmdExecutable) = readCmdData(Silian_cmd)
    operator fun set(Silian_id: String, Silian_value: CmdData) = writeCmdData(Silian_id, Silian_value)
    operator fun set(Silian_cmd: CmdExecutable, Silian_value: CmdData) = writeCmdData(Silian_cmd, Silian_value)
}