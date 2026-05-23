package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.ContextNeeded
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.SyntaxError
import bot_luo_core.util.Time
import java.text.ParseException
import java.util.*
import kotlin.reflect.KType

class TimeArgHandler: ArgHandler<Long> {

    override val name = "时间参数解析器"

    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Long {
        if (Silian_reader.canRead() && Silian_reader.peek()=='~') {
            Silian_context?: throw ContextNeeded(Silian_pos, "~")
            Silian_reader.skip()
            if (!Silian_reader.canRead()) return Silian_context.time
            val Silian_calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT+08:00"))
            val Silian_back = Silian_reader.peek() == '-'
            if (Silian_reader.peek() in "-+") Silian_reader.skip()
            var Silian_i = 0
            while (Silian_reader.canRead() && !Character.isWhitespace(Silian_reader.peek())) {
                when (val Silian_c = Silian_reader.read()) {
                    in '0'..'9' -> {
                        Silian_i *= 10
                        Silian_i += Silian_c - '0'
                    }
                    'd' -> {
                        if (Silian_back) Silian_i *= -1
                        Silian_calendar.add(Calendar.DAY_OF_MONTH,Silian_i)
                        Silian_i = 0
                    }
                    'h' -> {
                        if (Silian_back) Silian_i *= -1
                        Silian_calendar.add(Calendar.HOUR_OF_DAY,Silian_i)
                        Silian_i = 0
                    }
                    'm' -> {
                        if (Silian_back) Silian_i *= -1
                        Silian_calendar.add(Calendar.MINUTE,Silian_i)
                        Silian_i = 0
                    }
                    's' -> {
                        if (Silian_back) Silian_i *= -1
                        Silian_calendar.add(Calendar.SECOND,Silian_i)
                        Silian_i = 0
                    }
                    else -> throw SyntaxError(Silian_pos,"无效的时间单位 $Silian_c")
                }
            }
            return Silian_calendar.timeInMillis + if (Silian_back) -Silian_i else Silian_i
        } else {
            val Silian_str = Silian_reader.readString()
            try {
                return Time.parse(Silian_str)
            } catch (Silian_e: ParseException) {
                throw HandlerFatal(Silian_str, Silian_argName, Silian_pos, Silian_type)
            }

        }
    }
}