package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_entries")
internal data class HistoryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val expression: String,
    val resultNumeric: Double,
    val exactNum: String?,
    val exactDen: String?,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "calculator_state")
internal data class CalculatorStateEntity(
    @PrimaryKey val id: Int = 1,
    val angleUnit: String = "DEG",
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val ans: Double = 0.0,
    val varA: Double = 0.0,
    val varB: Double = 0.0,
    val varC: Double = 0.0,
    val varD: Double = 0.0,
    val varE: Double = 0.0,
    val varF: Double = 0.0,
    val varX: Double = 0.0,
    val varY: Double = 0.0,
    val varM: Double = 0.0
)
