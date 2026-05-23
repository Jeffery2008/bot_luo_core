package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import java.util.*
import kotlin.reflect.KType

/**
 * # 默认参数解析器
 *
 * 根据参数的类型自动处理以下类型
 * - [String]
 * - [Int]
 * - [Long]
 * - [Float]
 * - [Double]
 * - [Boolean]
 *
 * 当给定的类型不在以上范围内时读取String并返回
 */
class DefaultArgHandler: ArgHandler<Any> {

    override val name = "默认参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Any {
        if (Silian_type == null) return Silian_reader.readString()
        val Silian_input = Silian_reader.readString()
        return when (Silian_type.classifier) {
            String::class -> Silian_input
            Int::class -> Silian_input.toIntOrNull()?:throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
            Long::class -> Silian_input.toLongOrNull()?:throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
            Float::class -> Silian_input.toFloatOrNull()?:throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
            Double::class -> Silian_input.toDoubleOrNull()?:throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
            Boolean::class -> Silian_input.lowercase(Locale.getDefault()).toBooleanStrictOrNull()?:throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
            else -> throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        }
    }

}
