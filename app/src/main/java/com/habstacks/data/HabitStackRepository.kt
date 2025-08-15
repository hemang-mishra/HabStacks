package com.habstacks.data

import com.habstacks.data.database.HabitStackDao
import com.habstacks.data.database.HabitStackWithTasks
import com.habstacks.data.database.toDomainModel
import com.habstacks.data.database.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitStackRepository(private val habitStackDao: HabitStackDao) {

    fun getAllHabitStacks(): Flow<List<HabitStack>> {
        return habitStackDao.getAllHabitStacksWithTasks()
            .map { stacksWithTasks -> stacksWithTasks.map { it.toDomainModel() } }
    }

    fun searchHabitStacks(query: String): Flow<List<HabitStack>> {
        return habitStackDao.searchHabitStacksWithTasks(query)
            .map { stacksWithTasks -> stacksWithTasks.map { it.toDomainModel() } }
    }

    suspend fun getHabitStackById(id: String): HabitStack? {
        return withContext(Dispatchers.IO) {
            habitStackDao.getHabitStackWithTasks(id)?.toDomainModel()
        }
    }

    suspend fun saveHabitStack(habitStack: HabitStack) {
        withContext(Dispatchers.IO) {
            val (stackEntity, taskEntities) = habitStack.toEntity()
            habitStackDao.insertOrUpdateHabitStackWithTasks(stackEntity, taskEntities)
        }
    }

    suspend fun deleteHabitStack(habitStack: HabitStack) {
        withContext(Dispatchers.IO) {
            val (stackEntity, _) = habitStack.toEntity()
            habitStackDao.deleteHabitStack(stackEntity)
            habitStackDao.deleteTasksForHabitStack(habitStack.id)
        }
    }

    suspend fun exportHabitStacksToJson(directory: File): File {
        return withContext(Dispatchers.IO) {
            // Properly collect flow values into a list
            val habitStacks = mutableListOf<HabitStack>()
            getAllHabitStacks().collect { stacks ->
                habitStacks.addAll(stacks)
            }

            val jsonFormat = Json {
                prettyPrint = true
                encodeDefaults = true
            }
            val jsonString = jsonFormat.encodeToString<List<HabitStack>>(habitStacks)

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val file = File(directory, "habstacks_export_$timestamp.json")
            file.writeText(jsonString)

            file
        }
    }

    suspend fun importHabitStacksFromJson(jsonString: String): Int {
        return withContext(Dispatchers.IO) {
            val jsonFormat = Json { ignoreUnknownKeys = true }
            val habitStacks = jsonFormat.decodeFromString<List<HabitStack>>(jsonString)

            habitStacks.forEach { stack ->
                saveHabitStack(stack)
            }

            habitStacks.size
        }
    }
}
