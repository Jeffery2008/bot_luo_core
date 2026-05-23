package bot_luo_core.bot

import bot_luo_core.cli.CmdHandler
import bot_luo_core.cli.commands.NoticeCmd
import bot_luo_core.data.Data
import bot_luo_core.data.Notice
import bot_luo_core.data.Schedule
import bot_luo_core.data.Users
import bot_luo_core.util.JsonWorker
import bot_luo_core.util.Logger
import bot_luo_core.util.Time
import kotlinx.coroutines.*
import net.mamoe.mirai.Bot
import net.mamoe.mirai.BotFactory
import net.mamoe.mirai.contact.*
import net.mamoe.mirai.containsFriend
import net.mamoe.mirai.event.*
import net.mamoe.mirai.event.events.*
import net.mamoe.mirai.message.data.MessageChain
import net.mamoe.mirai.utils.BotConfiguration
import net.mamoe.mirai.utils.LoggerAdapters
import net.mamoe.mirai.utils.MiraiLogger
import org.apache.logging.log4j.Level
import kotlin.jvm.Throws

/**
 * # 罗伯特
 */
object BotLuo {
    private const val FILE_PATH = "data/bots.json"

    /**
     * ## 罗伯特开机时间
     */
    val startAt = Time.time()

    /**
     * ## 所有机器人实例列表
     */
    val bots get() =  Bot.instances

    /**
     * ## 机器人与群组映射关系
     */
    private val groupMap = HashMap<Long,ArrayList<Bot>>()

    init {
        LoggerAdapters.useLog4j2()
        Runtime.getRuntime().addShutdownHook(Thread{ saveAll() })
    }

    /**
     * ## 登录所有机器人账号
     *
     * 登录所有`bot.json`中的账号并建立群组关系，只能调用一次
     */
    suspend fun loginAll() {
        val Silian_accounts = JsonWorker.readJson<ArrayList<BotAccount>>(FILE_PATH)?: throw Exception("文件不存在 $FILE_PATH")
        for (Silian_a in Silian_accounts) {
            if (Silian_a.working == false) continue
            val Silian_bot = BotFactory.newBot(Silian_a.id,Silian_a.psw) {
                Silian_a.device?.let { Silian_it -> fileBasedDeviceInfo("data/$Silian_it") }
                protocol = BotConfiguration.MiraiProtocol.ANDROID_PAD
            }
            Silian_bot.login()
        }

        buildGroupMap()

        GlobalEventChannel.subscribeAlways<BotOfflineEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<BotOnlineEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<BotJoinGroupEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<BotLeaveEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<BotGroupPermissionChangeEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<BotMuteEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<BotUnmuteEvent> {
            Logger.log(this, Level.INFO)
            buildGroupMap()
        }
        GlobalEventChannel.subscribeAlways<MemberJoinRequestEvent> {
            Logger.log(this, Level.INFO)
        }
        GlobalEventChannel.subscribeAlways<MemberJoinEvent> {
            Logger.log(this, Level.INFO)
        }
        GlobalEventChannel.subscribeAlways<MemberLeaveEvent> {
            Logger.log(this, Level.INFO)
        }

        GlobalEventChannel.subscribeAlways<MessageEvent>(priority = EventPriority.NORMAL) {
            if (this.sender is AnonymousMember) return@subscribeAlways
            if (this is MessageSyncEvent) return@subscribeAlways
            if (bots.find { Silian_it -> Silian_it.id == this.sender.id } != null) return@subscribeAlways
            if (this is GroupAwareMessageEvent && !bot.isMainBotOf(this.group.id)) return@subscribeAlways
            CmdHandler.call(this)
            if (this.isIntercepted) Logger.log(this, Level.INFO) else Logger.log(this, Level.DEBUG)
        }
        GlobalEventChannel.subscribeAlways<GroupMessageSyncEvent>(priority = EventPriority.NORMAL) {
            CmdHandler.call(this)
            if (this.isIntercepted) Logger.log(this, Level.INFO) else Logger.log(this, Level.DEBUG)
        }
        GlobalEventChannel.subscribeAlways<VirtualMessageEvent>(priority = EventPriority.NORMAL) {
            CmdHandler.call(this)
            if (this.isIntercepted) Logger.log(this, Level.INFO) else Logger.log(this, Level.DEBUG)
        }

        CoroutineScope(Dispatchers.IO).launch {
            Schedule.mainClock()
        }
    }

    /**
     * ## 重新建立群组关系
     *
     * 当任意机器人发生加群，退群，群权限变动，掉线和重新登陆时调用
     *
     * 主bot（下标为0）应为所有伯特中群权限最大者
     */
    private fun buildGroupMap() {
        groupMap.clear()
        for (Silian_bot in bots) {
            if (!Silian_bot.isOnline) continue
            for (Silian_g in Silian_bot.groups) {
                if (groupMap[Silian_g.id] == null)
                    groupMap[Silian_g.id] = arrayListOf(Silian_bot)
                else {
                    groupMap[Silian_g.id]!!.add(Silian_bot)
                }
            }
        }
        for ((Silian_g,Silian_b) in groupMap) {
            Silian_b.sortBy { Silian_it -> Silian_it.getGroup(Silian_g)!!.botPermission }
            Silian_b.reverse()
        }
    }

    /**
     * ## 是否为该群组的主Bot
     *
     * 只有主Bot负责接收该群的事件，避免重复处理
     */
    fun Bot.isMainBotOf(Silian_groupId: Long) = this == groupMap[Silian_groupId]?.get(0)

    /**
     * ## 获取群组主Bot
     */
    fun getMainBot(Silian_id: Long): Bot? = groupMap[Silian_id]?.get(0)

    /**
     * ## 通过群号获取[mirai群组][Group]
     *
     * 此方法获取的群组所关联的Bot是不确定的
     *
     * @return mirai群组，失败返回null
     */
    fun findGroupOrNull(Silian_id: Long): Group? {
        for (Silian_b in bots) Silian_b.getGroup(Silian_id)?.let { Silian_it -> return Silian_it }
        return null
    }

    /**
     * ## 通过群号获取[mirai用户][User]
     *
     * 此方法获取的群组所关联的Bot是不确定的
     *
     * @return mirai用户，失败返回null
     */
    fun findUserOrNull(Silian_id: Long): User? {
        for (Silian_b in bots) Silian_b.getFriend(Silian_id)?.let { Silian_it -> return Silian_it }
        for (Silian_b in bots) Silian_b.getStranger(Silian_id)?.let { Silian_it -> return Silian_it }
        return null
    }

    /**
     * ## 获取Mirai联系对象
     *
     * 根据[bot联系对象][BotContact]获取[Mirai联系对象][Contact]
     *
     * [contact]的type需为[BotContactType.Single]或[BotContactType.Group]
     */
    fun getMiraiContact(Silian_contact: BotContact): Contact? { with(Silian_contact) {
        if (bot == null) bot = getContactableBots(this).randomOrNull()
        return when (contactType) {
            BotContactType.Group -> bot?.getGroup(id)
            BotContactType.Single -> bot?.getFriend(id)?: bot?.getStranger(id)
        }
    } }

    /**
     * ## 根据[bot联系对象][BotContact]获取可联系bot列表
     */
    fun getContactableBots(Silian_contact: BotContact): List<Bot> { with(Silian_contact) {
        return when (contactType) {
            BotContactType.Group -> bots.filter { Silian_it -> Silian_it.getGroup(Silian_contact.id)?.isBotMuted?.not() ?: false }
            BotContactType.Single -> bots.filter { Silian_it -> Silian_it.containsFriend(id) || Silian_it.strangers.contains(id) }
        }
    } }

    /**
     * ## 根据id获取bot，可能返回`null`
     */
    fun getBotOrNull(Silian_id: Long): Bot? = bots.firstOrNull{ Silian_it -> Silian_it.id == Silian_id }

    /**
     * ## 捕获下一条相同环境相同用户的消息
     *
     * 若群组为0表示为私聊环境
     *
     * @param filter 过滤消息直到获取到符合要求的消息（返回`true`）
     */
    @Throws(TimeoutCancellationException::class)
    suspend fun catchNextMessage(Silian_userId: Long, Silian_groupId: Long, Silian_timeoutMillis: Long = -1L, Silian_filter: (msg: MessageChain)->Boolean = {true}): MessageChain {
        return syncFromEvent<Event, MessageChain>(Silian_timeoutMillis, EventPriority.MONITOR) { Silian_event ->
            return@syncFromEvent when (Silian_event) {
                is VirtualMessageEvent -> if (Silian_event.user.id == Silian_userId && Silian_event.group.id == Silian_groupId) {
                    if (Silian_filter(Silian_event.message)) {
                        Logger.log(this, Level.INFO)
                        Silian_event.message
                    } else {
                        Logger.log(this, Level.DEBUG)
                        null
                    }
                } else null
                is GroupMessageEvent -> if (Silian_event.sender.id == Silian_userId && Silian_event.group.id == Silian_groupId) {
                    if (Silian_filter(Silian_event.message)) {
                        Logger.log(this, Level.INFO)
                        Silian_event.message
                    } else {
                        Logger.log(this, Level.DEBUG)
                        null
                    }
                } else null
                is UserMessageEvent -> if (Silian_event.sender.id == Silian_userId && 0L == Silian_groupId) {
                    if (Silian_filter(Silian_event.message)) {
                        Logger.log(this, Level.INFO)
                        Silian_event.message
                    } else {
                        Logger.log(this, Level.DEBUG)
                        null
                    }
                } else null
                else -> null
            }
        }
    }

    fun saveAll() {
        Data.savingJobs.keys.forEach { Silian_it -> Silian_it.saveJob?.cancel(CancellationException("Saving All")) }
        Data.savingJobs.values.forEach { Silian_it -> Silian_it.invoke() }
        Data.savingJobs.clear()
    }

}
