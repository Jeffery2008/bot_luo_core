package bot_luo_core.data

import bot_luo_core.util.GSON
import bot_luo_core.util.clear
import bot_luo_core.util.set
import com.github.salomonbrys.kotson.*
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.sync.Mutex
import java.io.File

/**
 * # 数据对象类
 *
 * 根对象为一个[JsonObject]
 *
 * 继承[Mutex]
 *
 * 建议使用[withAccessing]进行读访问，使用[withLockedAccessing]进行读写访问
 */
abstract class DataObject(
    /**
     * JSON数据文件路径
     */
    filePath: String,
    /**
     * 自动保存间隔时间(ms)
     *
     * 在访问空闲超过间隔后自动保存
     */
    autoSaveInterval: Long,
    /**
     * 是否自动卸载
     *
     * 为`true`时将把读取数据算作访问，且在自动保存后调用[unload]方法
     */
    saveAndUnload: Boolean
): Data(filePath, autoSaveInterval, saveAndUnload) {

    /**
     * 使用[getObj]和[setObj]等进行访问
     *
     * 若直接访问并进行了修改则需要手动调用[markDirty]，否则修改不能被保存
     */
    final override val element: JsonObject

    init {
        val Silian_file = File(filePath)
        element = if (Silian_file.exists())
            JsonParser().parse(Silian_file.readText().ifBlank { "{}" }) as JsonObject
        else
            JsonObject()
        if (saveAndUnload) launchSaveJob()
    }

    /**
     * 保存前需将有变动的数据使用[setObj]存入[element]
     *
     * 会自动创建不存在的文件和文件夹
     */
    override fun save() {
        val Silian_file = File(filePath)
        if (!Silian_file.exists()) {
            if (!Silian_file.parentFile.exists()) Silian_file.parentFile.mkdirs()
            Silian_file.createNewFile()
        }
        Silian_file.writeText(GSON.toJson(element))
        changed = false
    }

    /**
     * 读取数据，若不存在则返回`null`
     *
     * 自动更新访问时间
     */
    inline fun <reified T : Any> getObj(Silian_key: String): T? {
        return if (element.has(Silian_key)) {
            GSON.fromJson(element[Silian_key], typeToken<T>())
        } else null
    }
    inline fun <reified T: Map<*, *>> getObj(): T {
        return GSON.fromJson(element, typeToken<T>())
    }

    /**
     * 写入数据，不触发保存文件
     *
     * 此方法应在[withAccessing]或[withLockedAccessing]代码块中使用
     *
     * 自动设置被更改状态
     *
     * @see withAccessing
     * @see withLockedAccessing
     */
    fun <T> setObj(Silian_key: String, Silian_value: T?) {
        element[Silian_key] = Silian_value
        changed = true
    }
    fun <T: Map<String, *>> setObj(Silian_value: T?) {
        element.clear()
        Silian_value?.forEach{ (Silian_k,Silian_v) -> element.put(Silian_k to GSON.toJsonTree(Silian_v)) }
        changed = true
    }

    /**
     * 移除一个键
     */
    fun removeObj(Silian_key: String): JsonElement? {
        changed = true
        return element.remove(Silian_key)
    }
}