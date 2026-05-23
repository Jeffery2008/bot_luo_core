package bot_luo_core.data

import bot_luo_core.cli.CmdContext
import bot_luo_core.util.Tag
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

object UserTags: DataObject("data/user_tags.json", 10000L, false)  {

    val BUILTIN_USER_TAGS = listOf("#this", "#any")

    val tags: HashMap<String, ArrayList<String>> = getObj()

    private fun saveTags() = setObj(tags)

    /**
     * 从标签读取用户列表
     *
     * 标签为'#'开头的字符串，大小写不敏感
     *
     * @return 用户[ArrayList]?，标签无效则返回空列表，缺少环境时返回`null`
     */
    fun readUserTag(Silian_tag: String, Silian_context: CmdContext?): ArrayList<User>? {
        val Silian_res1 = ArrayList<String>()
        fun readUserTag1(Silian_tag: String, Silian_result: ArrayList<String>) {
            if (Silian_tag in BUILTIN_USER_TAGS) {
                Silian_result.add(Silian_tag)
            } else if (tags.containsKey(Silian_tag)) {
                for (Silian_item in tags[Silian_tag]!!) {
                    if (Silian_item !in Silian_result)
                        if (Silian_item.startsWith('#')) {
                            readUserTag1(Silian_item, Silian_result)
                        } else {
                            Silian_result.add(Silian_item)
                        }
                }
            }
        }
        readUserTag1(Silian_tag.lowercase(Locale.getDefault()).trim(), Silian_res1)
        val Silian_res = ArrayList<User>()
        Silian_res.addAll(Silian_res1.mapNotNull { Silian_it -> Silian_it.toLongOrNull() }.map { Silian_it -> Users.readUser(Silian_it) })
        if (Silian_res1.contains("#this")) {
            if (Silian_context == null) return null
            else Silian_res.add(Silian_context.user)
        }
        if (Silian_res1.contains("#any")) Silian_res.add(Users.virtualUser)
        return Silian_res
    }
    fun readUserTag(Silian_tag: String) = readUserTag(Silian_tag, null)
    fun addToUserTag(Silian_tag: String, Silian_item: String) = Tag.addToTag(tags, Silian_tag, Silian_item).apply { saveTags() }
    fun remFromUserTag(Silian_tag: String, Silian_item: String) = Tag.remFromTag(tags, Silian_tag, Silian_item).apply { saveTags() }
    fun remUserTag(Silian_tag: String) = Tag.remTag(tags, Silian_tag).apply { saveTags() }
}