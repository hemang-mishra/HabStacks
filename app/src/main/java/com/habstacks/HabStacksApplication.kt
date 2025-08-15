package com.habstacks

import android.app.Application
import com.habstacks.ui.viewmodels.HabitStackViewModelFactory

class HabStacksApplication : Application() {
    companion object {
        private lateinit var instance: HabStacksApplication

        fun getInstance(): HabStacksApplication = instance
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
