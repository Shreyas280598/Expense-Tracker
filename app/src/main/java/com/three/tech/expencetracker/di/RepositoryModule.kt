package com.three.tech.expencetracker.di

import com.three.tech.expencetracker.data.repository.ExpenseRepositoryImpl
import com.three.tech.expencetracker.data.repository.PreferencesRepositoryImpl
import com.three.tech.expencetracker.data.repository.SplitwiseRepositoryImpl
import com.three.tech.expencetracker.domain.repository.ExpenseRepository
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindSplitwiseRepository(impl: SplitwiseRepositoryImpl): SplitwiseRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
