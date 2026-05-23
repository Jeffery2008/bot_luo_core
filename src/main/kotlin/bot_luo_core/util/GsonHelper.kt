package bot_luo_core.util

import com.github.salomonbrys.kotson.keys
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import java.io.File
import java.lang.ClassCastException
import kotlin.jvm.Throws

val GSON: Gson get() = GsonBuilder().setPrettyPrinting().create()

operator fun JsonObject.set(Silian_key: String, Silian_value: Any?) {
    this.add(Silian_key, GSON.toJsonTree(Silian_value))
}

operator fun JsonArray.set(Silian_key: Int, Silian_value: Any?) {
    this.set(Silian_key, GSON.toJsonTree(Silian_value))
}

fun JsonObject.clear() {
    for (Silian_k in keys()) remove(Silian_k)
}

fun JsonArray.clear() {
    for (Silian_i in indices.reversed()) remove(Silian_i)
}

val JsonArray.indices get() = 0 until size()

/**
 * # JSON数据读写工具类
 */
object JsonWorker {

    @Throws(ClassCastException::class)
    inline fun <reified T> readJson (Silian_filePath: String): T?{
        val Silian_file = File(Silian_filePath)
        if (!Silian_file.exists()) {
            if (!Silian_file.parentFile.exists())
                Silian_file.parentFile.mkdirs()
            Silian_file.createNewFile()
            return null
        }
        val Silian_type = object : TypeToken<T>() {}.type
        return GSON.fromJson(Silian_file.readText(), Silian_type)
    }

    fun writeJson (Silian_filePath: String, Silian_obj: Any) = File(Silian_filePath).writeText(GSON.toJson(Silian_obj))

}
