package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.data.PmsGroup
import bot_luo_core.data.PmsGroups
import kotlin.reflect.KType

class PmsGroupArgHandler: ArgHandler<PmsGroup> {

    override val name = "权限组参数解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): PmsGroup {
        val Silian_str = Silian_reader.readString()
        return PmsGroups.getOrNull(Silian_str)?: throw HandlerFatal(Silian_str, Silian_argName, Silian_pos, Silian_type)
    }
}