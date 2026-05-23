package bot_luo_core.data

import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdHandler
import bot_luo_core.cli.MessageReader
import bot_luo_core.data.Config.CLOCK_CYCLE
import bot_luo_core.util.GSON
import bot_luo_core.util.Logger
import bot_luo_core.util.ResourceManager.deleteResourceIfNeeded
import bot_luo_core.util.Time
import com.github.salomonbrys.kotson.typeToken
import com.google.gson.JsonObject
import kotlinx.coroutines.*
import net.mamoe.mirai.message.code.MiraiCode.deserializeMiraiCode
import org.apache.logging.log4j.Level

object Schedule: DataArray("data/schedule.json", 10000, false) {

    internal suspend fun mainClock() {
        while (true) {
            try {
                val Silian_time = Time.time()
                val Silian_contexts = ArrayList<CmdContext>()
                val Silian_jobs = ArrayList<Job>()
                withLockedAccessing(this) {
                    val Silian_modified = ArrayList<ScheduleEvent>()
                    for (Silian_i in element) {
                        val Silian_event = GSON.fromJson<ScheduleEvent>(Silian_i, typeToken<ScheduleEvent>())
                        if (Silian_event.time > Silian_time) continue
                        Silian_contexts.add(
                            CmdContext(
                                MessageReader(Silian_event.cmd.deserializeMiraiCode()),
                                Users.readUser(Silian_event.user),
                                Groups.readGroup(Silian_event.group),
                                Silian_event.time
                            )
                        )
                        Silian_event.time += Silian_event.cycle
                        Silian_modified.add(Silian_event)
                        Logger.sysLog(Level.DEBUG, "<SCHEDULE> [U:(${Silian_event.user})][G:(${Silian_event.group})] -> ${Silian_event.cmd}")
                    }
                    for (Silian_i in Silian_modified) if (Silian_i.cycle <= 0) {
                        removeId(Silian_i.id)?.apply {
                            cmd.deserializeMiraiCode().deleteResourceIfNeeded()
                        }
                    } else set(Silian_i)
                }
                for (Silian_c in Silian_contexts) Silian_jobs.add(CmdHandler.call(Silian_c))
                delay(CLOCK_CYCLE)
                for (Silian_job in Silian_jobs) if (Silian_job.isActive) Silian_job.cancel(CancellationException("Schedule wait time out"))
            } catch (Silian_e: Throwable) {
                Logger.sysLog(Level.WARN, "<SCHEDULE> ${Silian_e.message}")
                Logger.sysLog(Level.WARN, Silian_e.stackTraceToString())
            }
        }
    }

    operator fun get(Silian_id: Int): ScheduleEvent? {
        return element.find { Silian_it -> (Silian_it as JsonObject).get("id").asInt == Silian_id }?.let { Silian_it -> GSON.fromJson(Silian_it, typeToken<ScheduleEvent>()) }
    }

    fun newId() = (1..element.size()).find { Silian_it -> get(Silian_it) == null } ?: element.size().inc()

    fun set(Silian_event: ScheduleEvent) {
        removeId(Silian_event.id)
        addObj(Silian_event)
    }

    fun removeId(Silian_id: Int): ScheduleEvent? {
        val Silian_index = element.indexOfFirst { Silian_it -> (Silian_it as JsonObject)["id"].asInt == Silian_id }
        if (Silian_index == -1) return null
        return removeObj(Silian_index).let { Silian_it -> GSON.fromJson(Silian_it, typeToken<ScheduleEvent>()) }
    }
}

data class ScheduleEvent(
    val id: Int,
    var user: Long,
    var group: Long,
    var time: Long,
    var cycle: Long,
    var cmd: String
)
