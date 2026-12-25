package tech.shroyer.q25trackpadcustomizer

import android.os.ParcelFileDescriptor
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Runs inside a Shizuku process with shell (adb) privileges. */
class ShellService : IShellService.Stub() {

    private val children = ConcurrentHashMap<String, Process>()

    override fun destroy() {
        children.values.forEach { it.destroyForcibly() }
        exitProcess(0)
    }

    override fun exec(command: String): Array<String> {
        val process = shell(command)
        val output = process.inputStream.bufferedReader().readText()
        return arrayOf(process.waitFor().toString(), output)
    }

    override fun start(id: String, command: String): ParcelFileDescriptor {
        val (readSide, writeSide) = ParcelFileDescriptor.createPipe()
        val process = shell(command)
        children[id] = process
        thread(isDaemon = true) {
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(writeSide).use { out ->
                    val buffer = ByteArray(1024)
                    while (true) {
                        val count = process.inputStream.read(buffer)
                        if (count < 0) break
                        out.write(buffer, 0, count)
                    }
                }
            } catch (_: Exception) {
                // The app went away; do not leave a helper holding the trackpad.
                process.destroyForcibly()
            } finally {
                children.remove(id, process)
            }
        }
        return readSide
    }

    override fun stop(id: String) {
        children.remove(id)?.destroyForcibly()
    }

    override fun writeFile(path: String, text: String): Boolean =
        runCatching { File(path).writeText(text) }.isSuccess

    private fun shell(command: String): Process =
        ProcessBuilder("sh", "-c", command)
            .redirectError(ProcessBuilder.Redirect.to(File("/dev/null")))
            .start()
}
