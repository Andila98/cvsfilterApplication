package com.andila98.cvsfilterapplication.di

import android.content.Context
import androidx.room.Room
import com.andila98.csvfilterapplication.data.local.AppDatabase
import com.andila98.csvfilterapplication.data.local.UserDao
import com.andila98.csvfilterapplication.data.repository.UserRepository
import com.andila98.csvfilterapplication.data.repository.IUserRepository
import com.andila98.csvfilterapplication.ui.viewmodel.UserListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single<AppDatabase> {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "csv_filter_database"
        ).build()
    }
}

val daoModule = module {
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

val appModules = listOf(
    databaseModule,
    daoModule,
    repositoryModule,
    viewModelModule
)