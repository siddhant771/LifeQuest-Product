package com.app.lifequest

import android.app.Application
import com.app.lifequest.data.dto.remote.network.TokenStorage
import com.app.lifequest.data.local.LifeQuestDatabase
import com.app.lifequest.data.local.OfflineProofQueue
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LifeQuestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenStorage.initialize(this)
        LifeQuestDatabase.initialize(this)
        OfflineProofQueue.schedule(this)
    }
}
