package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.SyntaxError
import kotlin.reflect.KType

class TimeSpanArgHandler: ArgHandler<Long> {

    override val name = "时间间隔参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Long {
        var Silian_i = 0L
        var Silian_j = 0L
        do {
            when (val Silian_c = Silian_reader.read()) {
                in '0'..'9' -> {
                    Silian_i *= 10
                    Silian_i += Silian_c - '0'
                }
                'd' -> {
                    Silian_j += Silian_i*24*60*60*1000
                    Silian_i = 0
                }
                'h' -> {
                    Silian_j += Silian_i*60*60*1000
                    Silian_i = 0
                }
                'm' -> if (Silian_reader.peek()=='s') {
                    Silian_j += Silian_i
                    Silian_i = 0
                    Silian_reader.skip()
                } else {
                    Silian_j += Silian_i*60*1000
                    Silian_i = 0
                }
                's' -> {
                    Silian_j += Silian_i*1000
                    Silian_i = 0
                }
                else -> throw SyntaxError(Silian_pos,"无效的时间单位 $Silian_c")
            }
        } while (Silian_reader.canRead() && !Character.isWhitespace(Silian_reader.peek()))
        return Silian_j+Silian_i
    }
}