package tech.shroyer.q25trackpadcustomizer

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.ParcelFileDescriptor
import rikka.shizuku.Shizuku
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.CopyOnWriteArraySet

/** App-side access to [ShellService]. */
object Shell {

    enum class Status { NOT_RUNNING, NO_PERMISSION, READY }

    private const val PERMISSION_REQUEST = 1001

    @Volatile
    private var service: IShellService? = null
    private var args: Shizuku.UserServiceArgs? = null
    private val listeners = CopyOnWriteArraySet<() -> Unit>()

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            service = IShellService.Stub.asInterface(binder)
            listeners.forEach { it() }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            service = null
        }
    }

    fun init(context: Context) {
        val version = context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode.toInt()
        args = Shizuku.UserServiceArgs(ComponentName(context.packageName, ShellService::class.java.name))
            .daemon(false)
            .processNameSuffix("shell")
            .version(version)
        Shizuku.addBinderReceivedListenerSticky { bind() }
        Shizuku.addBinderDeadListener { service = null }
        Shizuku.addRequestPermissionResultListener { _, result ->
            if (result == PackageManager.PERMISSION_GRANTED) bind()
        }
    }

    fun status(): Status = when {
        !Shizuku.pingBinder() || Shizuku.isPreV11() -> Status.NOT_RUNNING
        Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED -> Status.NO_PERMISSION
        else -> Status.READY
    }

    fun requestPermission() {
        if (status() == Status.NO_PERMISSION) Shizuku.requestPermission(PERMISSION_REQUEST) else bind()
    }

    private fun bind() {
        val serviceArgs = args ?: return
        if (status() != Status.READY || service != null) return
        runCatching { Shizuku.bindUserService(serviceArgs, connection) }
    }

    /** Called on the main thread each time the shell service (re)connects. */
    fun addConnectedListener(listener: () -> Unit) {
        listeners.add(listener)
        if (service != null) listener() else bind()
    }

    fun removeConnectedListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    /** Returns (success, stdout). Fails immediately if the service is not connected yet. */
    fun run(command: String): Pair<Boolean, String?> {
        val current = service ?: run {
            bind()
            return Pair(false, null)
        }
        return try {
            val (code, output) = current.exec(command)
            Pair(code == "0", output)
        } catch (_: Exception) {
            Pair(false, null)
        }
    }

    fun writeFile(path: String, text: String): Boolean =
        runCatching { service?.writeFile(path, text) == true }.getOrDefault(false)

    @Throws(IOException::class)
    fun spawn(command: String): Process {
        val current = service ?: throw IOException("Shizuku service is not connected")
        val id = UUID.randomUUID().toString()
        val output = try {
            current.start(id, command)
        } catch (e: Exception) {
            throw IOException(e)
        }
        return RemoteProcess(current, id, ParcelFileDescriptor.AutoCloseInputStream(output))
    }

    private class RemoteProcess(
        private val owner: IShellService,
        private val id: String,
        private val output: InputStream
    ) : Process() {
        override fun getInputStream(): InputStream = output
        override fun getErrorStream(): InputStream = "".byteInputStream()
        override fun getOutputStream(): OutputStream = OutputStream.nullOutputStream()
        override fun waitFor(): Int = 0
        override fun exitValue(): Int = 0
        override fun destroy() {
            runCatching { owner.stop(id) }
        }
    }
}
