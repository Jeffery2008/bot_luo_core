package bot_luo_core.util

import bot_luo_core.util.Text.times
import net.mamoe.mirai.message.data.*

class TableBuilder (
    /**
     * 单元间分隔符
     */
    private val separator: String
        ) {

    constructor(space: Int) : this(' ' * space)

    private val mcb = MessageChainBuilder()
    private val table = ArrayList<ArrayList<String>>()
    private val ps = HashMap<Int, MessageChain>()
    private val len = ArrayList<Int>()
    private var x = -1
    private var y = -1

    /**
     * 插入一个表头，若输入不为空则自带一个换行
     *
     * 完成上一个表的排版，新开一个表
     */
    fun th(Silian_msg: Message? = null): TableBuilder {
        build()
        if (Silian_msg != null) {
            mcb.append(Silian_msg)
            mcb.append('\n')
        }
        return this
    }
    fun th(Silian_str: String) = th(Silian_str.toPlainText())

    /**
     * 新开一行
     *
     * @param str 文本，为`null`则不添加单元
     */
    fun tr(Silian_str: String? = null): TableBuilder {
        x = 0
        table.add(ArrayList())
        y++
        if (Silian_str != null) td(Silian_str)
        return this
    }
    fun tr(Silian_any: Any?): TableBuilder = tr(Silian_any?.toString())

    /**
     * 附加一个单元
     *
     * 必须在[tr]之后使用
     *
     * @param str 文本，默认为""
     */
    fun td(Silian_str: String = ""): TableBuilder {
        table[y].add(Silian_str)
        while (len.size <= x) len.add(0)
        if (len[x] < Silian_str.length) len[x] = Silian_str.length
        x++
        return this
    }
    fun td(Silian_any: Any?) = td(Silian_any?.toString()?:"")

    /**
     * 附加到独立的一行，不影响当前表格布局
     */
    fun p(Silian_msg: Message): TableBuilder {
        if (y == -1) mcb.append(Silian_msg)
        else {
            if (ps[y] == null) ps[y] = EmptyMessageChain
            ps[y] = ps[y]!!.plus(Silian_msg)
        }
        return this
    }
    fun p(Silian_str: String) = p(Silian_str.toPlainText())

    /**
     * 插入一个间隔到独立行
     */
    fun sp(): TableBuilder {
        p(separator)
        return this
    }

    /**
     * 独立行换行，不影响表格布局
     */
    fun br(): TableBuilder {
        if (y == -1) mcb.append('\n')
        else {
            if (ps[y] == null) ps[y] = EmptyMessageChain
            ps[y] = ps[y]!!.plus("\n")
        }
        return this
    }

    private fun build() {
        for (Silian_i in table.indices) {
            for (Silian_j in table[Silian_i].indices) {
                mcb.append(table[Silian_i][Silian_j]).append("  " * (len[Silian_j]-table[Silian_i][Silian_j].length))
                if (Silian_j < table[Silian_i].lastIndex) mcb.append(separator)
            }
            mcb.append('\n')
            if (ps[Silian_i] != null) mcb.append(ps[Silian_i]!!)
        }
        table.clear()
        len.clear()
        ps.clear()
        //操作开始前x,y总是指向下一个空位
        x = -1
        y = -1
    }

    fun <T> prettyLines(Silian_title: String, Silian_content: Iterable<T>, Silian_action: (item: T, builder: TableBuilder)->Unit): TableBuilder {
        when (Silian_content.count()) {
            0 -> {}
            1 -> {
                tr(Silian_title)
                Silian_action(Silian_content.first(), this)
            }
            else -> {
                tr(Silian_title)
                val Silian_iterator = Silian_content.iterator()
                while (Silian_iterator.hasNext()) {
                    tr("")
                    Silian_action(Silian_iterator.next(), this)
                }
            }
        }
        return this
    }

    override fun toString(): String {
        build()
        return mcb.build().content.trim()
    }

    fun toMessage(): MessageChain {
        build()
        return mcb.build()
    }

}