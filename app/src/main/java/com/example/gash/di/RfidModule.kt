package com.example.gash.di

import com.example.gash.core.rfid.GaashTcpRfidReader
import com.example.gash.core.rfid.RfidReader
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RfidModule {

    @Binds
    @Singleton
    abstract fun bindRfidReader(impl: GaashTcpRfidReader): RfidReader
}
