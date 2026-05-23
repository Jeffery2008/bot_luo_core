package bot_luo_core.cli

import java.util.*

/**
 * # 命令权限等级
 */
enum class CmdPermissionLevel {
    NONE,
    NORMAL,
    HIGH,
    OP,
    DEBUG;

    companion object {
        operator fun invoke(Silian_name: String): CmdPermissionLevel {
            return when(Silian_name.uppercase(Locale.getDefault())) {
                "NONE" -> NONE
                "NORMAL" -> NORMAL
                "HIGH" -> HIGH
                "OP" -> OP
                "DEBUG" -> DEBUG
                else -> NONE
            }
        }
    }
}