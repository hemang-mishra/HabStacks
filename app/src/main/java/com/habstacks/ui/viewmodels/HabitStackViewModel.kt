package com.habstacks.ui.viewmodels

import android.app.Application
import androidx.lifecycle.ViewModel
import com.habstacks.data.HabitStack
import com.habstacks.data.HabitStackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import java.io.File

class HabitStackViewModel(private val repository: HabitStackRepository, private val application: Application) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val habitStacks = _searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllHabitStacks()
            } else {
                repository.searchHabitStacks(query)
            }
        }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    suspend fun deleteHabitStack(habitStack: HabitStack) {
        repository.deleteHabitStack(habitStack)
    }

    suspend fun exportHabitStacks(): File {
        // Get the downloads directory
        val downloadsDir = application.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
            ?: File(application.filesDir, "exports")

        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }

        return repository.exportHabitStacksToJson(downloadsDir)
    }

    suspend fun importHabitStacks(jsonString: String): Int {
        return repository.importHabitStacksFromJson(jsonString)
    }
}
