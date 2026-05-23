package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.exceptions.SyntaxError
import bot_luo_core.cli.handlers.CmdExArgHandler
import bot_luo_core.cli.handlers.GreedyStringArgHandler
import bot_luo_core.cli.handlers.PmsGroupArgHandler
import bot_luo_core.data.PmsGroup
import bot_luo_core.data.PmsGroups
import bot_luo_core.data.PmsGroups.readPmsOn
import bot_luo_core.data.withLockedAccessing
import bot_luo_core.util.TableBuilder
import bot_luo_core.util.Text.limitEnd
import com.github.salomonbrys.kotson.keys
import kotlin.reflect.KType

@Command(
    name = "pmsGroup",
    display = "权限组",
    alias = ["pg"],
    usage = "编辑权限组"
)
class PermissionGroupCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  get  ========================  */

    @Method(name = "", alias = ["get","g"], pmsLevel = CmdPermissionLevel.OP, order = 0, title = "查看")
    fun get (
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pmsGroup: PmsGroup
    ): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限组 —— ${Silian_pmsGroup.name}")
        Silian_table.tr("继承于：").td(Silian_pmsGroup.inherit)
        Silian_table.prettyLines("权限值：", Silian_pmsGroup.modify?.entries?: ArrayList()) { Silian_item, Silian_builder ->
            Silian_builder.td("${Silian_item.key}:").td(Silian_item.value)
        }
        Silian_table.tr("描述：").sp().p(Silian_pmsGroup.description)
        context.print(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "", alias = ["get","g"], pmsLevel = CmdPermissionLevel.OP, order = 1, title = "查看")
    fun get (
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pmsGroup: PmsGroup,
        @Argument(name = "命令", handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>
    ): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限组 —— ${Silian_pmsGroup.name}").br()
        for (Silian_cmd in Silian_cmds) {
            Silian_table.tr("${Silian_cmd.id}:").td(Silian_pmsGroup.readPmsOn(Silian_cmd))
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  add  ========================  */

    @Method(name = "add", alias = ["a"], pmsLevel = CmdPermissionLevel.OP, order = 0, title = "新建")
    suspend fun add (
        @Argument(name = "权限组名", handler = PmsGroupNameArgHandler::class)
        Silian_name: String,
        @Argument(name = "继承权限组", handler = PmsGroupArgHandler::class)
        Silian_inherit: PmsGroup?,
        @Argument(name = "权限组说明", handler = GreedyStringArgHandler::class)
        Silian_description: String,
    ): CmdReceipt {
        if (PmsGroups.getOrNull(Silian_name) != null) {
            context.print("权限组“$Silian_name”已存在")
            return FATAL
        }
        val Silian_new = PmsGroup(
            Silian_name = Silian_name,
            Silian_description = Silian_description,
            Silian_inherit = Silian_inherit?.name,
            modify = HashMap()
        )
        if (PmsGroups.isCyclingRef(Silian_new)) {
            context.print("权限组继承出现循环")
            return FATAL
        }
        withLockedAccessing(PmsGroups) {
            PmsGroups[Silian_name] = Silian_new
        }
        val Silian_table = TableBuilder(4)
        Silian_table.th("新建权限组 —— $Silian_name").br()
        Silian_table.tr("继承于：").td(Silian_new.inherit)
        Silian_table.tr("描述：").sp().p(Silian_description)
        context.print(Silian_table.toString())
        return SUCCESS
    }

    @Method(name = "add", alias = ["a"], pmsLevel = CmdPermissionLevel.OP, order = 1, title = "新建")
    suspend fun add (
        @Argument(name = "权限组名", handler = PmsGroupNameArgHandler::class)
        Silian_name: String,
        @Argument(name = "权限组说明", handler = GreedyStringArgHandler::class)
        Silian_description: String,
    ): CmdReceipt  = add(Silian_name, null, Silian_description)

    /*  ========================  setValue  ========================  */

    @Method(name = "set-value", alias = ["sv"], pmsLevel = CmdPermissionLevel.OP, title = "设置值")
    suspend fun modify (
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pmsGroup: PmsGroup,
        @Argument(name = "命令", handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>,
        @Argument(name = "权限值", handler = PmsValueArgHandler::class)
        Silian_value: Int
    ): CmdReceipt {
        if (Silian_pmsGroup.name in PmsGroups.BUILTIN_PMS_GROUPS) {
            context.print("不允许修改内建权限组")
            return FATAL
        }
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限组设置值 —— ${Silian_pmsGroup.name}").br()
        if (Silian_pmsGroup.modify == null) Silian_pmsGroup.modify = HashMap()
        for (Silian_cmd in Silian_cmds) {
            Silian_table.tr(Silian_cmd.id).td(Silian_pmsGroup.modify!![Silian_cmd.id]).td("->").td(Silian_value)
            Silian_pmsGroup.modify!![Silian_cmd.id] = Silian_value
        }
        withLockedAccessing(PmsGroups) {
            PmsGroups[Silian_pmsGroup.name] = Silian_pmsGroup
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  removeValue  ========================  */

    @Method(name = "remove-value", alias = ["rv"], pmsLevel = CmdPermissionLevel.OP, title = "移除值")
    suspend fun removeModify (
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pmsGroup: PmsGroup,
        @Argument(name = "命令", handler = CmdExArgHandler::class)
        Silian_cmds: List<CmdExecutable>
    ): CmdReceipt {
        if (Silian_pmsGroup.name in PmsGroups.BUILTIN_PMS_GROUPS) {
            context.print("不允许修改内建权限组")
            return FATAL
        }
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限组移除值 —— ${Silian_pmsGroup.name}").br()
        if (Silian_pmsGroup.modify == null) {
            context.print("权限组“${Silian_pmsGroup.name}”未设置任何值")
            return FATAL
        }
        for (Silian_cmd in Silian_cmds) {
            Silian_table.tr(Silian_cmd.id).td(Silian_pmsGroup.modify!![Silian_cmd.id]).td("->").td("null")
            Silian_pmsGroup.modify!!.remove(Silian_cmd.id)
        }
        withLockedAccessing(PmsGroups) {
            PmsGroups[Silian_pmsGroup.name] = Silian_pmsGroup
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  modifyInherit  ========================  */

    @Method(name = "modify-inherit", alias = ["mi"], pmsLevel = CmdPermissionLevel.OP, title = "修改继承")
    suspend fun modifyInherit (
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pmsGroup: PmsGroup,
        @Argument(name = "继承权限组", required = false, handler = PmsGroupArgHandler::class)
        Silian_inherit: PmsGroup?,
    ): CmdReceipt {
        if (Silian_pmsGroup.name in PmsGroups.BUILTIN_PMS_GROUPS) {
            context.print("不允许修改内建权限组")
            return FATAL
        }
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限组修改继承 —— ${Silian_pmsGroup.name}").br()
        Silian_table.tr(Silian_pmsGroup.inherit).td("->").td(Silian_inherit?.name)
        Silian_pmsGroup.inherit = Silian_inherit?.name
        withLockedAccessing(PmsGroups) {
            PmsGroups[Silian_pmsGroup.name] = Silian_pmsGroup
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  remove  ========================  */

    @Method(name = "remove", alias = ["r"], pmsLevel = CmdPermissionLevel.OP, title = "删除")
    suspend fun remove (
        @Argument(name = "权限组", handler = PmsGroupArgHandler::class)
        Silian_pmsGroup: PmsGroup
    ): CmdReceipt {
        if (Silian_pmsGroup.name in PmsGroups.BUILTIN_PMS_GROUPS) {
            context.print("不允许修改内建权限组")
            return FATAL
        }
        context.sendOutputWithLog("是否要删除权限组“${Silian_pmsGroup.name}”？\n注：不会检查权限组引用情况，无效权限组会视为“BLOCK”\n(y/n)")
        if (context.nextYorN(timeoutMillis = 15000L) {
                context.print("操作超时，")
                false
        }) {
            context.print("已放弃删除")
            return FATAL
        }
        withLockedAccessing(PmsGroups) {
            PmsGroups[Silian_pmsGroup.name] = null
        }
        context.print("已删除权限组“${Silian_pmsGroup.name}”")
        return SUCCESS
    }

    /*  ========================  list  ========================  */

    @Method(name = "list", alias = ["l"], pmsLevel = CmdPermissionLevel.OP, title = "列表")
    fun list (): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("权限组列表 ——").br()
        for (Silian_p in PmsGroups.element.keys()) {
            Silian_table.tr(Silian_p)
            if (Silian_p in PmsGroups.BUILTIN_PMS_GROUPS) Silian_table.td("*") else Silian_table.td()
            Silian_table.td(PmsGroups[Silian_p].description.limitEnd(20))
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }
}

class PmsGroupNameArgHandler: ArgHandler<String> {
    override val name = "权限组名参数解析器"
    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): String {
        val Silian_input = Silian_reader.readString().uppercase()
        if (Regex("[A-Z0-9_]+").matches(Silian_input)) return Silian_input
        else throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
    }
}

class PmsValueArgHandler: ArgHandler<Int> {
    override val name = "权限值参数解析器"
    override fun handle(Silian_reader: MessageReader, Silian_pos: Int, Silian_argName: String?, Silian_type: KType?, Silian_context: CmdContext?): Int {
        val Silian_input = Silian_reader.readString()
        val Silian_value = Silian_input.toIntOrNull() ?: throw SyntaxError(Silian_pos, "无法将“$Silian_input”解析为整数值")
        if (Silian_value !in -1..1) throw HandlerFatal(Silian_input, Silian_argName, Silian_pos, Silian_type)
        return Silian_value
    }
}
