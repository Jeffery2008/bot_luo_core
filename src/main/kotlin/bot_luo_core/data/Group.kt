package bot_luo_core.data

import bot_luo_core.bot.BotContact
import bot_luo_core.bot.BotContactType
import bot_luo_core.bot.BotLuo
import bot_luo_core.cli.CmdExecutable
import net.mamoe.mirai.Bot
import net.mamoe.mirai.contact.Contact
import net.mamoe.mirai.contact.Group
import net.mamoe.mirai.contact.MemberPermission

/**
 * # 群组类
 *
 * 使用[Groups.readGroup]或[Groups.readGroupOrNull]方法获取实例
 */
class Group internal constructor(
    override val id: Long,
    override var bot: Bot? = null
) : CmdDataObj("data/groups/$id.json", 30000L, true), BotContact {
    override val contactType = BotContactType.Group
    override val defaultData: CmdData
        get() = CmdData(0,0,0,false)//群组命令默认关闭
    override var contact: Contact? = null
        get() {
            if (field == null)
                field = BotLuo.getMiraiContact(this)
            return field
        }

    val virtual: Boolean = id==0L

    override fun unload() {
        Groups.remove(this)
    }

    val name: String
        get() = (contact as Group?)?.name ?: getObj("name") ?: ""

    var pmsGroup: PmsGroup
        get() = PmsGroups[(getObj("pmsGroup")?: "NONE")]
        set(value) = setObj("pmsGroup", value.name)

    var mutedExceptions: ArrayList<String>
        get() = getObj("mutedExceptions")?: Config.MUTED_EXCEPTIONS
        set(value) = setObj("mutedExceptions", value)

    var mutedCheckers: ArrayList<String>
        get() = getObj("mutedCheckers")?: Config.MUTED_CHECKERS
        set(value) = setObj("mutedCheckers", value)

    fun getCmdWorking(Silian_id: String): Boolean {
        return readCmdData(Silian_id).working ?: false //群组默认关闭
    }
    fun getCmdWorking(Silian_cmd: CmdExecutable): Boolean {
        return readCmdData(Silian_cmd).working ?: false //群组默认关闭
    }

    fun setCmdWorking(Silian_id: String, Silian_value: Boolean) {
        return writeCmdData(Silian_id, readCmdData(Silian_id).apply { working = Silian_value })
    }

    fun setCmdWorking(Silian_cmd: CmdExecutable, Silian_value: Boolean) {
        return writeCmdData(Silian_cmd, readCmdData(Silian_cmd).apply { working = Silian_value })
    }

    inline fun withServeBot(Silian_pms: MemberPermission = MemberPermission.MEMBER, Silian_action: (contact: Group)->Unit): Boolean {
        if (virtual) return false
        val Silian_contact = if (bot == null) BotLuo.getContactableBots(this).map { Silian_it -> Silian_it.getGroup(id) }.filter { Silian_it -> Silian_it != null && Silian_it.botPermission >= Silian_pms }.randomOrNull()
        else bot?.getGroup(id)
        return if (Silian_contact == null) false
        else {
            Silian_action(Silian_contact)
            true
        }
    }
}