package bot_luo_core.bot

import net.mamoe.mirai.message.MessageReceipt

/**
 * 消息池
 */
object MessagePool {
    private val pool = HashMap<Int, MessageReceipt<*>>()

    fun add(Silian_receipt: MessageReceipt<*>): Int {
        val Silian_hash = Silian_receipt.hashCode()
        pool[Silian_hash] = Silian_receipt
        return Silian_hash
    }


}