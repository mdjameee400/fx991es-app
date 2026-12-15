package com.example.data

import com.example.engine.AngleUnit
import com.example.engine.HistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal data class PersistedSettingsAndVars(
    val angleUnit: AngleUnit,
    val soundEnabled: Boolean,
    val hapticEnabled: Boolean,
    val ans: Double,
    val vars: Map<String, Double>
)

internal class CalculatorRepository(private val dao: CalculatorDao) {

    val historyFlow: Flow<List<HistoryItem>> = dao.observeHistory().map { list ->
        list.map {
            HistoryItem(
                id = it.id,
                expression = it.expression,
                resultNumeric = it.resultNumeric,
                exactNum = it.exactNum,
                exactDen = it.exactDen,
                timestamp = it.timestamp
            )
        }
    }

    val stateFlow: Flow<PersistedSettingsAndVars> = dao.observeState().map { entity ->
        val s = entity ?: CalculatorStateEntity()
        PersistedSettingsAndVars(
            angleUnit = runCatching { AngleUnit.valueOf(s.angleUnit) }.getOrDefault(AngleUnit.DEG),
            soundEnabled = s.soundEnabled,
            hapticEnabled = s.hapticEnabled,
            ans = s.ans,
            vars = mapOf(
                "A" to s.varA,
                "B" to s.varB,
                "C" to s.varC,
                "D" to s.varD,
                "E" to s.varE,
                "F" to s.varF,
                "X" to s.varX,
                "Y" to s.varY,
                "M" to s.varM
            )
        )
    }

    suspend fun loadInitialState(): PersistedSettingsAndVars {
        val s = dao.getStateOnce() ?: CalculatorStateEntity().also { dao.upsertState(it) }
        return PersistedSettingsAndVars(
            angleUnit = runCatching { AngleUnit.valueOf(s.angleUnit) }.getOrDefault(AngleUnit.DEG),
            soundEnabled = s.soundEnabled,
            hapticEnabled = s.hapticEnabled,
            ans = s.ans,
            vars = mapOf(
                "A" to s.varA,
                "B" to s.varB,
                "C" to s.varC,
                "D" to s.varD,
                "E" to s.varE,
                "F" to s.varF,
                "X" to s.varX,
                "Y" to s.varY,
                "M" to s.varM
            )
        )
    }

    suspend fun saveHistory(item: HistoryItem) {
        dao.insertHistory(
            HistoryEntryEntity(
                expression = item.expression,
                resultNumeric = item.resultNumeric,
                exactNum = item.exact?.num,
                exactDen = item.exact?.den,
                timestamp = item.timestamp
            )
        )
    }

    suspend fun saveState(
        angleUnit: AngleUnit,
        soundEnabled: Boolean,
        hapticEnabled: Boolean,
        ans: Double,
        vars: Map<String, Double>
    ) {
        dao.upsertState(
            CalculatorStateEntity(
                id = 1,
                angleUnit = angleUnit.name,
                soundEnabled = soundEnabled,
                hapticEnabled = hapticEnabled,
                ans = ans,
                varA = vars["A"] ?: 0.0,
                varB = vars["B"] ?: 0.0,
                varC = vars["C"] ?: 0.0,
                varD = vars["D"] ?: 0.0,
                varE = vars["E"] ?: 0.0,
                varF = vars["F"] ?: 0.0,
                varX = vars["X"] ?: 0.0,
                varY = vars["Y"] ?: 0.0,
                varM = vars["M"] ?: 0.0
            )
        )
    }

    suspend fun clearAllPrivateData(
        soundEnabled: Boolean,
        hapticEnabled: Boolean
    ) {
        dao.clearHistory()
        dao.upsertState(
            CalculatorStateEntity(
                id = 1,
                angleUnit = AngleUnit.DEG.name,
                soundEnabled = soundEnabled,
                hapticEnabled = hapticEnabled
            )
        )
    }
}
