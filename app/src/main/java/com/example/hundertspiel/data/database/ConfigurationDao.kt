package com.example.hundertspiel.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ConfigurationDao {
    @Query("SELECT * FROM game_configurations WHERE id = 1")
    suspend fun getConfiguration(): ConfigurationEntity?

    @Query("SELECT * FROM game_configurations WHERE id = 1")
    fun getConfigurationFlow(): Flow<ConfigurationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfiguration(configuration: ConfigurationEntity)

    @Query("DELETE FROM game_configurations")
    suspend fun deleteAll()
}
