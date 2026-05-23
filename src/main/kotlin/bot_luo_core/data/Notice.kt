package bot_luo_core.data

import bot_luo_core.bot.BotLuo
import bot_luo_core.bot.BotLuo.isMainBotOf
import bot_luo_core.bot.VirtualMessageEvent
import bot_luo_core.util.Logger.sendMessageWithLog
import bot_luo_core.util.ResourceManager.deleteResourceIfNeeded
import bot_luo_core.util.ResourceManager.uploadResource
import bot_luo_core.util.Text.limitMid
import bot_luo_core.util.Time
import bot_luo_core.util.Time.relativeToE
import net.mamoe.mirai.Bot
import net.mamoe.mirai.contact.AnonymousMember
import net.mamoe.mirai.contact.Contact
import net.mamoe.mirai.event.EventPriority
import net.mamoe.mirai.event.GlobalEventChannel
import net.mamoe.mirai.event.events.GroupAwareMessageEvent
import net.mamoe.mirai.event.events.GroupMessageEvent
import net.mamoe.mirai.event.events.MessageEvent
import net.mamoe.mirai.event.events.MessageSyncEvent
import net.mamoe.mirai.message.code.MiraiCode.deserializeMiraiCode
import net.mamoe.mirai.message.data.At
import net.mamoe.mirai.message.data.MessageChainBuilder

object Notice: DataObject("data/notice.json", 10000, false)
{
    init {
        GlobalEventChannel.subscribeAlways<MessageEvent>(priority = EventPriority.HIGH) {
            if (this.sender is AnonymousMember) return@subscribeAlways
            if (this is MessageSyncEvent) return@subscribeAlways
            if (this is GroupMessageEvent && !bot.isMainBotOf(this.group.id)) return@subscribeAlways
            if (BotLuo.bots.find { Silian_it -> Silian_it.id == this.sender.id } != null) return@subscribeAlways
            check(
                Users.readUser(this.sender.id),
                if (this is GroupAwareMessageEvent) Groups.readGroup(this.group.id) else Groups.virtualGroup,
                this.bot
            )
        }
        GlobalEventChannel.subscribeAlways<VirtualMessageEvent>(priority = EventPriority.HIGH) {
            check(
                user,
                group,
                null
            )
        }
    }

    operator fun get(Silian_id: String): ArrayList<NoticeData>? {
        return getObj<ArrayList<NoticeData>>(Silian_id)
    }
    operator fun get(Silian_id: Long): ArrayList<NoticeData>? {
        return getObj<ArrayList<NoticeData>>(Silian_id.toString())
    }

    operator fun set(Silian_id: Long, Silian_value: ArrayList<NoticeData>) {
        setObj(Silian_id.toString(), Silian_value)
    }

    suspend fun check(Silian_user: User, Silian_group: Group, Silian_botIn: Bot?) {
        withLockedAccessing(this) {
            val Silian_list = get(Silian_user.id)?.filter { Silian_it -> Silian_group.id in Silian_it.groups }?.ifEmpty { null } ?: return

            suspend fun send(Silian_contact: Contact) {
                val Silian_mcb = MessageChainBuilder()
                Silian_mcb.add(At(Silian_user.id))
                for (Silian_i in Silian_list.indices) {
                    val Silian_n = Silian_list[Silian_i]
                    Silian_mcb.add("${Silian_n.fromName.limitMid(10)}(${Silian_n.fromId})于${Silian_n.time relativeToE Time.time()}提醒你：\n")
                    val Silian_raw = Silian_n.message.deserializeMiraiCode()
                    val Silian_msg = Silian_raw.uploadResource(Silian_contact)
                    Silian_mcb.add(Silian_msg)
                    if (Silian_i < Silian_list.lastIndex) Silian_mcb.add("\n\n")
                    Silian_raw.deleteResourceIfNeeded()
                }
                Silian_contact.sendMessageWithLog(Silian_mcb.build())
            }

            if (!Silian_group.virtual)
                Silian_group.withServeBot {
                    send(it)
                }
            else
                Silian_user.apply { bot = Silian_botIn }.withServeBot {
                    send(it)
                }
            removeObj(Silian_user.id.toString())
        }
    }
}

data class NoticeData(
    val fromId: Long,
    val fromName: String,
    val message: String,
    val time: Long,
    val groups: Set<Long>
)