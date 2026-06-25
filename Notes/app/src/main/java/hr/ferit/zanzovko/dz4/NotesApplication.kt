package hr.ferit.zanzovko.dz4

import android.app.Application
import hr.ferit.zanzovko.dz4.data.AppContainer

class NotesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
