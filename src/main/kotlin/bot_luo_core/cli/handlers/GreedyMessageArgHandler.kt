package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import net.mamoe.mirai.message.data.MessageChain
import net.mamoe.mirai.message.data.content
import net.mamoe.mirai.message.data.isContentEmpty
import kotlin.reflect.KType

class GreedyMessageArgHandler: ArgHandler<MessageChain> {

    override val name = "贪婪消息参数解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): MessageChain {
        val Silian_msg = Silian_reader.readRemainingMessage()
        if (Silian_msg.isContentEmpty()) throw HandlerFatal(Silian_msg.content, Silian_argName, Silian_pos, Silian_type)
        else return Silian_msg
    }
}