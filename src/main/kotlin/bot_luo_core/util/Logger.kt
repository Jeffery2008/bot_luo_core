package bot_luo_core.util

import bot_luo_core.bot.VirtualMessageEvent
import bot_luo_core.cli.CmdContext
import bot_luo_core.cli.CmdExecutable
import bot_luo_core.data.Group
import bot_luo_core.data.User
import bot_luo_core.util.Text.escapeJson
import net.mamoe.mirai.contact.Contact
import net.mamoe.mirai.contact.nameCardOrNick
import net.mamoe.mirai.event.Event
import net.mamoe.mirai.event.events.*
import net.mamoe.mirai.message.MessageReceipt
import net.mamoe.mirai.message.data.Message
import net.mamoe.mirai.message.data.MessageChain
import net.mamoe.mirai.message.data.toMessageChain
import net.mamoe.mirai.message.data.toPlainText
import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager

object Logger {

    private val sysLogger = LogManager.getLogger("Sys")
    private val msgLogger = LogManager.getLogger("Msg")
    private val eventLogger = LogManager.getLogger("Event")
    private val cliLogger = LogManager.getLogger("Cli")

    /*  ========================  SYS  ========================  */

    fun sysLog(Silian_level: Level, Silian_msg: String) = sysLogger.log(Silian_level, Silian_msg)

    /*  ========================  MSG  ========================  */

    fun msgLog(Silian_level: Level, Silian_msg: String) = msgLogger.log(Silian_level, Silian_msg)

    fun log(Silian_e: MessageEvent, Silian_level: Level = Level.INFO) = when(Silian_e) {
        is GroupMessageEvent -> log(Silian_e, Silian_level)
        is GroupTempMessageEvent -> log(Silian_e, Silian_level)
        is UserMessageEvent -> log(Silian_e, Silian_level)
        else -> msgLog(Silian_level, "[U:${Silian_e.sender.nameCardOrNick}(${Silian_e.sender.id})] -> ${Silian_e.message.serializeToMiraiCode()}")
    }

    fun log(Silian_e: GroupMessageEvent, Silian_level: Level = Level.INFO) =
        msgLog(Silian_level, "[U:${Silian_e.sender.nameCardOrNick}(${Silian_e.sender.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> ${Silian_e.message.serializeToMiraiCode()}")

    fun log(Silian_e: GroupTempMessageEvent, Silian_level: Level = Level.INFO) =
        msgLog(Silian_level, "[U:${Silian_e.sender.nameCardOrNick}(${Silian_e.sender.id})][B:${Silian_e.bot.nick}(${Silian_e.bot.id})] -> ${Silian_e.message.serializeToMiraiCode()}")

    fun log(Silian_e: UserMessageEvent, Silian_level: Level = Level.INFO) =
        msgLog(Silian_level, "[U:${Silian_e.sender.nameCardOrNick}(${Silian_e.sender.id})][B:${Silian_e.bot.nick}(${Silian_e.bot.id})] -> ${Silian_e.message.serializeToMiraiCode()}")

    fun log(Silian_e: VirtualMessageEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "-> <VMSG> [U:${Silian_e.user.name}(${Silian_e.user.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> ${Silian_e.message.serializeToMiraiCode()}")

    fun msgLog(Silian_m: MessageChain, Silian_u: User?, Silian_g:Group?, Silian_level: Level = Level.INFO) = when {
        Silian_g == null && Silian_u != null -> msgLog(Silian_level, "[U:${Silian_u.name}(${Silian_u.id})] <- ${Silian_m.serializeToMiraiCode()}")
        Silian_u == null && Silian_g != null -> msgLog(Silian_level, "[G:${Silian_g.name}(${Silian_g.id})] <- ${Silian_m.serializeToMiraiCode()}")
        Silian_g == null || Silian_u == null -> {}
        !Silian_g.virtual -> msgLog(Silian_level, "[U:${Silian_u.name}(${Silian_u.id})][G:${Silian_g.name}(${Silian_g.id})] <- ${Silian_m.serializeToMiraiCode()}")
        !Silian_u.virtual -> msgLog(Silian_level, "[U:${Silian_u.name}(${Silian_u.id})] <- ${Silian_m.serializeToMiraiCode()}")
        else -> msgLog(Silian_level, "|<- ${Silian_m.serializeToMiraiCode()}")
    }

    suspend inline fun Contact.sendMessageWithLog(Silian_str: String, Silian_level: Level = Level.INFO): MessageReceipt<Contact>? = sendMessageWithLog(Silian_str.toPlainText(), Silian_level)
    suspend inline fun Contact.sendMessageWithLog(Silian_msg: Message, Silian_level: Level = Level.INFO): MessageReceipt<Contact>? = sendMessageWithLog(Silian_msg.toMessageChain(), Silian_level)
    suspend inline fun Contact.sendMessageWithLog(Silian_msg: MessageChain, Silian_level: Level = Level.INFO): MessageReceipt<Contact>? {
        when (this) {
            is net.mamoe.mirai.contact.Group -> msgLog(Silian_level, "[G:${this.name}(${this.id})] <- ${Silian_msg.serializeToMiraiCode()}")
            is net.mamoe.mirai.contact.User -> msgLog(Silian_level, "[U:${this.nameCardOrNick}(${this.id})] <- ${Silian_msg.serializeToMiraiCode()}")
            else -> msgLog(Level.WARN, "[UNK] <- ${Silian_msg.serializeToMiraiCode()}")
        }
        return try {
            this.sendMessage(Silian_msg)
        } catch (Silian_e: EventCancelledException) {
            null
        }
    }

    /*  ========================  EVENT  ========================  */

    fun eventLog(Silian_level: Level, Silian_msg: String) = eventLogger.log(Silian_level, Silian_msg)

    fun log(Silian_e: Event, Silian_level: Level = Level.INFO) =
        eventLog(Level.WARN, "-> <UNK> ${Silian_e::class.simpleName}")

    fun log(Silian_e: BotJoinGroupEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <BOT JOIN>")

    fun log(Silian_e: BotLeaveEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <BOT LEAVE>")

    fun log(Silian_e: BotGroupPermissionChangeEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <BOT PMS> from ${Silian_e.origin} to ${Silian_e.new}")

    fun log(Silian_e: BotOnlineEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})] -> <BOT ONLINE>")

    fun log(Silian_e: BotOfflineEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})] -> <BOT OFFLINE>")

    fun log(Silian_e: BotMuteEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <BOT MUTE> ${Silian_e.durationSeconds}s, by ${Silian_e.operator.nick}(${Silian_e.operator.id})")

    fun log(Silian_e: BotUnmuteEvent, Silian_level: Level = Level.INFO) =
        eventLog(Silian_level, "[B:${Silian_e.bot.nick}(${Silian_e.bot.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <BOT UNMUTE> by ${Silian_e.operator.nick}(${Silian_e.operator.id})")

    fun log(Silian_e: MemberJoinRequestEvent, Silian_level: Level = Level.INFO) = if(Silian_e.invitor == null) {
        eventLog(Silian_level, "[U:${Silian_e.fromNick}(${Silian_e.fromId})][G:${Silian_e.group?.name}(${Silian_e.group?.id})] -> <JOIN REQ> ${Silian_e.message.escapeJson()}")
    } else {
        eventLog(Silian_level, "[U:${Silian_e.fromNick}(${Silian_e.fromId})][G:${Silian_e.group?.name}(${Silian_e.group?.id})] -> <JOIN REQ> invite by ${Silian_e.invitor?.nick}(${Silian_e.invitor?.id})")
    }

    fun log(Silian_e: MemberJoinEvent, Silian_level: Level = Level.INFO) = when(Silian_e) {
        is MemberJoinEvent.Invite -> eventLog(Silian_level, "[U:${Silian_e.member.nameCardOrNick}(${Silian_e.member.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <JOIN> invite by ${Silian_e.invitor.nick}(${Silian_e.invitor.id})")
        is MemberJoinEvent.Active -> eventLog(Silian_level, "[U:${Silian_e.member.nameCardOrNick}(${Silian_e.member.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <JOIN> active")
        else -> eventLog(Silian_level, "[U:${Silian_e.member.nameCardOrNick}(${Silian_e.member.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <JOIN> ${Silian_e::class.simpleName}")
    }

    fun log(Silian_e: MemberLeaveEvent, Silian_level: Level = Level.INFO) = when(Silian_e) {
        is MemberLeaveEvent.Kick -> eventLog(Silian_level, "[U:${Silian_e.member.nameCardOrNick}(${Silian_e.member.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <LEAVE> kick by ${Silian_e.operatorOrBot.nick}(${Silian_e.operatorOrBot.id})")
        is MemberLeaveEvent.Quit -> eventLog(Silian_level, "[U:${Silian_e.member.nameCardOrNick}(${Silian_e.member.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <LEAVE> quit")
        else -> eventLog(Silian_level, "[U:${Silian_e.member.nameCardOrNick}(${Silian_e.member.id})][G:${Silian_e.group.name}(${Silian_e.group.id})] -> <LEAVE> ${Silian_e::class.simpleName}")
    }

    /*  ========================  CLI  ========================  */

    fun cliLog(Silian_level: Level, Silian_msg: String) = cliLogger.log(Silian_level, Silian_msg)

    fun log(Silian_cmd: CmdExecutable, Silian_c: CmdContext, Silian_info: String, Silian_level: Level = Level.INFO) =
        cliLog(Silian_level, "[U:${Silian_c.user.name}(${Silian_c.user.id})][G:${Silian_c.group.name}(${Silian_c.group.id})] <${Silian_cmd.id}> $Silian_info")

    fun log(Silian_cmd: CmdExecutable, Silian_info: String, Silian_level: Level = Level.INFO) =
        cliLog(Silian_level, "<${Silian_cmd.id}> $Silian_info")

    fun cliError(Silian_e: Throwable, Silian_level: Level) =
        cliLog(Silian_level, Silian_e::class.simpleName + ": " + Silian_e.message + "\n" + Silian_e.stackTraceToString())
}