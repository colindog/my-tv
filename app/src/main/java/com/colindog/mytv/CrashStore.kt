package com.colindog.mytv

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * 崩溃现场记录：把未捕获异常的堆栈写入应用外部私有目录，
 * 下次启动时由 MainActivity 显示到屏幕上，方便在没有 adb 的设备上排查。
 */
object CrashStore {

    private const val FILE_NAME = "last_crash.txt"

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val text = "thread=${thread.name}\n$sw"
                file(appContext).writeText(text.take(4000))
            } catch (_: Throwable) {
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    /** 取出并清除，保证只展示一次，避免反复干扰启动 */
    fun take(context: Context): String? {
        return try {
            val f = file(context)
            if (!f.exists()) return null
            val text = f.readText()
            f.delete()
            text.ifBlank { null }
        } catch (_: Throwable) {
            null
        }
    }

    private fun file(context: Context): File =
        File(context.getExternalFilesDir(null), FILE_NAME)
}
