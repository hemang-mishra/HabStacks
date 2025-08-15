package com.habstacks.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitStackDao {
    @Query("SELECT * FROM habit_stack ORDER BY updatedAt DESC")
    fun getAllHabitStacks(): Flow<List<HabitStackEntity>>

    @Query("SELECT * FROM habit_stack WHERE id = :id")
    suspend fun getHabitStackById(id: String): HabitStackEntity?

    @Query("SELECT * FROM habit_stack WHERE name LIKE '%' || :query || '%'")
    fun searchHabitStacks(query: String): Flow<List<HabitStackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitStack(habitStack: HabitStackEntity): Long

    @Update
    suspend fun updateHabitStack(habitStack: HabitStackEntity)

    @Delete
    suspend fun deleteHabitStack(habitStack: HabitStackEntity)

    @Transaction
    suspend fun insertOrUpdateHabitStackWithTasks(
        habitStack: HabitStackEntity,
        tasks: List<TaskEntity>
    ) {
        val habitStackId = insertHabitStack(habitStack)
        deleteTasksForHabitStack(habitStack.id)
        insertTasks(tasks)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM task WHERE habitStackId = :habitStackId")
    suspend fun deleteTasksForHabitStack(habitStackId: String)

    @Transaction
    @Query("SELECT * FROM habit_stack WHERE id = :habitStackId")
    suspend fun getHabitStackWithTasks(habitStackId: String): HabitStackWithTasks?

    @Transaction
    @Query("SELECT * FROM habit_stack ORDER BY updatedAt DESC")
    fun getAllHabitStacksWithTasks(): Flow<List<HabitStackWithTasks>>

    @Transaction
    @Query("SELECT * FROM habit_stack WHERE name LIKE '%' || :query || '%'")
    fun searchHabitStacksWithTasks(query: String): Flow<List<HabitStackWithTasks>>
}
