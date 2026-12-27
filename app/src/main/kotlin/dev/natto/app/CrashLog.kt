package dev.natto.app

import android.app.Application
import android.content.Context
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The last crash, for the owner to send back (no device is ever attached): an uncaught Kotlin/Java
 * exception on any thread is written to `last_crash.txt` ([dir], outside the backup) with the app
 * version and commit, then the app dies as usual. The next launch shows a banner with Share and
 * Dismiss. As in Miso.
 *
 * A native crash (SIGSEGV in the synth) kills the process without reaching this handler, so it
 * leaves no file.
 */
object CrashLog {
    const val FILE = "last_crash.txt"

    fun dir(ctx: Context): File = ctx.noBackupFilesDir

    /** Called once from [NattoApplication.onCreate]; keeps the system handler (the "app stopped" dialog). */
    fun install(app: Application) {
        val dir = dir(app)
        val header = "Natto ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}), commit ${BuildConfig.GIT_COMMIT}\n" +
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}"
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching { write(dir, header, thread.name, e) }
            previous?.uncaughtException(thread, e)
        }
    }

    /** The report text: header, time, thread, full stack trace (causes included). */
    fun report(header: String, thread: String, e: Throwable, now: Date = Date()): String {
        val trace = StringWriter().also { e.printStackTrace(PrintWriter(it)) }.toString()
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(now)
        return "$header\n$time, thread \"$thread\"\n\n$trace"
    }

    fun write(dir: File, header: String, thread: String, e: Throwable) {
        File(dir, FILE).writeText(report(header, thread, e))
    }

    /** The crash report left by the last run, or null. */
    fun pending(dir: File): String? = File(dir, FILE).takeIf { it.isFile }?.let { f -> runCatching { f.readText() }.getOrNull() }?.ifBlank { null }

    fun dismiss(dir: File) { File(dir, FILE).delete() }
}

/** The app: installs [CrashLog] before anything else runs. */
class NattoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}
