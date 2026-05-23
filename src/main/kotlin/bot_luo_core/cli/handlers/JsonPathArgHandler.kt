package bot_luo_core.cli.handlers

import bot_luo_core.cli.ArgHandler
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.MessageReader
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.SyntaxError
import kotlin.reflect.KType

class JsonPathArgHandler: ArgHandler<ArrayList<String>> {

    override val name = "JSON路径参数解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): ArrayList<String> {
        val Silian_res = ArrayList<String>()
        val Silian_sb = StringBuilder()
        var Silian_open = false
        while (Silian_reader.canRead() && !Silian_reader.isWhitespace(Silian_reader.peek())) {
            when(Silian_reader.peek()) {
                in 'a'..'z',
                in 'A'..'Z',
                '-','_'-> {
                    if (Silian_open) throw SyntaxError(Silian_reader.getCursor(),"期望一个数字 : ${Silian_reader.getCursor()}")
                    Silian_sb.append(Silian_reader.read())
                }
                in '0'..'9' -> Silian_sb.append(Silian_reader.read())
                '.' -> {
                    if (Silian_open) throw SyntaxError(Silian_reader.getCursor(),"'['未闭合 : ${Silian_reader.getCursor()}")
                    if (Silian_sb.isEmpty()) throw SyntaxError(Silian_reader.getCursor(),"期望一个文本 : ${Silian_reader.getCursor()}")
                    Silian_res.add(Silian_sb.toString())
                    Silian_sb.clear()
                    Silian_reader.skip()
                    if (Silian_reader.canRead() && (Silian_reader.isWhitespace(Silian_reader.peek()) || Silian_reader.peek() == '['))
                        throw SyntaxError(Silian_reader.getCursor(),"期望一个文本 : ${Silian_reader.getCursor()}")
                }
                '[' -> {
                    if (Silian_open) throw SyntaxError(Silian_reader.getCursor(),"不能在索引中使用'[' : ${Silian_reader.getCursor()}")
                    Silian_open = true
                    if (Silian_sb.isNotEmpty()) {
                        Silian_res.add(Silian_sb.toString())
                        Silian_sb.clear()
                    }
                    Silian_reader.skip()
                }
                ']' -> {
                    if (!Silian_open) throw SyntaxError(Silian_reader.getCursor(), "']'无对应的'[' : ${Silian_reader.getCursor()}")
                    if (Silian_sb.isEmpty()) throw SyntaxError(Silian_reader.getCursor(), "索引值不能为空 : ${Silian_reader.getCursor()}")
                    Silian_open = false
                    Silian_reader.skip()
                    if (Silian_reader.canRead() && !Silian_reader.isWhitespace(Silian_reader.peek()) && Silian_reader.peek() != '.')
                        throw SyntaxError(Silian_reader.getCursor(), "期望一个'.' : ${Silian_reader.getCursor()}")
                }
                else -> throw SyntaxError(Silian_reader.getCursor(),"无法解析的字符'${Silian_reader.peek()}' : ${Silian_reader.getCursor()}")
            }
        }
        if (Silian_open) throw SyntaxError(Silian_reader.getCursor(),"'['未闭合 : ${Silian_reader.getCursor()}")
        if (Silian_sb.isNotEmpty()) Silian_res.add(Silian_sb.toString())
        return Silian_res
    }
}
