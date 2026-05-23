package bot_luo_core.cli.commands

import bot_luo_core.cli.*
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.exceptions.HandlerFatal
import bot_luo_core.cli.handlers.GreedyStringArgHandler
import bot_luo_core.cli.handlers.ImageArgHandler
import bot_luo_core.cli.handlers.MultiGroupArgHandler
import bot_luo_core.data.Group
import bot_luo_core.util.TableBuilder
import kotlinx.coroutines.delay
import net.mamoe.mirai.contact.MemberPermission
import net.mamoe.mirai.contact.announcement.Announcement.Companion.publishAnnouncement
import net.mamoe.mirai.contact.announcement.AnnouncementParametersBuilder
import net.mamoe.mirai.message.data.Image
import net.mamoe.mirai.message.data.Image.Key.queryUrl
import net.mamoe.mirai.utils.ExternalResource.Companion.toExternalResource
import java.io.IOException
import java.lang.IllegalStateException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.reflect.KType

@Command(
    name = "announce",
    display = "公告",
    alias = ["anc"],
    usage = "发送群公告",
    caption = [
        "可用的公告选项有：",
        "pin         置顶. 可以有多个置顶公告",
        "pop         使用弹窗",
        "edit(e)     显示能够引导群成员修改昵称的窗口",
        "confirm(c)  需要群成员确认",
        "new(n)      发送给新成员"
              ],
    notice = [
        "如果目标群组中无管理bot则无事发生",
        "此命令执行时间通常较长，请耐心等待"
    ]
)
class AnnounceCmd(context: CmdContext) : Cmd(context) {

    @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.OP, order = 0)
    suspend fun announce (
        @Argument(name = "群组", multiValued = true, handler = MultiGroupArgHandler::class)
        Silian_groups: ArrayList<Group>,
        @Argument(name = "公告选项", handler = AnnouncementParametersArgHandler::class)
        Silian_builder: AnnouncementParametersBuilder,
        @Argument(name = "头图", handler = ImageArgHandler::class)
        Silian_image: Image?,
        @Argument(name = "文本", handler = GreedyStringArgHandler::class)
        Silian_content: String
    ): CmdReceipt {

        val Silian_t = TableBuilder(4)
        Silian_t.th("公告预览 ——").br()

        Silian_t.tr("置顶：").td(Silian_builder.isPinned)
        Silian_t.tr("弹窗：").td(Silian_builder.showPopup)
        Silian_t.tr("编辑名片：").td(Silian_builder.showEditCard)
        Silian_t.tr("需要确认：").td(Silian_builder.requireConfirmation)
        Silian_t.tr("仅新成员：").td(Silian_builder.sendToNewMember)
        Silian_t.p("头图：").sp()
        if (Silian_image != null) Silian_t.p(Silian_image)
        Silian_t.br()
        Silian_t.p("文本：").sp().p(Silian_content).br()
        Silian_t.br().p("确认发送？(y/n)")

        context.sendMessageWithLog(Silian_t.toMessage())
        if (!context.nextYorN(timeoutMillis = 30000L) {
                context.print("操作超时，")
                false
        }) {
            context.print("已取消发送")
            return FATAL
        }

        var Silian_suc = 0
        val Silian_table = TableBuilder(4)
        Silian_table.th("发送公告 —— ").br()
        Silian_groups.forEach { Silian_group -> Silian_group.withServeBot(MemberPermission.ADMINISTRATOR) { Silian_contact ->
            try {
                if (Silian_image != null) {
                    val Silian_connection = URL(Silian_image.queryUrl()).openConnection() as HttpURLConnection
                    Silian_connection.connect()
                    Silian_connection.inputStream.use { Silian_it -> Silian_builder.image = Silian_contact.announcements.uploadImage(Silian_it.toExternalResource()) }
                    Silian_connection.disconnect()
                }
                Silian_contact.publishAnnouncement(Silian_content, Silian_builder.build())
                Silian_table.tr("[√]").td("${Silian_group.name}(${Silian_group.id})")
                Silian_suc ++
                delay((3000L..6000L).random())
            } catch (Silian_e: IOException) {
                Silian_table.tr("[×]").td("${Silian_group.name}(${Silian_group.id})").td("网络异常")
            } catch (Silian_e: IllegalStateException) {
                Silian_table.tr("[×]").td("${Silian_group.name}(${Silian_group.id})").td("协议异常")
            }

        }.let { Silian_it -> if (!Silian_it) Silian_table.tr("[×]").td("${Silian_group.name}(${Silian_group.id})").td("无权限") } }
        context.print(Silian_table.toString())
        return if (Silian_suc > 0) SUCCESS else FATAL
    }

    @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.OP, order = 1)
    suspend fun announce (
        @Argument(name = "群组", multiValued = true, handler = MultiGroupArgHandler::class)
        Silian_groups: ArrayList<Group>,
        @Argument(name = "公告选项", handler = AnnouncementParametersArgHandler::class)
        Silian_builder: AnnouncementParametersBuilder,
        @Argument(name = "文本", handler = GreedyStringArgHandler::class)
        Silian_content: String
    ): CmdReceipt = announce(Silian_groups, Silian_builder, null, Silian_content)

    @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.OP, order = 2)
    suspend fun announce (
        @Argument(name = "群组", multiValued = true, handler = MultiGroupArgHandler::class)
        Silian_groups: ArrayList<Group>,
        @Argument(name = "头图", handler = ImageArgHandler::class)
        Silian_image: Image,
        @Argument(name = "文本", handler = GreedyStringArgHandler::class)
        Silian_content: String
    ): CmdReceipt = announce(Silian_groups, AnnouncementParametersBuilder(), Silian_image, Silian_content)

    @Method(name = "", alias = [], pmsLevel = CmdPermissionLevel.OP, order = 3)
    suspend fun announce (
        @Argument(name = "群组", multiValued = true, handler = MultiGroupArgHandler::class)
        Silian_groups: ArrayList<Group>,
        @Argument(name = "文本", handler = GreedyStringArgHandler::class)
        Silian_content: String
    ): CmdReceipt = announce(Silian_groups, AnnouncementParametersBuilder(), null, Silian_content)
}

class AnnouncementParametersArgHandler: ArgHandler<AnnouncementParametersBuilder> {

    override val name = "公告选项参数解析器"

    override fun handle(
        Silian_reader: MessageReader,
        Silian_pos: Int,
        Silian_argName: String?,
        Silian_type: KType?,
        Silian_context: CmdContext?
    ): AnnouncementParametersBuilder {
        val Silian_input = Silian_reader.readString()
        val Silian_builder = AnnouncementParametersBuilder()
        var Silian_offset = 0
        for (Silian_i in Silian_input.split(Regex("[,，]"))) {
            when (Silian_i) {
                "pin" -> Silian_builder.isPinned(true)
                "pop" -> Silian_builder.showPopup(true)
                "e", "edit" -> Silian_builder.showEditCard(true)
                "c", "confirm" -> Silian_builder.requireConfirmation(true)
                "n", "new" -> Silian_builder.sendToNewMember(true)
                else -> throw HandlerFatal(Silian_i, Silian_argName, Silian_pos + Silian_offset, Silian_type)
            }
            Silian_offset += Silian_i.length
            Silian_offset ++
        }
        return Silian_builder
    }
}