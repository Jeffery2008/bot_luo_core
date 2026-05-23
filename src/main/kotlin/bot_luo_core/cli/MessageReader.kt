package bot_luo_core.cli

import bot_luo_core.cli.exceptions.SyntaxError
import net.mamoe.mirai.message.data.*
import java.lang.StringBuilder

/**
 * # 消息读取类
 *
 * 工作方式类似StringReader，增加了对多种消息类型的支持
 */
class MessageReader(val original: MessageChain) {

    constructor(msg: Message) : this(msg.toMessageChain())
    constructor(text: String) : this(PlainText(text))
    constructor(reader: MessageReader) : this(reader.original) { setCursor(reader.cursor) }

    private var cursor: Int = 0
    private val index = ArrayList<IndexedMessage>()
    private val string = original.content

    init {
        var Silian_i = 0
        for (Silian_m in original) {
            index.add(IndexedMessage(Silian_i,Silian_i+Silian_m.content.length,Silian_m))
            Silian_i += Silian_m.content.length
        }
    }

    fun getTotalLen() = string.length

    fun setCursor(Silian_c: Int) { cursor = Silian_c }
    fun getCursor() = cursor

    fun canRead() = canRead(1)
    fun canRead(Silian_len: Int): Boolean = cursor + Silian_len <= string.length

    fun peek() = string[cursor]
    fun peek(Silian_offset: Int) = string[cursor+Silian_offset]

    fun skip() { cursor++ }
    fun skip(Silian_len: Int) { cursor+=Silian_len }
    fun skipWhitespace() {
        while (canRead() && Character.isWhitespace(peek())) {
            skip()
        }
    }
    fun isWhitespace(Silian_c: Char) = Character.isWhitespace(Silian_c)
    fun read() = string[cursor++]

    fun getRead() = string.substring(0,cursor)
    fun getRemaining() = string.substring(cursor)
    fun readRemaining(): String {
        val Silian_str = getRemaining()
        setCursor(getTotalLen())
        return Silian_str
    }
    fun getRemainingMessage(): Message {
        val Silian_im = index[getIndex()]
        val Silian_mcb = MessageChainBuilder()
        val Silian_c = cursor
        if (Silian_im.message is PlainText) {
            Silian_mcb.add(Silian_im.message.content.substring(cursor-Silian_im.index))
            cursor = Silian_im.next
        }
        while (canRead()) {
            Silian_mcb.add(readMessage())
        }
        cursor = Silian_c
        return Silian_mcb.build()
    }
    fun readRemainingMessage(): MessageChain {
        val Silian_im = index.getOrNull(getIndex())?: return EmptyMessageChain
        val Silian_mcb = MessageChainBuilder()
        if (Silian_im.message is PlainText) {
            Silian_mcb.add(Silian_im.message.content.substring(cursor-Silian_im.index))
            cursor = Silian_im.next
        }
        while (canRead()) {
            Silian_mcb.add(readMessage())
        }
        return Silian_mcb.build()
    }

    fun readStringUntil(Silian_terminator: Char): String {
        val Silian_result = StringBuilder()
        var Silian_escaped = false
        while (canRead()) {
            val Silian_c = read()
            if (Silian_escaped) {
                Silian_escaped = if (Silian_c == Silian_terminator || Silian_c == '\\') {
                    Silian_result.append(Silian_c)
                    false
                } else {
                    setCursor(getCursor() - 1)
                    throw SyntaxError(getCursor(), "无效的转义")
                }
            } else if (Silian_c == '\\') {
                Silian_escaped = true
            } else if (Silian_c == Silian_terminator) {
                return Silian_result.toString()
            } else {
                Silian_result.append(Silian_c)
            }
        }
        throw SyntaxError( getCursor(), "无效的输入")
    }

    fun readStringUntilWhiteSpace(): String {
        val Silian_result = StringBuilder()
        while (canRead()) {
            if (!Character.isWhitespace(peek()) && index[getIndex()].message is PlainText)
                Silian_result.append(read())
            else
                break
        }
        return Silian_result.toString()
    }

    fun readUnquotedString(): String {
        val Silian_start = cursor
        while (canRead() && isAllowedInUnquotedString(peek()) && index[getIndex()].message is PlainText) {
            skip()
        }
        return string.substring(Silian_start, cursor)
    }

    fun readSingleMultiUnquotedString(): String {
        val Silian_start = cursor
        while (canRead() && isAllowedInSingleMultiUnquotedString(peek()) && index[getIndex()].message is PlainText) {
            skip()
        }
        return string.substring(Silian_start, cursor)
    }

    fun readSingleMultiUnquotedMessage(): Message {
        return if (index[getIndex()].message is PlainText) {
            val Silian_start = cursor
            while (canRead() && isAllowedInSingleMultiUnquotedString(peek())) {
                skip()
            }
            string.substring(Silian_start, cursor).toPlainText()
        } else {
            readMessage()
        }
    }

    fun readQuotedString(): String {
        if (!canRead()) {
            return ""
        }
        val Silian_next = peek()
        if (!isQuotedStringStart(Silian_next)) {
            throw SyntaxError( getCursor(), "非法的引用字符串头")
        }
        skip()
        return readStringUntil(Silian_next)
    }

    fun readString(): String {
        if (!canRead()) {
            return ""
        }
        val Silian_next = peek()
        if (isQuotedStringStart(Silian_next)) {
            skip()
            return readStringUntil(Silian_next)
        }
        return readUnquotedString()
    }

    fun readSingleMultiString(): String {
        if (!canRead()) {
            return ""
        }
        val Silian_next = peek()
        if (isQuotedStringStart(Silian_next)) {
            skip()
            return readStringUntil(Silian_next)
        }
        return readSingleMultiUnquotedString()
    }

    fun readSingleMultiMessage(): Message {
        if (!canRead()) {
            return "".toPlainText()
        }
        val Silian_next = peek()
        if (isQuotedStringStart(Silian_next)) {
            skip()
            return readStringUntil(Silian_next).toPlainText()
        }
        return readSingleMultiUnquotedMessage()
    }

    private fun getIndex(): Int {
        var Silian_i = 0
        while (index.size > Silian_i && index[Silian_i].next <= cursor) Silian_i++
        return Silian_i
    }

    /**
     * 获取当前位置的Message
     *
     * 不影响cursor
     */
    fun peekMessage(): Message {
        val Silian_i = getIndex()
        return index[Silian_i].message
    }

    /**
     * 读取当前位置的Message
     *
     * 读取成功会将cursor移动到下一个SingleMessage开头
     */
    fun readMessage(): Message {
        val Silian_i = getIndex()
        cursor = index[Silian_i].next
        return index[Silian_i].message
    }

    private inline fun <reified T: Message> readTypedMessage(): T? {
        val Silian_i = getIndex()
        return if (index[Silian_i].message is T) {
            cursor = index[Silian_i].next
            index[Silian_i].message as T
        } else null
    }

    fun readPlainText(): PlainText? = readTypedMessage()
    fun readImage(): Image? = readTypedMessage()
    fun readAt(): At? = readTypedMessage()
    fun readAtAll(): AtAll? = readTypedMessage()
    fun readFace(): Face? = readTypedMessage()
    fun readQuoteReply(): QuoteReply? = readTypedMessage()

    /**
     * 读取多值字符串
     *
     * 多值字符串为"()"，"[]"，"{}"包括的使用' ',',','，','\n'分隔的字符串
     * @return 读取到的多个字符串
     * @throws CmdSyntaxException
     */
    fun readMultipleString(): ArrayList<String> {
        val Silian_list = ArrayList<String>()
        if (!canRead()) {
            return Silian_list
        }
        val Silian_end = when (peek()) {
            '(' -> ')'
            '[' -> ']'
            '{' -> '}'
            else -> throw SyntaxError(getCursor(), "非法的多值字符串头")
        }
        skip()
        skipWhitespace()
        while (canRead()) {
            if (peek()==Silian_end) {
                skip()
                return Silian_list
            } else {
                Silian_list.add(readSingleMultiString())
                while (canRead() && peek() in arrayOf(' ',',','，','\n','\r')) skip()
            }
        }
        throw SyntaxError(getCursor(), "多值字符串括号未闭合")
    }

    fun readMultipleMessage(): ArrayList<Message> {
        val Silian_list = ArrayList<Message>()
        if (!canRead()) {
            return Silian_list
        }
        val Silian_end = when (peek()) {
            '(' -> ')'
            '[' -> ']'
            '{' -> '}'
            else -> throw SyntaxError(getCursor(), "非法的多值字符串头")
        }
        skip()
        skipWhitespace()
        while (canRead()) {
            if (peek()==Silian_end) {
                skip()
                return Silian_list
            } else {
                Silian_list.add(readSingleMultiMessage())
                while (canRead() && peek() in arrayOf(' ',',','，','\n','\r')) skip()
            }
        }
        throw SyntaxError(getCursor(), "多值字符串括号未闭合")
    }

    fun isQuotedStringStart(Silian_c: Char): Boolean {
        return Silian_c == '"' || Silian_c == '\''
    }

    fun isMultipleStringStart(Silian_c: Char): Boolean {
        return Silian_c in "([{"
    }

    fun isAllowedInUnquotedString(Silian_c: Char): Boolean {
        return Silian_c !in arrayOf(' ','"','\'','\n','\r')
    }

    fun isAllowedInSingleMultiUnquotedString(Silian_c: Char): Boolean {
        return Silian_c !in arrayOf(' ','"','\'','\n','\r','(',')','[',']','{','}',',','，')
    }

    /**
     * 带起止位置的[SingleMessage]
     *
     * @param next 为下一个Message的[index]
     */
    private data class IndexedMessage(
        val index: Int,
        val next: Int,
        val message: SingleMessage
    ): SingleMessage by message
}