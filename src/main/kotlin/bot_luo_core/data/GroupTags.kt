package bot_luo_core.data

import bot_luo_core.cli.CmdContext
import bot_luo_core.util.Tag
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

object GroupTags: DataObject("data/group_tags.json", 10000L, false) {

    val BUILTIN_GROUP_TAGS = listOf("#this", "#none")

    val tags: HashMap<String, ArrayList<String>> = getObj()

    private fun saveTags() = setObj(tags)

    /**
     * 从标签读取群组列表
     *
     * 标签为'#'开头的字符串，大小写不敏感
     *
     * "#none"指向私聊虚拟群组(0)
     *
     * @return 群组[ArrayList]?，标签无效则返回空列表，缺少环境时返回`null`
     */
    fun readGroupTag(Silian_tag: String, Silian_context: CmdContext?): ArrayList<Group>? {
        val Silian_res1 = ArrayList<String>()
        fun readGroupTag1(Silian_tag: String, Silian_result: ArrayList<String>) {
            if (Silian_tag in BUILTIN_GROUP_TAGS) {
                Silian_result.add(Silian_tag)
            } else if (tags.containsKey(Silian_tag)) {
                for (Silian_item in tags[Silian_tag]!!) {
                    if (Silian_item !in Silian_result)
                        if (Silian_item.startsWith('#')) {
                            readGroupTag1(Silian_item, Silian_result)
                        } else {
                            Silian_result.add(Silian_item)
                        }
                }
            }
        }
        readGroupTag1(Silian_tag.lowercase(Locale.getDefault()).trim(), Silian_res1)
        val Silian_res = ArrayList<Group>()
        Silian_res.addAll(Silian_res1.mapNotNull { Silian_it -> Silian_it.toLongOrNull() }.map { Silian_it -> Groups.readGroup(Silian_it) })
        if (Silian_res1.contains("#this")) {
            if (Silian_context == null) return null
            else Silian_res.add(Silian_context.group)
        }
        if (Silian_res1.contains("#none")) Silian_res.add(Groups.virtualGroup)
        return Silian_res
    }
    fun readGroupTag(Silian_tag: String) = readGroupTag(Silian_tag,null)
    fun addToGroupTag(Silian_tag: String, Silian_item: String) = Tag.addToTag(tags, Silian_tag, Silian_item).apply { saveTags() }
    fun remFromGroupTag(Silian_tag: String, Silian_item: String) = Tag.remFromTag(tags, Silian_tag, Silian_item).apply { saveTags() }
    fun remGroupTag(Silian_tag: String) = Tag.remTag(tags, Silian_tag).apply { saveTags() }
}