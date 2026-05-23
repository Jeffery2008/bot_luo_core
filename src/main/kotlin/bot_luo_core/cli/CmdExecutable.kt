package bot_luo_core.cli

import bot_luo_core.cli.Checker.Companion.CHECKERS
import bot_luo_core.cli.annotation.Argument
import bot_luo_core.cli.annotation.Command
import bot_luo_core.cli.annotation.Method
import bot_luo_core.cli.exceptions.CliInternalError
import bot_luo_core.data.Config.CMD_PREFIX
import kotlinx.coroutines.runBlocking
import org.apache.logging.log4j.Level
import kotlin.jvm.Throws
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.callSuspendBy
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.instanceParameter
import kotlin.reflect.full.primaryConstructor

/**
 * # 可执行命令类
 *
 * 包含命令类和命令方法的所有相关信息。
 *
 * 使用[CmdCatalog.registerCmd]方法自动构造此类并添加到命令目录。
 *
 * @param cmd 所属的[命令类][Cmd]
 * @param meth 对应的命令方法函数，类型为[KFunction]<[CmdReceipt]>
 *
 * @property id 结构为[cmdName]-[cmdHead]的字符串，
 */
class CmdExecutable(private val cmd: KClass<out Cmd>, private val meth: KFunction<CmdReceipt>) {

    val cmdAnn: Command = cmd.findAnnotation()?:throw CliInternalError(NullPointerException ("命令类 $cmd 未被注解"))
    val methAnn: Method = meth.findAnnotation()?:throw CliInternalError(NullPointerException ("命令类 $cmd 中方法 ${meth.name} 未被注解"))
    val paramsAnn: Map<KParameter, Argument> by lazy { meth.parameters.filter { Silian_it -> Silian_it.kind == KParameter.Kind.VALUE }.associateWith { Silian_it -> Silian_it.findAnnotation()?: throw CliInternalError(NullPointerException ("命令类 $cmd 方法 ${meth.name} 参数 ${Silian_it.name} 未被注解")) } }

    val cmdName = cmdAnn.name
    val cmdHead = listOf(cmdAnn.name, cmdAnn.display, *cmdAnn.alias)
    val methName = methAnn.name
    val methHead = listOf(methAnn.name, *methAnn.alias)
    val order = methAnn.order
    val pmsLevel = methAnn.pmsLevel

    val logLevel = Level.getLevel(methAnn.defaultLogLevel) ?: Level.INFO

    val display = cmdAnn.display
    val id get() = "$cmdName-$methName"
    val idFixed get() = if (methName == "") cmdName else this.id
    val head get() = CMD_PREFIX[0]+idFixed
    val headPara = when {
        methAnn.alias.isEmpty() -> head
        methName == "" -> "${CMD_PREFIX[0]}$cmdName[-${methAnn.alias.joinToString(",")}]"
        else -> "${CMD_PREFIX[0]}${this.id}(${methAnn.alias.joinToString(",")})"
    }

    val checkers = LinkedHashSet<KClass<out Checker>>().apply{
        addAll(CHECKERS.filter { Silian_c -> Silian_c !in methAnn.ignoreCheckers })
        addAll(methAnn.addonCheckers)
    }

    val alias = cmdAnn.alias
    val subAlias = methAnn.alias
    val usage = cmdAnn.usage
    val notice = cmdAnn.notice
    val caption = cmdAnn.caption
    val subTitle = methAnn.title
    val subUsage = methAnn.usage
    val simples = methAnn.simples

    @Throws(Exception::class)
    fun executeWith(Silian_context: CmdContext, Silian_argsIn: Map<KParameter,Any?>): CmdReceipt {
        val Silian_ins = cmd.primaryConstructor!!.call(Silian_context)
        val Silian_args = HashMap<KParameter,Any?>()
        Silian_args[meth.instanceParameter!!] = Silian_ins
        Silian_args.putAll(Silian_argsIn)
        val Silian_receipt = if (meth.isSuspend) {
            runBlocking {
                meth.callSuspendBy(Silian_args)
            }
        } else {
            meth.callBy(Silian_args)
        }
        return Silian_receipt
    }

    fun getParasFormat(): String {
        val Silian_sb = StringBuilder()
        paramsAnn.values.forEach { Silian_it ->
            Silian_sb.append(formatParameter(Silian_it)).append("  ")
        }
        return Silian_sb.toString().trimEnd()
    }

    override fun toString(): String {
        return this.id
    }
}

fun formatParameter(Silian_arg: Argument): String {
    var Silian_p = Silian_arg.name
    if (Silian_arg.multiValued) Silian_p += "..."
    if (!Silian_arg.literal) Silian_p = "<$Silian_p>"
    if (!Silian_arg.required) Silian_p = "[$Silian_p]"
    return Silian_p
}
