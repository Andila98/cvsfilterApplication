package com.andila98.cvsfilterapplication.di

import androidx.room.Room
import com.andila98.cvsfilterapplication.data.local.AppDatabase
import com.andila98.cvsfilterapplication.data.local.UserDao
import com.andila98.cvsfilterapplication.data.repository.IUserRepository
import com.andila98.cvsfilterapplication.data.repository.UserRepository
import com.andila98.cvsfilterapplication.ui.viewmodel.UserListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

object AppModule {

    val databaseModule = module {
        single {
            Room.databaseBuilder(
                androidContext(),
                AppDatabase::class.java,
                "csv_filter_database"
            ).build()
        }

        single<UserDao> {
            get<AppDatabase>().userDao()
        }
    }

    val repositoryModule = module {
        single<IUserRepository> {
            UserRepository(get())
        }
    }

    val viewModelModule = module {
        viewModel {
            UserListViewModel(get())
        }
    }

    val allModules = listOf(
        databaseModule,
        repositoryModule,
        viewModelModule
    )
}
