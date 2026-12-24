package com.deniscerri.ytdl.util

import android.content.Context
import com.deniscerri.ytdl.database.DBManager
import com.deniscerri.ytdl.database.enums.DownloadType
import com.deniscerri.ytdl.database.models.Format
import com.deniscerri.ytdl.database.models.LogItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.system.exitProcess

class CrashListener(context: Context) : Thread.UncaughtExceptionHandler {

    private val context = context.applicationContext ?: context

    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        // Persist the crash synchronously (with a hard timeout) before delegating to Android's
        // original handler, which is responsible for terminating the process and reporting it.
        runCatching {
            runBlocking(Dispatchers.IO) {
                withTimeout(CRASH_LOG_TIMEOUT_MS) {
                    createLog(
                        "${throwable.message}\n\n${throwable.stackTrace.joinToString("\n")}"
                    )
                }
            }
        }

        val handler = previousHandler
        if (handler != null && handler !== this) {
            handler.uncaughtException(thread, throwable)
        } else {
            exitProcess(10)
        }
    }

    private suspend fun createLog(message: String) {
        runCatching {
            val db = DBManager.getInstance(context)
            db.logDao.insert(
                LogItem(
                    id = 0L,
                    title = "APP CRASH",
                    content = message,
                    format = Format("", "", "", "", "", 0, "", "", "", "", "", ""),
                    downloadType = DownloadType.command,
                    downloadTime = System.currentTimeMillis()
                )
            )
        }
    }

    fun registerExceptionHandler() {
        synchronized(registrationLock) {
            // MainActivity can be recreated for configuration changes. Keep one process-wide
            // handler and retain only the Application context, never a destroyed Activity.
            if (registeredHandler != null) return
            previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler(this)
            registeredHandler = this
        }
    }

    companion object {
        private const val CRASH_LOG_TIMEOUT_MS = 5_000L
        private val registrationLock = Any()
        @Volatile
        private var registeredHandler: CrashListener? = null
    }
}
