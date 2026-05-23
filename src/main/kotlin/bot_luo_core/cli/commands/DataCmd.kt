package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.checkers.GroupCmdWorkingChecker
import bot_luo_core.cli.exceptions.SyntaxError
import bot_luo_core.cli.handlers.GroupArgHandler
import bot_luo_core.cli.handlers.JsonArgHandler
import bot_luo_core.cli.handlers.JsonPathArgHandler
import bot_luo_core.cli.handlers.UserArgHandler
import bot_luo_core.data.*
import bot_luo_core.util.GSON
import bot_luo_core.util.TableBuilder
import bot_luo_core.util.indices
import bot_luo_core.util.set
import com.github.salomonbrys.kotson.add
import com.github.salomonbrys.kotson.keys
import com.google.gson.*
import kotlin.jvm.Throws

@Command(
    name = "data",
    display = "数据",
    alias = [],
    usage = "查看或修改数据对象的值",
    notice = [
        "此命令涉及数据底层，设置值时请谨慎操作"
    ]
)
class DataCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  get  ========================  */

    fun get(Silian_data: Data, Silian_objName: String, Silian_objId: String = "", Silian_path: ArrayList<String> = ArrayList()): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("${Silian_objName}数据 —— $Silian_objId")
        Silian_table.p("/"+Silian_path.joinToString("/")).br().br()
        try {
            readByPath(Silian_data.element, Silian_path, Silian_table)
            context.print(Silian_table.toString())
            return SUCCESS
        } catch (Silian_e: NullPointerException) {
            Silian_table.tr("元素不存在")
        } catch (Silian_e: IndexOutOfBoundsException) {
            Silian_table.tr("数组下标超出范围")
        }
        context.print(Silian_table.toString())
        return FATAL
    }

    fun get(Silian_dataArray: DataArray, Silian_arrayName: String, Silian_arrayId: String = "", Silian_path: ArrayList<String> = ArrayList()): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("${Silian_arrayName}数据 —— $Silian_arrayId")
        Silian_table.p("/"+Silian_path.joinToString("/")).br().br()
        try {
            readByPath(Silian_dataArray.element, Silian_path, Silian_table)
            context.print(Silian_table.toString())
            return SUCCESS
        } catch (Silian_e: NullPointerException) {
            Silian_table.tr("元素不存在")
        } catch (Silian_e: IndexOutOfBoundsException) {
            Silian_table.tr("数组下标超出范围")
        }
        context.print(Silian_table.toString())
        return FATAL
    }

    @Method(name = "", alias = ["get-group","gg","g"], pmsLevel = CmdPermissionLevel.OP, ignoreCheckers = [GroupCmdWorkingChecker::class], title = "获取群组数据")
    fun getGroup (
        @Argument(name = "群组", handler = GroupArgHandler::class)
        Silian_group: Group,
        @Argument(name = "路径", required = false, handler = JsonPathArgHandler::class)
        Silian_pathIn: ArrayList<String>?
    ): CmdReceipt = get(Silian_group, "群组", "${Silian_group.name}(${Silian_group.id})", Silian_pathIn?: ArrayList())

    @Method(name = "get-user", alias = ["gu","u"], pmsLevel = CmdPermissionLevel.OP, ignoreCheckers = [GroupCmdWorkingChecker::class], title = "获取用户数据")
    fun getUser (
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_user: User,
        @Argument(name = "路径", required = false, handler = JsonPathArgHandler::class)
        Silian_pathIn: ArrayList<String>?
    ): CmdReceipt = get(Silian_user, "用户", "${Silian_user.name}(${Silian_user.id})", Silian_pathIn?: ArrayList())

    /*  ========================  set  ========================  */

    suspend fun set(Silian_dataObject: DataObject, Silian_objName: String, Silian_objId: String = "", Silian_path: ArrayList<String>, Silian_value: JsonElement): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("写入${Silian_objName}数据 —— $Silian_objId")
        Silian_table.p("/"+Silian_path.joinToString("/")).br().br()
        try { withLockedAccessing(Silian_dataObject) {
            Silian_dataObject.markDirty()
            val Silian_old = writeByPathTyped(Silian_dataObject.element, Silian_path, Silian_value)
            Silian_table.tr(formatValue(Silian_old)).td("->").td(formatValue(Silian_value))
            context.print(Silian_table.toString())
            return SUCCESS
        } } catch (Silian_e: NullPointerException) {
            Silian_table.tr("拒绝访问")
        } catch (Silian_e: IndexOutOfBoundsException) {
            Silian_table.tr("数组下标超出范围")
        }
        context.print(Silian_table.toString())
        return FATAL
    }

    suspend fun set(Silian_dataArray: DataArray, Silian_arrayName: String, Silian_arrayId: String = "", Silian_path: ArrayList<String>, Silian_value: JsonElement): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("写入${Silian_arrayName}数据 —— $Silian_arrayId")
        Silian_table.p("/"+Silian_path.joinToString("/")).br().br()
        try { withLockedAccessing(Silian_dataArray) {
            Silian_dataArray.markDirty()
            val Silian_old = writeByPathTyped(Silian_dataArray.element, Silian_path, Silian_value)
            Silian_table.tr(formatValue(Silian_old)).td("->").td(formatValue(Silian_value))
            context.print(Silian_table.toString())
            return SUCCESS
        } } catch (Silian_e: NullPointerException) {
            Silian_table.tr("拒绝访问")
        } catch (Silian_e: IndexOutOfBoundsException) {
            Silian_table.tr("数组下标超出范围")
        }
        context.print(Silian_table.toString())
        return FATAL
    }

    suspend fun set(Silian_dataObject: DataObject, Silian_objName: String, Silian_objId: String = "", Silian_path: ArrayList<String>, Silian_value: String, Silian_type: String): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("写入${Silian_objName}数据 —— $Silian_objId")
        Silian_table.p("/"+Silian_path.joinToString("/")).br().br()
        try { withLockedAccessing(Silian_dataObject) {
            Silian_dataObject.markDirty()
            val Silian_new = Silian_value castTo Silian_type
            val Silian_old = writeByPathTyped(Silian_dataObject.element, Silian_path, Silian_new)
            Silian_table.tr(formatValue(Silian_old)).td("->").td(formatValue(Silian_new))
            context.print(Silian_table.toString())
            return SUCCESS
        } } catch (Silian_e: NullPointerException) {
            Silian_table.tr("拒绝访问")
        } catch (Silian_e: IndexOutOfBoundsException) {
            Silian_table.tr("数组下标超出范围")
        }
        context.print(Silian_table.toString())
        return FATAL
    }

    suspend fun set(Silian_dataArray: DataArray, Silian_arrayName: String, Silian_arrayId: String = "", Silian_path: ArrayList<String>, Silian_value: String, Silian_type: String): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("写入${Silian_arrayName}数据 —— $Silian_arrayId")
        Silian_table.p("/"+Silian_path.joinToString("/")).br().br()
        try { withLockedAccessing(Silian_dataArray) {
            Silian_dataArray.markDirty()
            val Silian_new = Silian_value castTo Silian_type
            val Silian_old = writeByPathTyped(Silian_dataArray.element, Silian_path, Silian_new)
            Silian_table.tr(formatValue(Silian_old)).td("->").td(formatValue(Silian_new))
            context.print(Silian_table.toString())
            return SUCCESS
        } } catch (Silian_e: NullPointerException) {
            Silian_table.tr("拒绝访问")
        } catch (Silian_e: IndexOutOfBoundsException) {
            Silian_table.tr("数组下标超出范围")
        }
        context.print(Silian_table.toString())
        return FATAL
    }

    @Method(name = "set-group", alias = ["sg"], pmsLevel = CmdPermissionLevel.DEBUG, ignoreCheckers = [GroupCmdWorkingChecker::class], order = 0, title = "修改群组数据")
    suspend fun setGroup (
        @Argument(name = "群组", handler = GroupArgHandler::class)
        Silian_group: Group,
        @Argument(name = "路径", handler = JsonPathArgHandler::class)
        Silian_path: ArrayList<String>,
        @Argument(name = "值", handler = JsonArgHandler::class)
        Silian_value: JsonElement
    ): CmdReceipt = set(Silian_group, "群组", "${Silian_group.name}(${Silian_group.id})", Silian_path, Silian_value)

    @Method(name = "set-user", alias = ["su"], pmsLevel = CmdPermissionLevel.DEBUG, ignoreCheckers = [GroupCmdWorkingChecker::class], order = 0, title = "修改用户数据")
    suspend fun setUser (
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_user: User,
        @Argument(name = "路径", handler = JsonPathArgHandler::class)
        Silian_path: ArrayList<String>,
        @Argument(name = "值", handler = JsonArgHandler::class)
        Silian_value: JsonElement
    ): CmdReceipt = set(Silian_user, "用户", "${Silian_user.name}(${Silian_user.id})", Silian_path, Silian_value)

    @Method(name = "set-group", alias = ["sg"], pmsLevel = CmdPermissionLevel.DEBUG, ignoreCheckers = [GroupCmdWorkingChecker::class], order = 1, title = "修改群组数据")
    suspend fun setGroup (
        @Argument(name = "群组", handler = GroupArgHandler::class)
        Silian_group: Group,
        @Argument(name = "路径", handler = JsonPathArgHandler::class)
        Silian_path: ArrayList<String>,
        @Argument(name = "值")
        Silian_value: String,
        @Suppress("UNUSED_PARAMETER")
        @Argument(name = "as", literal = true)
        Silian_ignore: Any,
        @Argument(name = "类型")
        Silian_type: String
    ): CmdReceipt  = set(Silian_group, "群组", "${Silian_group.name}(${Silian_group.id})", Silian_path, Silian_value, Silian_type)

    @Method(name = "set-user", alias = ["su"], pmsLevel = CmdPermissionLevel.DEBUG, ignoreCheckers = [GroupCmdWorkingChecker::class], order = 1, title = "修改用户数据")
    suspend fun setUser (
        @Argument(name = "用户", handler = UserArgHandler::class)
        Silian_user: User,
        @Argument(name = "路径", handler = JsonPathArgHandler::class)
        Silian_path: ArrayList<String>,
        @Argument(name = "值")
        Silian_value: String,
        @Suppress("UNUSED_PARAMETER")
        @Argument(name = "as", literal = true)
        Silian_ignore: Any,
        @Argument(name = "类型")
        Silian_type: String
    ): CmdReceipt = set(Silian_user, "用户", "${Silian_user.name}(${Silian_user.id})", Silian_path, Silian_value, Silian_type)

    @Suppress("UNCHECKED_CAST")
    companion object {

        private infix fun String.castTo(Silian_type: String): JsonElement {
            return when (Silian_type.lowercase()) {
                "num","number","float","double" -> GSON.toJsonTree(this.toBigDecimalOrNull()?: throw SyntaxError(-1, "无法将“$this”转换为浮点数"))
                "int","integer","short","long","longlong" -> GSON.toJsonTree(this.toBigIntegerOrNull()?: throw SyntaxError(-1, "无法将“$this”转换为整数"))
                "str","string","charsequence" -> GSON.toJsonTree(this)
                "bool","boolean" -> GSON.toJsonTree(this.toBoolean())
                "null" -> if (this == "null") return JsonNull.INSTANCE else throw SyntaxError(-1, "无法将“$this”转换为Null")
                "array","list" -> if (this == "[]") return JsonArray() else throw SyntaxError(-1, "无法将“$this”转换为Array")
                "object","obj" -> if (this == "{}") return JsonObject() else throw SyntaxError(-1, "无法将“$this”转换为Object")
                else -> throw SyntaxError(-1, "未知的类型“$Silian_type”")
            }
        }

        private fun objectGet(Silian_obj: JsonObject, Silian_table: TableBuilder) {
            for ((Silian_k, Silian_v) in Silian_obj.entrySet()) {
                Silian_table.tr("$Silian_k:").td(formatValue(Silian_v))
            }
        }

        private fun arrayGet(Silian_array: JsonArray, Silian_table: TableBuilder) {
            for (Silian_i in Silian_array.indices) {
                Silian_table.tr("[$Silian_i]").td(formatValue(Silian_array[Silian_i]))
            }
        }

        private fun formatValue(Silian_value: JsonElement): String {
            return when (Silian_value) {
                is JsonPrimitive -> Silian_value.asString
                is JsonObject -> "<object: ${Silian_value.size()}>"
                is JsonArray -> "<array: ${Silian_value.size()}>"
                is JsonNull -> "null"
                else -> "<${Silian_value::class.simpleName}>"
            }
        }

        @Throws(IndexOutOfBoundsException::class, NullPointerException::class)
        private fun readByPath(Silian_obj: JsonElement, Silian_path: ArrayList<String> = ArrayList(), Silian_table: TableBuilder) {
            if (Silian_path.isEmpty()) {
                when (Silian_obj) {
                    is JsonObject -> objectGet(Silian_obj, Silian_table)
                    is JsonArray -> arrayGet(Silian_obj, Silian_table)
                    else -> Silian_table.tr(formatValue(Silian_obj))
                }
            } else {
                when (Silian_obj) {
                    is JsonObject -> {
                        val Silian_key = Silian_path[0]
                        if (!Silian_obj.has(Silian_key)) throw NullPointerException()
                        readByPath(Silian_obj[Silian_key], Silian_path.apply { removeAt(0) }, Silian_table)
                    }
                    is JsonArray -> {
                        val Silian_index = Silian_path[0].toIntOrNull() ?: throw NullPointerException()
                        if (Silian_index !in Silian_obj.indices) throw IndexOutOfBoundsException()
                        readByPath(Silian_obj[Silian_index], Silian_path.apply { removeAt(0) }, Silian_table)
                    }
                    else -> throw NullPointerException()
                }
            }
        }

        /**
         * 写入数据
         *
         * 不进行类型转换
         *
         * 返回 [Pair] (旧数据,新数据)
         */
        @Throws(NullPointerException::class)
        private fun writeByPathTyped(Silian_obj: JsonElement, Silian_path: ArrayList<String>, Silian_value: JsonElement): JsonElement {
            when (Silian_path.size) {
                0 -> throw NullPointerException()
                1 -> {
                    when (Silian_obj) {
                        is JsonObject -> {
                            val Silian_oldValue = Silian_obj[Silian_path[0]] ?: JsonNull.INSTANCE
                            if (Silian_value is JsonNull)
                                Silian_obj.remove(Silian_path[0])
                            else
                                Silian_obj[Silian_path[0]] = Silian_value
                            return Silian_oldValue
                        }
                        is JsonArray -> {
                            val Silian_index = Silian_path[0].toIntOrNull()?: throw NullPointerException()
                            if (Silian_index !in 0..obj.size()) throw IndexOutOfBoundsException()
                            val Silian_oldValue: JsonElement
                            if (Silian_index == Silian_obj.size()) {
                                Silian_oldValue = JsonNull.INSTANCE
                                if (Silian_value !is JsonNull)
                                    Silian_obj.add(Silian_value)
                            } else {
                                Silian_oldValue = Silian_obj[Silian_index] ?: JsonNull.INSTANCE
                                if (Silian_value is JsonNull)
                                    Silian_obj.remove(Silian_index)
                                else
                                    Silian_obj[Silian_index] = Silian_value
                            }
                            return Silian_oldValue
                        }
                        else -> throw NullPointerException()
                    }
                }
                else -> {
                    return when (Silian_obj) {
                        is JsonObject -> {
                            val Silian_key = Silian_path[0]
                            if (!Silian_obj.has(Silian_key)) throw NullPointerException()
                            writeByPathTyped(Silian_obj[Silian_key], Silian_path.apply { removeAt(0) }, Silian_value)
                        }
                        is JsonArray -> {
                            val Silian_index = Silian_path[0].toIntOrNull() ?: throw NullPointerException()
                            if (Silian_index !in Silian_obj.indices) throw IndexOutOfBoundsException()
                            writeByPathTyped(Silian_obj[Silian_index], Silian_path.apply { removeAt(0) }, Silian_value)
                        }
                        else -> throw NullPointerException()
                    }
                }
            }
        }
    }
}