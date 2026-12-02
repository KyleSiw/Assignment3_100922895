package com.example.assignment_3_kyle_siwazalian

import android.app.Application
import com.example.assignment_3_kyle_siwazalian.data.TacoBellRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application class that initializes the shared [TacoBellRepository] and triggers
 * first-launch database seeding immediately after install.
 */
class TacoBellApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val repository: TacoBellRepository by lazy {
        TacoBellRepository.create(this)
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.ensureMenuSeeded()
        }
    }
}
