package hr.ferit.zanzovko.dz4.data.di

import androidx.room.Room
import hr.ferit.zanzovko.dz4.data.TokenProvider
import hr.ferit.zanzovko.dz4.data.local.TaskDatabase
import hr.ferit.zanzovko.dz4.data.logging.AndroidLogger
import hr.ferit.zanzovko.dz4.data.logging.AppLogger
import hr.ferit.zanzovko.dz4.data.network.RetrofitInstance
import hr.ferit.zanzovko.dz4.data.repository.TaskRepository
import hr.ferit.zanzovko.dz4.ui.login.LoginViewModel
import hr.ferit.zanzovko.dz4.ui.taskedit.EditTaskViewModel
import hr.ferit.zanzovko.dz4.ui.tasklist.TaskListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

val loggerModule = module {
    factory<AppLogger> { (tag: String) -> AndroidLogger(tag) }
}

val networkModule = module {
    single { TokenProvider() }
    single { RetrofitInstance.create(get()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            TaskDatabase::class.java,
            "notes-database"
        ).build()
    }
    single { get<TaskDatabase>().taskDao() }
}

val repositoryModule = module {
    single {
        TaskRepository(
            api = get(),
            dao = get(),
            tokenProvider = get(),
            logger = get { parametersOf("TaskRepository") }
        )
    }
}

val viewModelModule = module {
    viewModel {
        LoginViewModel(
            repository = get(),
            logger = get { parametersOf("LoginViewModel") }
        )
    }
    viewModel {
        TaskListViewModel(
            repository = get(),
            logger = get { parametersOf("TaskListViewModel") }
        )
    }
    viewModel { (taskId: String) ->
        EditTaskViewModel(
            repository = get(),
            taskId = taskId,
            logger = get { parametersOf("EditTaskViewModel") }
        )
    }
}

val appModules = listOf(
    loggerModule,
    networkModule,
    databaseModule,
    repositoryModule,
    viewModelModule
)