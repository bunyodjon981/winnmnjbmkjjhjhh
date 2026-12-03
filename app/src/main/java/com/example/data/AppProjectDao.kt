package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppProjectDao {
    @Query("SELECT * FROM app_projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<AppProjectEntity>>

    @Query("SELECT * FROM app_projects WHERE id = :id")
    fun observeProjectById(id: Long): Flow<AppProjectEntity?>

    @Query("SELECT * FROM app_projects WHERE id = :id")
    suspend fun getProjectById(id: Long): AppProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: AppProjectEntity): Long

    @Update
    suspend fun updateProject(project: AppProjectEntity)

    @Query("DELETE FROM app_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)
}
