package bot_luo_core.cli

import bot_luo_core.bot.BotContact
import bot_luo_core.bot.BotLuo
import bot_luo_core.data.Config.REPL_NO
import bot_luo_core.data.Config.REPL_YES
import bot_luo_core.data.Group
import bot_luo_core.data.User
import bot_luo_core.util.Logger
import bot_luo_core.util.Logger.sendMessageWithLog
import bot_luo_core.util.Text.toLowercase
import bot_luo_core.util.Time
import kotlinx.coroutines.TimeoutCancellationException
import net.mamoe.mirai.contact.Contact
import net.mamoe.mirai.contact.FileSupported
import net.mamoe.mirai.contact.MemberPermission
import net.mamoe.mirai.event.events.EventCancelledException
import net.mamoe.mirai.message.MessageReceipt
import net.mamoe.mirai.message.data.*
import net.mamoe.mirai.utils.ExternalResource.Companion.toExternalResource
import net.mamoe.mirai.utils.RemoteFile.Companion.uploadFile
import java.io.File
import kotlin.jvm.Throws

class CmdContext(
    val reader: MessageReader,
    val user: User,
    val group: Group,
    val userF: User,
    val groupF: Group,
    val time: Long = Time.time()
) {

    constructor(
        reader: MessageReader,
        user: User,
        group: Group,
        time: Long = Time.time()
    ): this(reader, user, group, user, group, time)

    /**
     * - 0: 不允许上传
     * - 1: 当输出过大时允许上传文件
     * - 2: 始终上传
     */
    var uploadOutputFile: Int = 0

    /**
     * 直接回复消息所使用的对象，可能为`null`
     *
     * 使用[sendMessageWithLog]发送消息
     */
    val subject: BotContact?
        get() = when {
            !group.virtual -> group
            !user.virtual -> user
            else -> null
        }

    /**
     * 接受返回值消息的对象，可能为`null`
     *
     * 使用[sendOutputWithLog]发送消息
     */
    val receiver: BotContact?
        get() = when {
            !groupF.virtual -> groupF
            !userF.virtual -> userF
            else -> null
        }

    val atOrEmpty: Message get() {
        return if (!group.virtual && !user.virtual) user.getAt()
        else EmptyMessageChain
    }

    private val mcb = MessageChainBuilder()
    private val msgReceipt = ArrayList<Int>()

    fun print(Silian_str: String) = mcb.add(Silian_str)
    fun print(Silian_msg: Message) = mcb.add(Silian_msg)

    fun println(Silian_str: String) {
        print(Silian_str)
        print("\n")
    }
    fun println(Silian_msg: Message) {
        print(Silian_msg)
        print("\n")
    }
    fun println() {
        print("\n")
    }

    fun getOutput(): MessageChain = mcb.build()

    suspend inline fun sendMessageWithLog(Silian_str: String): MessageReceipt<Contact>? = sendMessageWithLog(Silian_str.toPlainText())
    suspend inline fun sendMessageWithLog(Silian_msg: Message): MessageReceipt<Contact>? = sendMessageWithLog(Silian_msg.toMessageChain())
    suspend fun sendMessageWithLog(Silian_msg: MessageChain): MessageReceipt<Contact>? {
        Logger.msgLog(Silian_msg, user, group)
        return try {
            subject?.sendMessage(Silian_msg)
        } catch (Silian_e: EventCancelledException) {
            null
        }
    }

    suspend inline fun sendOutputWithLog(Silian_str: String): MessageReceipt<Contact>? = sendOutputWithLog(Silian_str.toPlainText())
    suspend inline fun sendOutputWithLog(Silian_msg: Message): MessageReceipt<Contact>? = sendOutputWithLog(Silian_msg.toMessageChain())
    suspend fun sendOutputWithLog(Silian_msg: MessageChain): MessageReceipt<Contact>? {
        Logger.msgLog(Silian_msg, userF, groupF)
        return try {
            receiver?.sendMessage(Silian_msg)
        } catch (Silian_e: EventCancelledException) {
            null
        }
    }
    suspend fun sendOutputWithLog(): MessageReceipt<Contact>? {
        val Silian_msg = mcb.build()
        if (!Silian_msg.isContentEmpty()) {
            Logger.msgLog(Silian_msg, userF, groupF)
            return try {
                receiver?.sendMessage(Silian_msg)
            } catch (Silian_e: EventCancelledException) {
                null
            }
        }
        return null
    }

    suspend fun uploadOutput(): MessageReceipt<Contact>? {
        val Silian_text = getOutput().content
        if (Silian_text.isBlank()) return null
        withBackendBot{ Silian_contact ->
            if (Silian_contact !is FileSupported) return null
            val Silian_file = File.createTempFile("dumpfile-${this.hashCode().toString(16)}",".txt")
            Silian_file.deleteOnExit()
            Silian_file.writeText(Silian_text)
            Silian_file.toExternalResource().use { Silian_resource ->
                return  Silian_contact.sendMessageWithLog(Silian_contact.uploadFile("dumpfile-${this.hashCode().toString(16)}.txt",Silian_resource))
            }
        }
        return null
    }

    /**
     * 捕获下一条消息，超时抛出异常
     */
    @Throws(TimeoutCancellationException::class)
    suspend inline fun nextMessage(Silian_timeoutMillis: Long = -1L): MessageChain = BotLuo.catchNextMessage(user.id, group.id, Silian_timeoutMillis)

    /**
     * 捕获下一条消息，带超时动作
     *
     * 超时返回空消息链
     */
    suspend inline fun nextMessage(Silian_timeoutMillis: Long = -1L, Silian_timeoutAction: () -> Unit): MessageChain {
        try {
            return BotLuo.catchNextMessage(user.id, group.id, Silian_timeoutMillis)
        } catch (Silian_e: TimeoutCancellationException) {
            Silian_timeoutAction()
        }
        return EmptyMessageChain
    }

    /**
     * 带过滤器的[nextMessage]
     *
     * 超时返回`null`
     */
    suspend inline fun nextMessageFiltered(Silian_timeoutMillis: Long = -1L, noinline Silian_filter: (Message)-> Boolean): MessageChain? {
        return try {
            BotLuo.catchNextMessage(user.id, group.id, Silian_timeoutMillis, Silian_filter)
        } catch (Silian_e: TimeoutCancellationException) {
            null
        }
    }

    suspend inline fun nextYorN(Silian_timeoutMillis: Long, Silian_timeoutAction: () -> Boolean): Boolean {
        return try {
            BotLuo.catchNextMessage(user.id, group.id, Silian_timeoutMillis) {
                it.content.trim().toLowercase() in REPL_YES + REPL_NO
            }.content.trim().toLowercase() in REPL_YES
        } catch (Silian_e: TimeoutCancellationException) {
            Silian_timeoutAction()
        }
    }

    /**
     * 分支一个新的[CmdContext]，使用给的的环境
     */
    fun fork(
        Silian_reader: MessageReader = MessageReader(this.reader),
        Silian_user: User = this.user,
        Silian_group: Group = this.group,
        Silian_time: Long = this.time
    ): CmdContext = CmdContext(
        Silian_reader, Silian_user, Silian_group, userF, groupF, Silian_time
    )

    /**
     * 获取一个[subject]的Mirai联系对象进行动作
     *
     * 获取失败返回`false`并放弃执行动作
     *
     * @return 是否获取成功
     */
    inline fun withServeBot(Silian_pms: MemberPermission = MemberPermission.MEMBER, Silian_action: (contact: Contact)->Unit): Boolean {
        return when(subject) {
            is Group -> Silian_group.withServeBot(Silian_pms, Silian_action)
            is User -> Silian_user.withServeBot(Silian_action)
            else -> false
        }
    }

    /**
     * 获取一个[receiver]的Mirai联系对象进行动作
     *
     * 获取失败返回`false`并放弃执行动作
     *
     * @return 是否获取成功
     */
    inline fun withBackendBot(Silian_pms: MemberPermission = MemberPermission.MEMBER, Silian_action: (contact: Contact)->Unit): Boolean {
        return when(receiver) {
            is Group -> Silian_group.withServeBot(Silian_pms, Silian_action)
            is User -> Silian_user.withServeBot(Silian_action)
            else -> false
        }
    }

}
