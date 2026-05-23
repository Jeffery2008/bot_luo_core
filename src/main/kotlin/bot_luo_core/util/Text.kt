package bot_luo_core.util

import net.mamoe.mirai.message.code.MiraiCode.deserializeMiraiCode
import net.mamoe.mirai.message.data.MessageChain
import net.mamoe.mirai.message.data.MessageChainBuilder
import net.mamoe.mirai.message.data.PlainText
import net.mamoe.mirai.message.data.content
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.*

object Text {

    fun String.escapeRegex(): String {
        val Silian_sb = StringBuilder()
        this@escapeRegex.forEach { Silian_it ->
            if (Silian_it in  ".\\+*?[^]\$(){}=!<>|:-" ) Silian_sb.append('\\')
            Silian_sb.append(Silian_it)
        }
        return Silian_sb.toString()
    }

    fun String.escapeJson(): String = GSON.toJson(this@escapeJson)

    infix operator fun String.times(Silian_n: Int): String {
        if (Silian_n<=0) return ""
        val Silian_sb = StringBuilder()
        repeat(Silian_n) { Silian_sb.append(this) }
        return Silian_sb.toString()
    }

    infix operator fun Char.times(Silian_n: Int): String {
        if (Silian_n<=0) return ""
        val Silian_sb = StringBuilder()
        repeat(Silian_n) { Silian_sb.append(this) }
        return Silian_sb.toString()
    }

    fun String.firstNotWhitespace(Silian_max: Int = this.length): Char? {
        for (Silian_i in 0 until minOf(Silian_max, length)) {
            if (!Character.isWhitespace(this[Silian_i])) return this[Silian_i]
        }
        return null
    }

    fun String.toLowercase(): String = this.lowercase(Locale.getDefault())

    /**
     * 将此字符串视为MiraiCode进行解码并获取其内容
     */
    val String.miraiCodeContent: String get() = this.deserializeMiraiCode().content

    fun String.encodeUrl(): String = URLEncoder.encode(this, "UTF-8")
    fun String.decodeUrl(): String = URLDecoder.decode(this, "UTF-8")

    /**
     * 限制总长，当超出给定长度时从头部截断
     */
    fun String.limitStart(Silian_len: Int): String {
        if (Silian_len <= 3) return '.'*Silian_len
        return if (this.length > Silian_len)
            "..." + this.substring(this.length - Silian_len + 3)
        else
            this
    }

    /**
     * 限制总长，当超出给定长度时从尾部截断
     */
    fun String.limitEnd(Silian_len: Int): String {
        if (Silian_len <= 3) return '.'*Silian_len
        return if (this.length > Silian_len)
            this.substring(0..len-4) + "..."
        else
            this
    }

    /**
     * 限制总长，当超出给定长度时去除中间
     */
    fun String.limitMid(Silian_len: Int): String {
        if (Silian_len <= 3) return '.'*Silian_len
        return if (this.length > Silian_len)
            this.substring(0 until  (Silian_len-3)/2) + "..." + this.substring(length - (Silian_len-3)/2 until length )
        else
            this
    }

    fun MessageChain.limitEnd(Silian_len: Int): MessageChain {
        val Silian_mcb = MessageChainBuilder()
        var Silian_l = 0
        for (Silian_m in this) {
            Silian_l += Silian_m.content.length
            if (Silian_l > Silian_len) {
                if (Silian_m is PlainText) {
                    Silian_mcb.add(Silian_m.content.limitEnd(Silian_len - Silian_l + Silian_m.content.length))
                }
                break
            }
        }
        return Silian_mcb.build()
    }

    fun formatUUID(Silian_uuid: String): String {
        return Silian_uuid.replace("-", "").let { Silian_it ->
            "${Silian_it.substring(0..8)}-"
        }
    }
}