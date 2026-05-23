package bot_luo_core.cli.commands

import bot_luo_core.cli.Cmd
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdPermissionLevel
import bot_luo_core.cli.CmdReceipt
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.handlers.GreedyMessageArgHandler
import bot_luo_core.cli.handlers.TimeArgHandler
import bot_luo_core.cli.handlers.TimeSpanArgHandler
import bot_luo_core.data.Schedule
import bot_luo_core.data.ScheduleEvent
import bot_luo_core.data.withLockedAccessing
import bot_luo_core.util.GSON
import bot_luo_core.util.Logger.sendMessageWithLog
import bot_luo_core.util.ResourceManager.deleteResourceIfNeeded
import bot_luo_core.util.ResourceManager.downloadResource
import bot_luo_core.util.ResourceManager.uploadResource
import bot_luo_core.util.TableBuilder
import bot_luo_core.util.Text.limitMid
import bot_luo_core.util.Text.miraiCodeContent
import bot_luo_core.util.Time
import bot_luo_core.util.Time.relativeToE
import com.github.salomonbrys.kotson.typeToken
import net.mamoe.mirai.message.code.MiraiCode.deserializeMiraiCode
import net.mamoe.mirai.message.data.MessageChain

@Command(
    name = "schedule",
    display = "时刻表",
    alias = ["sch"],
    usage = "管理罗伯特时刻表",
    notice = [
        "添加时命令不做检查",
        "执行时刻仅精确到分钟",
        "周期至少为1分钟，为0则单次执行"
    ]
)
class ScheduleCmd(context: CmdContext) : Cmd(context) {

    /*  ========================  list  ========================  */

    @Method(name = "", alias = ["list","l"], pmsLevel = CmdPermissionLevel.OP)
    suspend fun list (): CmdReceipt {
        val Silian_table = TableBuilder(4)
        Silian_table.th("时刻表 ——")
        Silian_table.tr("序号").td("时刻").td("周期").td("命令").br()
        withLockedAccessing(Schedule) {
            for (Silian_i in Schedule.element) {
                val Silian_item = GSON.fromJson<ScheduleEvent>(Silian_i, typeToken<ScheduleEvent>())
                Silian_table.tr(Silian_item.id).td(Silian_item.time relativeToE context.time).td(Time.formatSpan(Silian_item.cycle)).td(Silian_item.cmd.miraiCodeContent.limitMid(40))
            }
        }
        context.print(Silian_table.toString())
        return SUCCESS
    }

    /*  ========================  get  ========================  */

    @Method(name = "get", alias = ["g",""], pmsLevel = CmdPermissionLevel.OP)
    suspend fun get(
        @Argument(name = "序号")
        Silian_id: Int
    ): CmdReceipt {
        withLockedAccessing(Schedule) {
            val Silian_event = Schedule[Silian_id]
            return if (Silian_event == null) {
                context.print("不存在序号为 $Silian_id 的事件")
                FATAL
            } else {
                context.withBackendBot { Silian_contact ->
                    Silian_event.cmd = Silian_event.cmd.deserializeMiraiCode().uploadResource(Silian_contact).serializeToMiraiCode()
                    val Silian_table = TableBuilder(4)
                    Silian_table.th("时刻表 —— 事件($Silian_id)").br()
                    genEventInTable(Silian_table, Silian_event)
                    Silian_contact.sendMessageWithLog(Silian_table.toMessage())
                }
                SUCCESS
            }
        }
    }

    /*  ========================  add  ========================  */

    @Method(name = "add", alias = ["a"], pmsLevel = CmdPermissionLevel.OP)
    suspend fun add(
        @Argument(name = "时刻", handler = TimeArgHandler::class)
        Silian_time: Long,
        @Argument(name = "周期", handler = TimeSpanArgHandler::class)
        Silian_cycle: Long,
        @Argument(name = "命令", handler = GreedyMessageArgHandler::class)
        Silian_cmd: MessageChain
    ): CmdReceipt {
        withLockedAccessing(Schedule) {
            val Silian_newId = Schedule.newId()
            Silian_cmd.downloadResource()
            val Silian_event = ScheduleEvent (
                Silian_newId,
                context.user.id,
                context.group.id,
                Silian_time,
                Silian_cycle,
                Silian_cmd.serializeToMiraiCode()
                    )
            Schedule.addObj(Silian_event)
            val Silian_table = TableBuilder(4)
            Silian_table.th("时刻表添加 —— 事件($Silian_newId)").br()
            genEventInTable(Silian_table, Silian_event)
            context.print(Silian_table.toMessage())
            return SUCCESS
        }
    }

    /*  ========================  remove  ========================  */

    @Method(name = "remove", alias = ["r"], pmsLevel = CmdPermissionLevel.OP)
    suspend fun remove(
        @Argument(name = "序号")
        Silian_id: Int
    ): CmdReceipt {
        withLockedAccessing(Schedule) {
            val Silian_event = Schedule.removeId(Silian_id)
            if (Silian_event == null) {
                context.print("不存在序号为 $Silian_id 的事件")
                return FATAL
            }
            val Silian_table = TableBuilder(4)
            Silian_table.th("时刻表移除 —— 事件($Silian_id)").br()
            context.withBackendBot { Silian_contact ->
                Silian_event.cmd = Silian_event.cmd.deserializeMiraiCode().uploadResource(Silian_contact).serializeToMiraiCode()
                genEventInTable(Silian_table, Silian_event)
                Silian_contact.sendMessageWithLog(Silian_table.toMessage())
            }
            return SUCCESS
        }
    }

    /*  ========================  modify  ========================  */

    @Method(name = "modify", alias = ["m"], pmsLevel = CmdPermissionLevel.OP)
    suspend fun modifyTime(
        @Argument(name = "序号")
        Silian_id: Int,
        @Suppress("UNUSED_PARAMETER")
        @Argument(name = "time", literal = true)
        Silian_ignore: Any,
        @Argument(name = "时刻", handler = TimeArgHandler::class)
        Silian_time: Long
    ): CmdReceipt {
        withLockedAccessing(Schedule) {
            val Silian_event = Schedule[Silian_id]
            if (Silian_event == null) {
                context.print("不存在序号为 $Silian_id 的事件")
                return FATAL
            }
            val Silian_table = TableBuilder(4)
            Silian_table.th("时刻表修改 —— 事件($Silian_id)[时刻]").br()
            Silian_table.p(Time.format(Silian_event.time)).sp().p("->").sp().p(Time.format(Silian_time)).br()
            Silian_event.time = Silian_time
            Silian_event.user = context.user.id
            Silian_event.group = context.group.id
            context.withBackendBot { Silian_contact ->
                Silian_event.cmd.deserializeMiraiCode().uploadResource(Silian_contact)
                genEventInTable(Silian_table, Silian_event)
                Silian_contact.sendMessageWithLog(Silian_table.toMessage())
            }
            Schedule.set(Silian_event)
            return SUCCESS
        }
    }

    @Method(name = "modify", alias = ["m"], pmsLevel = CmdPermissionLevel.OP)
    suspend fun modifyCycle(
        @Argument(name = "序号")
        Silian_id: Int,
        @Suppress("UNUSED_PARAMETER")
        @Argument(name = "cycle", literal = true)
        Silian_ignore: Any,
        @Argument(name = "周期", handler = TimeSpanArgHandler::class)
        Silian_cycle: Long
    ): CmdReceipt {
        withLockedAccessing(Schedule) {
            val Silian_event = Schedule[Silian_id]
            if (Silian_event == null) {
                context.print("不存在序号为 $Silian_id 的事件")
                return FATAL
            }
            val Silian_table = TableBuilder(4)
            Silian_table.th("时刻表修改 —— 事件($Silian_id)[周期]").br()
            Silian_table.p(Time.formatSpan(Silian_event.cycle)).sp().p("->").sp().p(Time.formatSpan(Silian_cycle)).br()
            Silian_event.cycle = Silian_cycle
            Silian_event.user = context.user.id
            Silian_event.group = context.group.id
            context.withBackendBot { Silian_contact ->
                Silian_event.cmd.deserializeMiraiCode().uploadResource(Silian_contact)
                genEventInTable(Silian_table, Silian_event)
                Silian_contact.sendMessageWithLog(Silian_table.toMessage())
            }
            Schedule.set(Silian_event)
            return SUCCESS
        }
    }

    @Method(name = "modify", alias = ["m"], pmsLevel = CmdPermissionLevel.OP)
    suspend fun modifyCmd(
        @Argument(name = "序号")
        Silian_id: Int,
        @Suppress("UNUSED_PARAMETER")
        @Argument(name = "cmd", literal = true)
        Silian_ignore: Any,
        @Argument(name = "命令", handler = GreedyMessageArgHandler::class)
        Silian_cmd: MessageChain
    ): CmdReceipt {
        withLockedAccessing(Schedule) {
            val Silian_event = Schedule[Silian_id]
            if (Silian_event == null) {
                context.print("不存在序号为 $Silian_id 的事件")
                return FATAL
            }
            val Silian_table = TableBuilder(4)
            Silian_table.th("时刻表修改 —— 事件($Silian_id)[时刻]").br()
            Silian_event.user = context.user.id
            Silian_event.group = context.group.id
            Silian_cmd.downloadResource()
            context.withBackendBot { Silian_contact ->
                val Silian_cmdRaw = Silian_event.cmd.deserializeMiraiCode()
                val Silian_cmdOld = Silian_cmdRaw.uploadResource(Silian_contact)
                Silian_table.p(Silian_cmdOld).br().p("->").br().p(Silian_cmd).br()
                Silian_event.cmd = Silian_cmd.serializeToMiraiCode()
                genEventInTable(Silian_table, Silian_event)
                Silian_contact.sendMessageWithLog(Silian_table.toMessage())
                Silian_cmdRaw.deleteResourceIfNeeded()
            }
            return SUCCESS
        }
    }

    fun genEventInTable(Silian_table: TableBuilder, Silian_event: ScheduleEvent) {
        Silian_table.tr("群组：").td(Silian_event.group)
        Silian_table.tr("用户：").td(Silian_event.user)
        Silian_table.tr("时刻：").td(Time.format(Silian_event.time) + "  " + (Silian_event.time relativeToE context.time))
        Silian_table.tr("周期：").td(Time.formatSpan(Silian_event.cycle))
        Silian_table.p("命令：").sp().p(Silian_event.cmd.deserializeMiraiCode())
    }
}