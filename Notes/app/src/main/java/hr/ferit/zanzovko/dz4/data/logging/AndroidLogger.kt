package hr.ferit.zanzovko.dz4.data.logging

import android.util.Log

class AndroidLogger(private val tag: String) : AppLogger {

    override fun logD(message: String) {
        Log.d(tag, message)
    }

    override fun logI(message: String) {
        Log.i(tag, message)
    }

    override fun logW(message: String) {
        Log.w(tag, message)
    }

    override fun logE(message: String, throwable: Throwable?) {
        Log.e(tag, message, throwable)
    }
}