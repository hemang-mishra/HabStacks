package com.habstacks.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.habstacks.data.HabitStack
import com.habstacks.data.StackScheduling
import com.habstacks.data.Task
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "habit_stack")
@TypeConverters(SchedulingConverter::class)
data class HabitStackEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val scheduling: StackScheduling?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "task", primaryKeys = ["id"])
data class TaskEntity(
    val id: String,
    val habitStackId: String,
    val title: String,
    val description: String,
    val order: Int
)

data class HabitStackWithTasks(
    @androidx.room.Embedded
    val habitStack: HabitStackEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "habitStackId"
    )
    val tasks: List<TaskEntity>
)

class SchedulingConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromScheduling(scheduling: StackScheduling?): String? {
        return scheduling?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toScheduling(jsonString: String?): StackScheduling? {
        return jsonString?.let { json.decodeFromString<StackScheduling>(it) }
    }
}

// Extension functions to convert between domain and database models
fun HabitStackWithTasks.toDomainModel(): HabitStack {
    return HabitStack(
        id = habitStack.id,
        name = habitStack.name,
        tasks = tasks.map { it.toDomainModel() }.sortedBy { it.order },
        scheduling = habitStack.scheduling,
        createdAt = habitStack.createdAt,
        updatedAt = habitStack.updatedAt
    )
}

fun TaskEntity.toDomainModel(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        order = order
    )
}

fun HabitStack.toEntity(): Pair<HabitStackEntity, List<TaskEntity>> {
    val habitStackEntity = HabitStackEntity(
        id = id,
        name = name,
        scheduling = scheduling,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    val taskEntities = tasks.map {
        TaskEntity(
            id = it.id,
            habitStackId = id,
            title = it.title,
            description = it.description,
            order = it.order
        )
    }

    return Pair(habitStackEntity, taskEntities)
}
