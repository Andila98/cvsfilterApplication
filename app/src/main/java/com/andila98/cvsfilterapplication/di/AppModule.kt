package com.andila98.cvsfilterapplication.di

import android.content.Context
import androidx.room.Room
import com.andil98.csvfilterapplication.data.local.AppDatabase
import com.andila98.csvfilterapplication.data.local.UserDao
import com.andila98.csvfilterapplication.data.repository.UserRepository
import com.andila98.csvfilterapplication.data.repository.IUserRepository
import com.andila98.csvfilterapplication.ui.viewmodel.UserListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

object AppModule {

    val dataModule = module {
        // Database
        single<AppDatabase> {
            Room.databaseBuilder(
                androidContext(),
                AppDatabase::class.java,
                "csv_filter_database"
            ).build()
        }

        // DAO
        single<UserDao> {
            get<AppDatabase>().userDao()
        }

        // Repository
        single<IUserRepository> {
            UserRepository(get())
        }
    }

    val viewModelModule = module {
        viewModel {
            UserListViewModel(get())
        }
    }

    val allModules = listOf(dataModule, viewModelModule)
}