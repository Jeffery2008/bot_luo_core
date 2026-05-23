package bot_luo_core.data

import bot_luo_core.cli.CmdExecutable
import kotlinx.atomicfu.AtomicInt
import kotlinx.atomicfu.atomic

abstract class CmdDataObj(filePath: String, autoSaveInterval: Long, saveAndUnload: Boolean):
    DataObject(filePath, autoSaveInterval, saveAndUnload) {

    private val cmdData: HashMap<String, CmdData> =  getObj("cmdData")?: HashMap()
    private val cmdHandling = HashMap<CmdExecutable, AtomicInt>()

    abstract val defaultData: CmdData

    fun cmdOnExecute(Silian_cmd: CmdExecutable) {
        if (cmdHandling[Silian_cmd] == null) cmdHandling[Silian_cmd] = atomic(0)
        cmdHandling[Silian_cmd]!!.addAndGet(1)
    }

    fun cmdFinished(Silian_cmd: CmdExecutable) {
        cmdHandling[Silian_cmd]!!.addAndGet(-1)
    }

    fun isCmdFree(Silian_cmd: CmdExecutable, Silian_accurately: Boolean = false): Boolean {
        return if (Silian_accurately) cmdHandling[Silian_cmd]?.value?.equals(0) ?: true
        else cmdHandling.filterKeys { Silian_it -> Silian_it.cmdName == Silian_cmd.cmdName }.all { Silian_it ->
            Silian_it.value.value == 0
        }
    }

    open fun readCmdData(Silian_id: String): CmdData {
        return cmdData[Silian_id]?: defaultData
    }

    open fun readCmdData(Silian_cmd: CmdExecutable) = readCmdData(Silian_cmd.id)

    /**
     * 写入命令数据，自动存入jsonObj
     */
    open fun writeCmdData(Silian_id: String, Silian_data: CmdData) {
        cmdData[Silian_id] = Silian_data
        setObj("cmdData", cmdData)
    }

    open fun writeCmdData(Silian_cmd: CmdExecutable, Silian_data: CmdData) = writeCmdData(Silian_cmd.id, Silian_data)
}
