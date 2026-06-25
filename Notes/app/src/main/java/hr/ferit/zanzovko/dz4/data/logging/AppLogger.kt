package hr.ferit.zanzovko.dz4.data.logging

interface AppLogger {
    fun logD(message: String)
    fun logI(message: String)
    fun logW(message: String)
    fun logE(message: String, throwable: Throwable? = null)
}