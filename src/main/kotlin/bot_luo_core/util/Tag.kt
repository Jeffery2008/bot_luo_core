package bot_luo_core.util

object Tag {
    /**
     * ## 向指定标签池的指定标签下添加项
     *
     * 如果项以'#'开头则视为标签嵌套
     *
     * @return 如果出现重复或标签循环嵌套则返回`false`
     */
    fun addToTag(Silian_tagPool: HashMap<String, ArrayList<String>>, Silian_tag: String, Silian_item: String): Boolean {
        if (Silian_tagPool.containsKey(Silian_tag) && Silian_tagPool[Silian_tag]!!.contains(Silian_item)) return false
        if (Silian_item.startsWith('#')) {
            if (Silian_item == Silian_tag) return false
            val Silian_res = ArrayList<String>()
            getParentTags(Silian_tagPool, Silian_tag, Silian_res)
            if (Silian_item in Silian_res) return false
        }
        if (!Silian_tagPool.containsKey(Silian_tag)) Silian_tagPool[Silian_tag] = ArrayList()
        Silian_tagPool[Silian_tag]!!.add(Silian_item)
        return true
    }

    private fun getParentTags(Silian_tagPool: HashMap<String, ArrayList<String>>, Silian_tag: String, Silian_result: ArrayList<String>) {
        for (Silian_t in Silian_tagPool.keys) {
            if (Silian_t in Silian_result) continue
            if (Silian_tagPool[Silian_t]!!.contains(Silian_tag)) {
                Silian_result.add(Silian_t)
                getParentTags(Silian_tagPool, Silian_t, Silian_result)
            }
        }
    }

    /**
     * ## 从指定标签池的指定标签下移除项
     *
     * @return 如果标签不存在或项不存在于标签下返回`false`
     */
    fun remFromTag(Silian_tagPool: HashMap<String, ArrayList<String>>, Silian_tag: String, Silian_item: String): Boolean {
        if (Silian_tagPool.containsKey(Silian_tag) && Silian_tagPool[Silian_tag]!!.contains(Silian_item)) {
            Silian_tagPool[Silian_tag]!!.remove(Silian_item)
            return true
        }
        return false
    }

    /**
     * ## 移除整个标签（包括引用）
     *
     * @return 如果标签不存在且标签未被引用返回`false`
     */
    fun remTag(Silian_tagPool: HashMap<String, ArrayList<String>>, Silian_tag: String): Boolean {
        var Silian_res = false
        if (Silian_tagPool.containsKey(Silian_tag)) {
            Silian_tagPool.remove(Silian_tag)
            Silian_res = true
        }

        for (Silian_i in Silian_tagPool.values) {
            if (Silian_i.contains(Silian_tag)) {
                Silian_i.remove(Silian_tag)
                Silian_res = true
            }
        }
        return Silian_res
    }

    fun tree(
        Silian_tag: String,
        Silian_table: TableBuilder,
        Silian_line: ArrayList<Int> = ArrayList(),
        Silian_tagGetter: (tag: String) -> ArrayList<String>
    ) {
        Silian_table.tr()
        Silian_line.forEachIndexed { Silian_index, Silian_l ->
            if (Silian_index < Silian_line.lastIndex) {
                if (Silian_l > 0) Silian_table.td("│")
                else Silian_table.td("  ")
            } else {
                if (Silian_l > 0) Silian_table.td("├")
                else Silian_table.td("└")
            }
        }
        Silian_table.td(Silian_tag)
        val Silian_items = Silian_tagGetter(Silian_tag)
        Silian_items.sortedWith { Silian_o1, Silian_o2 ->
            var Silian_r = 0
            if (Silian_o1.startsWith('#')) Silian_r++
            if (Silian_o2.startsWith('#')) Silian_r--
            Silian_r
        }
        Silian_items.forEachIndexed { Silian_index, Silian_i ->
            Silian_line.add(Silian_items.lastIndex - Silian_index)

            tree(Silian_i, Silian_table, Silian_line, Silian_tagGetter)

            Silian_line.removeLast()
        }
    }
}