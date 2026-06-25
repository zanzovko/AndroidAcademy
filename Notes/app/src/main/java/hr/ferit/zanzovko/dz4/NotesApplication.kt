package hr.ferit.zanzovko.dz4

import android.app.Application
import hr.ferit.zanzovko.dz4.data.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NotesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NotesApplication)
            modules(appModules)
        }
    }
}