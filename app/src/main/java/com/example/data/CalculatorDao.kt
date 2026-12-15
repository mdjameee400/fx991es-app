package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CalculatorDao {
    @Query("SELECT * FROM history_entries ORDER BY id ASC")
    fun observeHistory(): Flow<List<HistoryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntryEntity)

    @Query("DELETE FROM history_entries")
    suspend fun clearHistory()

    @Query("SELECT * FROM calculator_state WHERE id = 1 LIMIT 1")
    fun observeState(): Flow<CalculatorStateEntity?>

    @Query("SELECT * FROM calculator_state WHERE id = 1 LIMIT 1")
    suspend fun getStateOnce(): CalculatorStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(state: CalculatorStateEntity)
}
