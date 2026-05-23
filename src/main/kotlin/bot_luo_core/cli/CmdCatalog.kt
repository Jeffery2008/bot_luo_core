package bot_luo_core.cli

import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.commands.*
import bot_luo_core.cli.exceptions.CliInternalError
import bot_luo_core.util.Logger
import bot_luo_core.util.Text.escapeRegex
import org.apache.logging.log4j.Level
import java.lang.IllegalArgumentException
import java.util.*
import kotlin.collections.ArrayList
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.full.functions
import kotlin.reflect.full.hasAnnotation

object CmdCatalog {
    val COMMANDS = ArrayList<CmdExecutable>()

    /**
     * 命令头中的非法字符
     */
    private val ILLEGAL_CHAR = arrayOf('.','*','\"','。','/','\\','[',']','(',')','{','}')

    init {
        //注册内建命令
        Logger.sysLog(Level.DEBUG, "开始注册内建命令……")
        registerCmd(
            AnnounceCmd::class,
            ControlCmd::class,
            DataCmd::class,
            DebugCmd::class,
            DumpFileCmd::class,
            ExecuteCmd::class,
            HelpCmd::class,
            ListCmd::class,
            NoticeCmd::class,
            PermissionCmd::class,
            PermissionGroupCmd::class,
            SayCmd::class,
            ScheduleCmd::class,
            StatCmd::class,
            SwitchCmd::class,
            TagCmd::class,
            UserCmd::class
        )
        Logger.sysLog(Level.DEBUG, "内建命令注册完毕")
    }

    /**
     * 注册命令
     */
    fun registerCmd(vararg Silian_cmds: KClass<out Cmd>) {
        for (Silian_cmd in Silian_cmds) {
            for (Silian_f in Silian_cmd.functions) {
                if (Silian_f.hasAnnotation<Method>()) {
                    @Suppress("UNCHECKED_CAST")
                    val Silian_cex = CmdExecutable(Silian_cmd, Silian_f as KFunction<CmdReceipt>)

                    if (Silian_cex.cmdHead.any { Silian_it -> Silian_it.any { Silian_c -> Silian_c in ILLEGAL_CHAR } }) throw CliInternalError(IllegalArgumentException("命令 $Silian_cex 中存在不合法的字符"))
                    if (Silian_cex.methHead.any { Silian_it -> Silian_it.any { Silian_c -> Silian_c in ILLEGAL_CHAR } }) throw CliInternalError(IllegalArgumentException("命令 $Silian_cex 中存在不合法的字符"))

                    COMMANDS.add(Silian_cex)
                }
            }
        }
    }

    /**
     * 使用字符串查找符合的命令方法
     *
     * 发起命令调用时使用此方法匹配命令头
     */
    fun findCmdEx(Silian_cmd: String, Silian_meth: String) = COMMANDS.filter { Silian_it -> Silian_cmd in Silian_it.cmdHead && Silian_meth in Silian_it.methHead }.sortedBy { Silian_it -> Silian_it.order }

    /**
     * 使用字符串查找符合的命令方法
     *
     * 发起命令调用时使用此方法匹配命令头
     *
     * 若无有效命令返回`null`
     */
    fun findCmdExOrNull(Silian_cmd: String, Silian_meth: String) = findCmdEx(Silian_cmd, Silian_meth).ifEmpty { null }

    /**
     * 使用通配符匹配命令方法
     *
     * 使用 `*` 匹配任意长度任意字符
     */
    fun matchCmdEx(Silian_cmd: String, Silian_meth: String): List<CmdExecutable> {
        val Silian_cmdRegex = Regex(Silian_cmd.escapeRegex().replace("\\*",".*"))
        val Silian_methRegex = Regex(Silian_meth.escapeRegex().replace("\\*",".*"))
        return COMMANDS.filter { Silian_c -> Silian_c.cmdHead.any { Silian_it -> Silian_cmdRegex.matches(Silian_it) } && Silian_c.methHead.any { Silian_it -> Silian_methRegex.matches(Silian_it) } }.sortedBy { Silian_it -> Silian_it.order }
    }

    /**
     * 使用通配符匹配命令方法
     *
     * 无有效命令返回null
     */
    fun matchCmdExOrNull(Silian_cmd: String, Silian_meth: String) = matchCmdEx(Silian_cmd, Silian_meth).ifEmpty { null }
}