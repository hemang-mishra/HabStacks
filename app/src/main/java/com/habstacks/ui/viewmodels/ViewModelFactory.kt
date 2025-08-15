package com.habstacks.ui.viewmodels

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.habstacks.HabStacksApplication
import com.habstacks.data.HabitStackRepository
import com.habstacks.data.database.HabStacksDatabase

class ViewModelFactory {
    companion object {
        fun getHabitStackViewModelFactory(application: Application? = null): HabitStackViewModelFactory {
            val app = application ?: HabStacksApplication.getInstance()
            val database = HabStacksDatabase.getDatabase(app)
            val repository = HabitStackRepository(database.habitStackDao())
            return HabitStackViewModelFactory(repository, app)
        }

        fun getCreateEditStackViewModelFactory(stackId: String?, application: Application? = null): CreateEditStackViewModelFactory {
            val app = application ?: HabStacksApplication.getInstance()
            val database = HabStacksDatabase.getDatabase(app)
            val repository = HabitStackRepository(database.habitStackDao())
            return CreateEditStackViewModelFactory(repository, stackId)
        }

        fun getScheduleViewModelFactory(application: Application? = null): ScheduleViewModelFactory {
            val app = application ?: HabStacksApplication.getInstance()
            val database = HabStacksDatabase.getDatabase(app)
            val repository = HabitStackRepository(database.habitStackDao())
            return ScheduleViewModelFactory(repository)
        }
    }
}

class HabitStackViewModelFactory(
    private val repository: HabitStackRepository,
    private val application: Application
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitStackViewModel::class.java)) {
            return HabitStackViewModel(repository, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class CreateEditStackViewModelFactory(
    private val repository: HabitStackRepository,
    private val stackId: String?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateEditStackViewModel::class.java)) {
            return CreateEditStackViewModel(repository, stackId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class ScheduleViewModelFactory(
    private val repository: HabitStackRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScheduleViewModel::class.java)) {
            return ScheduleViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
