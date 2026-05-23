package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import net.mamoe.mirai.message.data.Image
import net.mamoe.mirai.message.data.content
import kotlin.reflect.KType

class ImageArgHandler: ArgHandler<Image> {
    override val name: String = "图片参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Image {
        return Silian_reader.readImage()?: throw HandlerFatal(Silian_reader.readMessage().content, Silian_argName, Silian_pos, Silian_type)
    }
}