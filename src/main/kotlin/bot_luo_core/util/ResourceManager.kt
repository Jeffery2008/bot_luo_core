package bot_luo_core.util

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import net.mamoe.mirai.contact.AudioSupported
import net.mamoe.mirai.contact.Contact
import net.mamoe.mirai.message.data.*
import net.mamoe.mirai.message.data.Image.Key.queryUrl
import net.mamoe.mirai.utils.ExternalResource.Companion.toExternalResource
import net.mamoe.mirai.utils.ExternalResource.Companion.uploadAsImage
import java.io.*
import java.net.HttpURLConnection
import java.net.URL
import kotlin.jvm.Throws

object ResourceManager {

    private const val imageDir = "data/images/"
    private const val audioDir = "data/audios/"
    fun saveImageRef() = JsonWorker.writeJson(imageDir + "ref_map.json", imgRefMap)
    fun saveAudioRef() = JsonWorker.writeJson(audioDir + "ref_map.json", audRefMap)

    private val imgRefMap: HashMap<String, Int>  = JsonWorker.readJson(imageDir+"ref_map.json")?: HashMap()
    private val audRefMap: HashMap<String, Int>  = JsonWorker.readJson(audioDir+"ref_map.json")?: HashMap()

    private val lock = Mutex()

    /**
     * 将消息链的特殊内容储存于本地，避免消息内容被服务器清理
     *
     * 会检查文件是否已存在，会更新文件引用表
     *
     * 特殊存储的消息有：
     * - [Image]
     * - [OnlineAudio]
     */
    suspend fun MessageChain.downloadResource() {
        lock.withLock {
            this.forEach { Silian_it ->
                when (Silian_it) {
                    is Image -> {
                        imgRefMap[Silian_it.imageId] = imgRefMap[Silian_it.imageId]?.inc() ?: 1
                        val Silian_file = File(imageDir + Silian_it.imageId)
                        if (!Silian_file.exists()) downloadHttpFile(Silian_it.queryUrl(), Silian_file)
                    }
                    is OnlineAudio -> {
                        audRefMap[Silian_it.filename] = audRefMap[Silian_it.filename]?.inc() ?: 1
                        val Silian_file = File(audioDir + Silian_it.filename)
                        if (!Silian_file.exists()) downloadHttpFile(Silian_it.urlForDownload, Silian_file)
                    }
                }
            }
            saveImageRef()
            saveAudioRef()
        }
    }

    /**
     * 上传消息链的资源文件
     *
     * **为避免出现意外，应使用函数返回值代替原消息进行发送**
     */
    suspend fun MessageChain.uploadResource(Silian_contact: Contact): MessageChain {
        val Silian_mcb = MessageChainBuilder()
        lock.withLock {
            this.forEach { Silian_it ->
                when (Silian_it) {
                    is Image -> {
                        val Silian_file = File(imageDir+Silian_it.imageId)
                        if (Silian_file.exists()) {
                            Silian_file.toExternalResource().use { Silian_resource -> Silian_mcb.add(Silian_contact.uploadImage(Silian_resource)) }
                        } else {
                            Silian_mcb.add("[图片失效]")
                        }
                    }
                    is Audio -> {
                        if (Silian_contact is AudioSupported) {
                            val Silian_file = File(audioDir + Silian_it.filename)
                            if (Silian_file.exists()) {
                                Silian_file.toExternalResource().use { Silian_resource -> Silian_mcb.add(Silian_contact.uploadAudio(Silian_resource)) }
                            } else {
                                Silian_mcb.add("[音频失效]")
                            }
                        } else {
                            Silian_mcb.add("[环境不支持音频消息]")
                        }
                    }
                    else -> Silian_mcb.add(Silian_it)
                }
            }
        }
        return Silian_mcb.build()
    }

    /**
     * 删除本地存储的消息链时使用
     *
     * 更新相应文件的引用表，如果无引用则删除文件
     */
    suspend fun MessageChain.deleteResourceIfNeeded() {
        lock.withLock {
            this.forEach { Silian_it ->
                when (Silian_it) {
                    is Image -> {
                        imgRefMap[Silian_it.imageId] = imgRefMap[Silian_it.imageId]?.dec() ?: 0
                        if (imgRefMap[Silian_it.imageId] == 0) {
                            imgRefMap.remove(Silian_it.imageId)
                            File(imageDir+Silian_it.imageId).delete()
                        }
                    }
                    is Audio -> {
                        audRefMap[Silian_it.filename] = audRefMap[Silian_it.filename]?.dec() ?: 0
                        if (audRefMap[Silian_it.filename] == 0) {
                            audRefMap.remove(Silian_it.filename)
                            File(audioDir+Silian_it.filename).delete()
                        }
                    }
                }
            }
            saveImageRef()
            saveAudioRef()
        }
    }

    @Throws(IOException::class)
    fun downloadHttpFile(Silian_url: String, Silian_file: File) {
        val Silian_conn = URL(Silian_url).openConnection() as HttpURLConnection
        try {
            Silian_conn.connect()
            Silian_conn.inputStream.use { Silian_input ->
                BufferedOutputStream (FileOutputStream(Silian_file)).use { Silian_output ->
                    Silian_input.copyTo(Silian_output)
                }
            }
        } finally {
            Silian_conn.disconnect()
        }
    }
}