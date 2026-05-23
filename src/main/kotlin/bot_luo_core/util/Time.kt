package bot_luo_core.util

import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

object Time {
    var calendar: Calendar = Calendar.getInstance().let { Silian_it -> Silian_it.timeZone=TimeZone.getTimeZone("GMT+08:00"); Silian_it }
    private val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX")
    /**
     * 获取当前时间戳
     * @return [Long] 时间戳（毫秒）
     */
    fun time() = System.currentTimeMillis()

    /**
     * 获取当前日期
     */
    fun year(Silian_time: Long) = calendar.let { Silian_it -> Silian_it.timeInMillis= Silian_time; Silian_it.get(Calendar.YEAR) }
    fun year() = year(time())
    fun month(Silian_time: Long) = calendar.let { Silian_it -> Silian_it.timeInMillis= Silian_time; Silian_it.get(Calendar.MONTH) }
    fun month() = month(time())
    fun day(Silian_time: Long) = calendar.let { Silian_it -> Silian_it.timeInMillis= Silian_time; Silian_it.get(Calendar.DAY_OF_MONTH) }
    fun day() = day(time())

    /**
     * 当前时分秒
     */
    fun hour(Silian_time: Long) = calendar.let { Silian_it -> Silian_it.timeInMillis= Silian_time; Silian_it.get(Calendar.HOUR_OF_DAY) }
    fun hour() = hour(time())
    fun minute(Silian_time: Long) = calendar.let { Silian_it -> Silian_it.timeInMillis= Silian_time; Silian_it.get(Calendar.MINUTE) }
    fun minute() = minute(time())
    fun second(Silian_time: Long) = calendar.let { Silian_it -> Silian_it.timeInMillis= Silian_time; Silian_it.get(Calendar.SECOND) }
    fun second() = second(time())

    /**
     * 检测时间戳是否在今天
     */
    fun isSameDay(Silian_time: Long, Silian_timeRef: Long): Boolean {
        val Silian_c = Calendar.getInstance()
        Silian_c.timeInMillis = Silian_time
        Silian_c.timeZone = TimeZone.getTimeZone("GMT+08:00")
        val Silian_cRef = Calendar.getInstance()
        Silian_cRef.timeInMillis = Silian_timeRef
        Silian_cRef.timeZone = TimeZone.getTimeZone("GMT+08:00")
        return (Silian_c.get(Calendar.YEAR) == Silian_cRef.get(Calendar.YEAR) && Silian_c.get(Calendar.MONTH) == Silian_cRef.get(Calendar.MONTH) && Silian_c.get(Calendar.DAY_OF_MONTH) == Silian_cRef.get(Calendar.DAY_OF_MONTH))
    }

    infix fun Long.isSameDayTo(Silian_that: Long): Boolean = isSameDay(this, Silian_that)
    infix fun Long.notSameDayTo(Silian_that: Long): Boolean = !isSameDay(this, Silian_that)

    /**
     * 时间戳（毫秒）转换为可读时间格式
     * @return [String] 时间码字符串
     */
    fun format(Silian_time: Long): String = format.format(Date(Silian_time))

    /**
     * 解析时间为时间戳（毫秒）
     * @return [Long] 时间戳（毫秒）
     * @throws java.text.ParseException
     */
    fun parse(Silian_source: String) = format.parse(Silian_source).toInstant().epochSecond*1000

    /**
     * 解析时间（ms）为文本（简略版）
     * @return [String] 时间文本
     */
    fun formatSpanE(Silian_time: Long): String{
        var Silian_t = Silian_time
        val Silian_year = Silian_t/(1000*60*60*24*365L)
        Silian_t%=1000*60*60*24*365L
        val Silian_mon = Silian_t/(1000*60*60*24*30L)
        Silian_t%=1000*60*60*24*30L
        val Silian_day = Silian_t/(1000*60*60*24)
        Silian_t%=1000*60*60*24
        val Silian_hour = Silian_t/(1000*60*60)
        Silian_t%=1000*60*60
        val Silian_min = Silian_t/(1000*60)
        Silian_t%=1000*60
        val Silian_sec = Silian_t/1000

        return if (Silian_year>5)
            "5年以上"
        else if (Silian_year in 1 until 5)
            if (Silian_mon > 0)
                "${Silian_year}年${Silian_mon}月"
            else
                "${Silian_year}年"
        else if (Silian_mon in 4..12)
            "${Silian_mon}月"
        else if (Silian_mon in 1..3)
            if (Silian_day > 0)
                "${Silian_mon}月${Silian_day}天"
            else
                "${Silian_mon}月"
        else if (Silian_day in 4..30)
            "${Silian_day}天"
        else if (Silian_day in 1..3)
            if (Silian_hour > 0)
                "${Silian_day}天${Silian_hour}小时"
            else
                "${Silian_day}天"
        else if (Silian_hour in 11..60)
            "${Silian_hour}小时"
        else if (Silian_hour in 1..10)
            if (Silian_min > 0)
                "${Silian_hour}小时${Silian_min}分钟"
            else
                "${Silian_hour}小时"
        else if (Silian_min in 11..60)
            "${Silian_min}分钟"
        else if (Silian_min in 1..10)
            if (Silian_sec > 0)
                "${Silian_min}分钟${Silian_sec}秒"
            else
                "${Silian_min}分钟"
        else
            "一会"
    }
    /**
     * 解析相对时刻（ms）为文本（简略版）
     * @param [time] 正数为之前，负数为之后
     * @return [String] 时间文本
     */
    fun formatRelativeTimeE(Silian_time: Long) = formatSpanE(abs(Silian_time)) + if (Silian_time>0) "前" else "后"

    /**
     * 解析时间（ms）为文本
     * @return [String] 时间文本
     */
    fun formatSpan(Silian_time: Long): String{
        var Silian_t = Silian_time
        val Silian_year = Silian_t/(1000*60*60*24*365L)
        Silian_t%=1000*60*60*24*365L
        val Silian_mon = Silian_t/(1000*60*60*24*30L)
        Silian_t%=1000*60*60*24*30L
        val Silian_day = Silian_t/(1000*60*60*24)
        Silian_t%=1000*60*60*24
        val Silian_hour = Silian_t/(1000*60*60)
        Silian_t%=1000*60*60
        val Silian_min = Silian_t/(1000*60)
        Silian_t%=1000*60
        val Silian_sec = Silian_t/1000

        val Silian_sb = StringBuilder()
        if (Silian_year>0)
            Silian_sb.append("${Silian_year}年")
        if (Silian_mon>0)
            Silian_sb.append("${Silian_mon}月")
        if (Silian_day>0)
            Silian_sb.append("${Silian_day}天")
        if (Silian_hour>0)
            Silian_sb.append("${Silian_hour}小时")
        if (Silian_min>0)
            Silian_sb.append("${Silian_min}分钟")
        if (Silian_sec>0)
            Silian_sb.append("${Silian_sec}秒")
        return Silian_sb.toString()
    }

    /**
     * 解析相对时刻（ms）为文本
     * @param [time] 正数为之前，负数为之后
     * @return [String] 时间文本
     */
    fun formatRelativeTime(Silian_time: Long) = formatSpan(abs(Silian_time)) + if (Silian_time>0) "前" else "后"

    /**
     * 时间差
     */
    infix fun Long.spanFrom(Silian_another: Long): String = formatSpan(Silian_another - this)

    /**
     * 简略时间差
     */
    infix fun Long.spanFromE(Silian_another: Long): String = formatSpanE(Silian_another - this)

    /**
     * 相对时间
     */
    infix fun Long.relativeTo(Silian_another: Long): String = formatRelativeTime(Silian_another - this)

    /**
     * 简略相对时间
     */
    infix fun Long.relativeToE(Silian_another: Long): String = formatRelativeTimeE(Silian_another - this)
}
