package ir.forsat.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: ProjectEntity): Long

    @Update
    suspend fun update(project: ProjectEntity)

    @Delete
    suspend fun delete(project: ProjectEntity)
}

@Dao
interface ProjectStepDao {
    @Query("SELECT * FROM project_steps ORDER BY stepOrder ASC, id ASC")
    fun getAllSteps(): Flow<List<ProjectStepEntity>>

    @Query("SELECT * FROM project_steps WHERE projectId = :projectId ORDER BY stepOrder ASC, id ASC")
    suspend fun getStepsForProjectOnce(projectId: Long): List<ProjectStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(step: ProjectStepEntity): Long

    @Update
    suspend fun update(step: ProjectStepEntity)

    @Delete
    suspend fun delete(step: ProjectStepEntity)

    @Query("DELETE FROM project_steps WHERE projectId = :projectId")
    suspend fun deleteStepsByProject(projectId: Long)
}

@Dao
interface TaskDao {
    @Query("""
        SELECT * FROM tasks 
        WHERE isStepActive = 1 AND (dateEpochDay = :todayEpoch OR (dateEpochDay < :todayEpoch AND isDone = 0))
        ORDER BY isDone ASC, dateEpochDay ASC, CASE WHEN timeMinutes IS NULL THEN 1 ELSE 0 END, timeMinutes ASC
    """)
    fun getTodayAndOverdueTasks(todayEpoch: Long): Flow<List<TaskEntity>>

    @Query("""
        SELECT * FROM tasks 
        WHERE isStepActive = 1 AND dateEpochDay BETWEEN :startEpoch AND :endEpoch 
        ORDER BY dateEpochDay ASC, CASE WHEN timeMinutes IS NULL THEN 1 ELSE 0 END, timeMinutes ASC
    """)
    fun getTasksInRange(startEpoch: Long, endEpoch: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE projectId IS NOT NULL ORDER BY stepOrder ASC, id ASC")
    fun getAllProjectTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY stepOrder ASC, id ASC")
    suspend fun getTasksForProjectOnce(projectId: Long): List<TaskEntity>

    @Query("DELETE FROM tasks WHERE projectId = :projectId")
    suspend fun deleteTasksForProject(projectId: Long)

    @Query("DELETE FROM tasks WHERE stepId = :stepId")
    suspend fun deleteTasksForStep(stepId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("UPDATE tasks SET dateEpochDay = :newEpochDay, isStepActive = 1 WHERE id = :taskId")
    suspend fun postponeTask(taskId: Long, newEpochDay: Long)
}

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour ASC, minute ASC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE isEnabled = 1")
    suspend fun getEnabledAlarmsOnce(): List<AlarmEntity>

    @Query("UPDATE alarms SET isEnabled = :enabled WHERE groupName = :groupName")
    suspend fun setGroupEnabled(groupName: String, enabled: Boolean)

    @Query("SELECT * FROM alarms WHERE groupName = :groupName")
    suspend fun getAlarmsByGroupOnce(groupName: String): List<AlarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alarm: AlarmEntity): Long

    @Update
    suspend fun update(alarm: AlarmEntity)

    @Delete
    suspend fun delete(alarm: AlarmEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY isPinned DESC, updatedAt DESC")
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)
}

@Dao
interface CountdownDao {
    @Query("SELECT * FROM countdowns ORDER BY targetEpochDay ASC")
    fun getAllCountdowns(): Flow<List<CountdownEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(countdown: CountdownEntity): Long

    @Delete
    suspend fun delete(countdown: CountdownEntity)
}
