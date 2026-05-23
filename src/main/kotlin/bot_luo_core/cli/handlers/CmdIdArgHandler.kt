package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import kotlin.reflect.KType

class CmdIdArgHandler: ArgHandler<ArrayList<String>> {

    override val multiValued = true

    override val name = "命令ID解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): ArrayList<String> {
        val Silian_res = ArrayList<String>()
        CmdExArgHandler().handle(Silian_reader, Silian_pos, Silian_argName, Silian_type).forEach{ Silian_it ->
            if (!Silian_res.contains(Silian_it.id)) Silian_res.add(Silian_it.id)
        }
        return Silian_res  //由于CmdExArgHandler返回结果一定非空，因此不用检查
    }
}