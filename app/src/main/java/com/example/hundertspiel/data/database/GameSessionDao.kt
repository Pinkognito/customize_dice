package com.example.hundertspiel.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameSessionDao {
    @Query("SELECT * FROM game_sessions ORDER BY lastModified DESC LIMIT 1")
    suspend fun getLastSession(): GameSessionEntity?

    @Query("SELECT * FROM game_sessions ORDER BY lastModified DESC")
    fun getAllSessions(): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GameSessionEntity): Long

    @Update
    suspend fun updateSession(session: GameSessionEntity)

    @Delete
    suspend fun deleteSession(session: GameSessionEntity)

    @Query("DELETE FROM game_sessions")
    suspend fun deleteAllSessions()
}
