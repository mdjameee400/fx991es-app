package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TactileAudioEngine
import com.example.data.CalculatorDatabase
import com.example.data.CalculatorRepository
import com.example.engine.AngleUnit
import com.example.engine.CalculatorError
import com.example.engine.ExactRepresentation
import com.example.engine.HistoryItem
import com.example.engine.KeyCode
import com.example.engine.MathExpressionEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class CalculatorUiState(
    val isPoweredOn: Boolean = true,
    val shift: Boolean = false,
    val alpha: Boolean = false,
    val sto: Boolean = false,
    val hyp: Boolean = false,
    val modeMenuOpen: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val vars: Map<String, Double> = mapOf(
        "A" to 0.0, "B" to 0.0, "C" to 0.0,
        "D" to 0.0, "E" to 0.0, "F" to 0.0,
        "X" to 0.0, "Y" to 0.0, "M" to 0.0
    ),
    val ans: Double = 0.0,
    val expression: String = "",
    val cursorIndex: Int = 0,
    val resultNumeric: Double? = null,
    val resultExact: ExactRepresentation? = null,
    val showDecimal: Boolean = false,
    val isSampleEq: Boolean = false,
    val errorMessage: String? = null,
    val history: List<HistoryItem> = emptyList(),
    val historyIdx: Int = -1,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val rotX: Float = 0f,
    val rotY: Float = 0f,
    val rotZ: Float = 0f,
    val cursorVisible: Boolean = true
)

internal class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val engine = MathExpressionEngine()
    private val repository: CalculatorRepository
    private val audioEngine = TactileAudioEngine(application)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        val db = CalculatorDatabase.getInstance(application)
        repository = CalculatorRepository(db.calculatorDao())

        viewModelScope.launch {
            val saved = repository.loadInitialState()
            _uiState.update {
                it.copy(
                    angleUnit = saved.angleUnit,
                    soundEnabled = saved.soundEnabled,
                    hapticEnabled = saved.hapticEnabled,
                    ans = saved.ans,
                    vars = saved.vars
                )
            }
        }

        viewModelScope.launch {
            repository.historyFlow.collect { historyList ->
                _uiState.update { it.copy(history = historyList) }
            }
        }

        viewModelScope.launch {
            while (true) {
                delay(520)
                val s = _uiState.value
                if (s.isPoweredOn && !s.modeMenuOpen && !s.isSampleEq && s.errorMessage == null && s.resultNumeric == null) {
                    _uiState.update { it.copy(cursorVisible = !it.cursorVisible) }
                } else if (!s.cursorVisible) {
                    _uiState.update { it.copy(cursorVisible = true) }
                }
            }
        }
    }

    fun formatDisplayExpression(expr: String): String = engine.formatDisplayExpression(expr)

    fun formatNumberOutput(num: Double): String = engine.formatNumberOutput(num)

    fun updateOrbitDrag(deltaX: Float, deltaY: Float) {
        _uiState.update { cur ->
            val nextY = (cur.rotY + deltaX * 0.22f).coerceIn(-36f, 36f)
            val nextX = (cur.rotX - deltaY * 0.22f).coerceIn(-32f, 32f)
            cur.copy(rotX = nextX, rotY = nextY)
        }
    }

    fun resetCameraToFront() {
        _uiState.update { it.copy(rotX = 0f, rotY = 0f, rotZ = 0f) }
    }

    fun onKeyAction(code: KeyCode) {
        val cur = _uiState.value
        val isPrimary = code in setOf(KeyCode.EQUALS, KeyCode.AC, KeyCode.DEL, KeyCode.ON)
        audioEngine.triggerFeedback(isPrimary, cur.soundEnabled, cur.hapticEnabled)

        if (!cur.isPoweredOn) {
            if (code == KeyCode.ON) {
                powerOnCalculator()
            }
            return
        }

        if (code == KeyCode.ON) {
            powerOnCalculator()
            return
        }

        if (code == KeyCode.AC && cur.shift) {
            powerOffCalculator()
            return
        }

        if (cur.modeMenuOpen) {
            val nextAngle = when (code) {
                KeyCode.N4 -> AngleUnit.DEG
                KeyCode.N5 -> AngleUnit.RAD
                KeyCode.N6 -> AngleUnit.GRAD
                else -> cur.angleUnit
            }
            val shouldClose = code in setOf(
                KeyCode.N1, KeyCode.N4, KeyCode.N5, KeyCode.N6,
                KeyCode.AC, KeyCode.EQUALS, KeyCode.MODE
            )
            if (shouldClose) {
                _uiState.update {
                    it.copy(
                        angleUnit = nextAngle,
                        modeMenuOpen = false,
                        shift = false,
                        alpha = false,
                        sto = false,
                        hyp = false
                    )
                }
                persistState()
            }
            return
        }

        if (code == KeyCode.MODE) {
            _uiState.update {
                it.copy(
                    modeMenuOpen = !it.modeMenuOpen,
                    shift = false,
                    alpha = false,
                    sto = false,
                    hyp = false
                )
            }
            return
        }

        if (cur.sto) {
            val targetVar = resolveAlphaVarLetter(code)
            if (targetVar != null) {
                val valToStore = engine.cleanFloat(cur.resultNumeric ?: cur.ans)
                val updatedVars = cur.vars.toMutableMap().apply { put(targetVar, valToStore) }
                _uiState.update {
                    it.copy(
                        vars = updatedVars,
                        shift = false,
                        alpha = false,
                        sto = false,
                        hyp = false
                    )
                }
                persistState()
            } else {
                clearModifiersOnly()
            }
            return
        }

        if (code == KeyCode.SHIFT) {
            _uiState.update {
                val nextShift = !it.shift
                it.copy(
                    shift = nextShift,
                    alpha = if (nextShift) false else it.alpha,
                    sto = if (nextShift) false else it.sto
                )
            }
            return
        }

        if (code == KeyCode.ALPHA) {
            _uiState.update {
                val nextAlpha = !it.alpha
                it.copy(
                    alpha = nextAlpha,
                    shift = if (nextAlpha) false else it.shift,
                    sto = if (nextAlpha) false else it.sto
                )
            }
            return
        }

        if (code == KeyCode.LEFT) {
            _uiState.update {
                val nextCursor = if (it.resultNumeric == null) (it.cursorIndex - 1).coerceAtLeast(0) else it.cursorIndex
                it.copy(cursorIndex = nextCursor, shift = false, alpha = false, sto = false, hyp = false, cursorVisible = true)
            }
            return
        }

        if (code == KeyCode.RIGHT) {
            _uiState.update {
                val nextCursor = if (it.resultNumeric == null) (it.cursorIndex + 1).coerceAtMost(it.expression.length) else it.cursorIndex
                it.copy(cursorIndex = nextCursor, shift = false, alpha = false, sto = false, hyp = false, cursorVisible = true)
            }
            return
        }

        if (code == KeyCode.UP) {
            if (cur.history.isNotEmpty()) {
                val nextIdx = if (cur.historyIdx == -1) cur.history.lastIndex else (cur.historyIdx - 1).coerceAtLeast(0)
                val item = cur.history[nextIdx]
                _uiState.update {
                    it.copy(
                        historyIdx = nextIdx,
                        isSampleEq = false,
                        errorMessage = null,
                        expression = item.expression,
                        cursorIndex = item.expression.length,
                        resultNumeric = item.resultNumeric,
                        resultExact = item.exact,
                        shift = false, alpha = false, sto = false, hyp = false
                    )
                }
            } else {
                clearModifiersOnly()
            }
            return
        }

        if (code == KeyCode.DOWN) {
            if (cur.history.isNotEmpty() && cur.historyIdx != -1) {
                if (cur.historyIdx < cur.history.lastIndex) {
                    val nextIdx = cur.historyIdx + 1
                    val item = cur.history[nextIdx]
                    _uiState.update {
                        it.copy(
                            historyIdx = nextIdx,
                            isSampleEq = false,
                            errorMessage = null,
                            expression = item.expression,
                            cursorIndex = item.expression.length,
                            resultNumeric = item.resultNumeric,
                            resultExact = item.exact,
                            shift = false, alpha = false, sto = false, hyp = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            historyIdx = -1,
                            expression = "",
                            cursorIndex = 0,
                            resultNumeric = null,
                            resultExact = null,
                            shift = false, alpha = false, sto = false, hyp = false
                        )
                    }
                }
            } else {
                clearModifiersOnly()
            }
            return
        }

        if (code == KeyCode.AC) {
            _uiState.update {
                it.copy(
                    errorMessage = null,
                    isSampleEq = false,
                    expression = "",
                    cursorIndex = 0,
                    resultNumeric = null,
                    resultExact = null,
                    showDecimal = false,
                    historyIdx = -1,
                    shift = false, alpha = false, sto = false, hyp = false,
                    cursorVisible = true
                )
            }
            return
        }

        if (cur.errorMessage != null) {
            _uiState.update {
                it.copy(
                    errorMessage = null,
                    expression = "",
                    cursorIndex = 0,
                    resultNumeric = null,
                    resultExact = null,
                    shift = false, alpha = false, sto = false, hyp = false
                )
            }
            return
        }

        if (code == KeyCode.DEL) {
            handleDelete()
            return
        }

        if (code == KeyCode.SD) {
            if (cur.alpha) {
                insertTokenAndClear("Y")
            } else {
                _uiState.update {
                    it.copy(
                        showDecimal = !it.showDecimal,
                        shift = false, alpha = false, sto = false, hyp = false
                    )
                }
            }
            return
        }

        if (code == KeyCode.EQUALS) {
            if (cur.isSampleEq || cur.expression.isBlank()) {
                clearModifiersOnly()
                return
            }
            evaluateCurrentExpression()
            return
        }

        if (cur.alpha) {
            val alphaVar = resolveAlphaVarLetter(code)
            if (alphaVar != null) {
                insertTokenAndClear(alphaVar)
                return
            }
            if (code == KeyCode.EXP10) {
                insertTokenAndClear("e")
                return
            }
        }

        if (cur.shift) {
            val shiftToken = when (code) {
                KeyCode.SIN -> "asin("
                KeyCode.COS -> "acos("
                KeyCode.TAN -> "atan("
                KeyCode.HYP -> "abs("
                KeyCode.SQRT -> "cbrt("
                KeyCode.SQ -> "^3"
                KeyCode.POW -> "nthroot("
                KeyCode.INV -> "!"
                KeyCode.LOG -> "10^("
                KeyCode.LN -> "e^("
                KeyCode.EXP10 -> "π"
                KeyCode.DOT -> "Ran#"
                KeyCode.N0 -> "Rnd("
                KeyCode.N6 -> "nPr("
                KeyCode.MUL -> "nCr("
                KeyCode.ADD -> "Pol("
                KeyCode.SUB -> "Rec("
                KeyCode.LPAREN -> "%"
                KeyCode.RPAREN -> ","
                else -> null
            }
            if (shiftToken != null) {
                insertTokenAndClear(shiftToken)
                return
            }
            if (code == KeyCode.MPLUS) {
                handleMemoryAdjust(subtract = true)
                return
            }
        }

        if (code == KeyCode.HYP) {
            _uiState.update {
                it.copy(
                    hyp = !it.hyp,
                    shift = false,
                    alpha = false
                )
            }
            return
        }

        if (code == KeyCode.SIN || code == KeyCode.COS || code == KeyCode.TAN) {
            val baseName = code.name.lowercase()
            val token = if (cur.hyp) "${baseName}h(" else "$baseName("
            insertTokenAndClear(token)
            return
        }

        if (code == KeyCode.RCL) {
            if (cur.shift) {
                _uiState.update {
                    it.copy(shift = false, alpha = false, sto = true)
                }
                return
            }
            val mVal = engine.cleanFloat(cur.vars["M"] ?: 0.0)
            val mText = engine.formatNumberOutput(mVal)
            insertTokenAndClear(if (mVal < 0.0) "($mText)" else mText)
            return
        }

        if (code == KeyCode.MPLUS) {
            handleMemoryAdjust(subtract = false)
            return
        }

        val token = when (code) {
            KeyCode.N0 -> "0"
            KeyCode.N1 -> "1"
            KeyCode.N2 -> "2"
            KeyCode.N3 -> "3"
            KeyCode.N4 -> "4"
            KeyCode.N5 -> "5"
            KeyCode.N6 -> "6"
            KeyCode.N7 -> "7"
            KeyCode.N8 -> "8"
            KeyCode.N9 -> "9"
            KeyCode.DOT -> "."
            KeyCode.ADD -> "+"
            KeyCode.SUB, KeyCode.NEG -> "−"
            KeyCode.MUL -> "×"
            KeyCode.DIV, KeyCode.FRAC -> "÷"
            KeyCode.LPAREN, KeyCode.CALC, KeyCode.INT -> "("
            KeyCode.RPAREN -> ")"
            KeyCode.EXP10 -> "×10^"
            KeyCode.ANS -> "Ans"
            KeyCode.SQRT -> "sqrt("
            KeyCode.SQ -> "^2"
            KeyCode.POW -> "^"
            KeyCode.INV -> "^(-1)"
            KeyCode.LOG -> "log("
            KeyCode.LN -> "ln("
            KeyCode.LOGAB -> "logBase("
            KeyCode.ENG -> "×10^3"
            KeyCode.DMS -> ","
            else -> null
        }

        if (token != null) {
            insertTokenAndClear(token)
        } else {
            clearModifiersOnly()
        }
    }

    private fun powerOnCalculator() {
        _uiState.update {
            it.copy(
                isPoweredOn = true,
                modeMenuOpen = false,
                errorMessage = null,
                expression = "",
                cursorIndex = 0,
                resultNumeric = null,
                resultExact = null,
                showDecimal = false,
                isSampleEq = false,
                shift = false,
                alpha = false,
                sto = false,
                hyp = false,
                cursorVisible = true
            )
        }
    }

    private fun powerOffCalculator() {
        _uiState.update {
            it.copy(
                isPoweredOn = false,
                modeMenuOpen = false,
                errorMessage = null,
                expression = "",
                cursorIndex = 0,
                resultNumeric = null,
                resultExact = null,
                showDecimal = false,
                isSampleEq = false,
                shift = false,
                alpha = false,
                sto = false,
                hyp = false
            )
        }
    }

    private fun handleDelete() {
        _uiState.update { cur ->
            if (cur.isSampleEq) {
                cur.copy(
                    isSampleEq = false,
                    expression = "",
                    cursorIndex = 0,
                    resultNumeric = null,
                    resultExact = null,
                    shift = false, alpha = false, sto = false, hyp = false
                )
            } else if (cur.cursorIndex > 0) {
                val safeCursor = cur.cursorIndex.coerceIn(0, cur.expression.length)
                val before = cur.expression.substring(0, safeCursor)
                val after = cur.expression.substring(safeCursor)
                val fnRegex = Regex("""(nthroot\(|logBase\(|asinh\(|acosh\(|atanh\(|asin\(|acos\(|atan\(|sinh\(|cosh\(|tanh\(|sqrt\(|cbrt\(|sin\(|cos\(|tan\(|log\(|ln\(|abs\(|nPr\(|nCr\(|Pol\(|Rec\(|Rnd\(|Ans|Ran#|×10\^)$""")
                val match = fnRegex.find(before)
                val delLen = match?.value?.length ?: 1
                val nextExpr = before.dropLast(delLen) + after
                cur.copy(
                    expression = nextExpr,
                    cursorIndex = (safeCursor - delLen).coerceAtLeast(0),
                    resultNumeric = null,
                    resultExact = null,
                    shift = false, alpha = false, sto = false, hyp = false,
                    cursorVisible = true
                )
            } else {
                cur.copy(
                    resultNumeric = null,
                    resultExact = null,
                    shift = false, alpha = false, sto = false, hyp = false
                )
            }
        }
    }

    private fun evaluateCurrentExpression() {
        val cur = _uiState.value
        try {
            val res = engine.evaluate(cur.expression, cur.angleUnit, cur.ans, cur.vars)
            val updatedVars = cur.vars.toMutableMap().apply {
                res.updatedX?.let { put("X", it) }
                res.updatedY?.let { put("Y", it) }
            }
            val newHistoryItem = HistoryItem(
                expression = cur.expression,
                resultNumeric = res.value,
                exactNum = res.exact?.num,
                exactDen = res.exact?.den
            )
            _uiState.update {
                it.copy(
                    resultNumeric = res.value,
                    resultExact = res.exact,
                    ans = res.value,
                    vars = updatedVars,
                    showDecimal = false,
                    historyIdx = -1,
                    shift = false, alpha = false, sto = false, hyp = false
                )
            }
            viewModelScope.launch {
                repository.saveHistory(newHistoryItem)
                repository.saveState(
                    angleUnit = _uiState.value.angleUnit,
                    soundEnabled = _uiState.value.soundEnabled,
                    hapticEnabled = _uiState.value.hapticEnabled,
                    ans = _uiState.value.ans,
                    vars = _uiState.value.vars
                )
            }
        } catch (err: CalculatorError) {
            _uiState.update {
                it.copy(
                    resultNumeric = null,
                    resultExact = null,
                    errorMessage = err.message ?: "Syntax ERROR",
                    shift = false, alpha = false, sto = false, hyp = false
                )
            }
        }
    }

    private fun handleMemoryAdjust(subtract: Boolean) {
        val cur = _uiState.value
        try {
            val delta = when {
                cur.resultNumeric != null -> cur.resultNumeric
                cur.expression.isNotBlank() -> engine.evaluate(cur.expression, cur.angleUnit, cur.ans, cur.vars).value
                else -> cur.ans
            }
            val currentM = cur.vars["M"] ?: 0.0
            val nextM = engine.cleanFloat(if (subtract) currentM - delta else currentM + delta)
            val updatedVars = cur.vars.toMutableMap().apply { put("M", nextM) }
            _uiState.update {
                it.copy(
                    vars = updatedVars,
                    shift = false, alpha = false, sto = false, hyp = false
                )
            }
            persistState()
        } catch (err: CalculatorError) {
            _uiState.update {
                it.copy(
                    errorMessage = err.message ?: "Syntax ERROR",
                    shift = false, alpha = false, sto = false, hyp = false
                )
            }
        }
    }

    private fun insertTokenAndClear(token: String) {
        _uiState.update { cur ->
            if (cur.isSampleEq) {
                cur.copy(
                    isSampleEq = false,
                    expression = token,
                    cursorIndex = token.length,
                    resultNumeric = null,
                    resultExact = null,
                    showDecimal = false,
                    shift = false, alpha = false, sto = false, hyp = false,
                    cursorVisible = true
                )
            } else if (cur.resultNumeric != null) {
                val startsWithOp = Regex("""^[+\-−×÷^!]""").containsMatchIn(token)
                val nextExpr = if (startsWithOp) "Ans$token" else token
                cur.copy(
                    expression = nextExpr,
                    cursorIndex = nextExpr.length,
                    resultNumeric = null,
                    resultExact = null,
                    showDecimal = false,
                    shift = false, alpha = false, sto = false, hyp = false,
                    cursorVisible = true
                )
            } else {
                val c = cur.cursorIndex.coerceIn(0, cur.expression.length)
                val nextExpr = cur.expression.substring(0, c) + token + cur.expression.substring(c)
                cur.copy(
                    expression = nextExpr,
                    cursorIndex = c + token.length,
                    shift = false, alpha = false, sto = false, hyp = false,
                    cursorVisible = true
                )
            }
        }
    }

    private fun clearModifiersOnly() {
        _uiState.update { it.copy(shift = false, alpha = false, sto = false, hyp = false) }
    }

    private fun resolveAlphaVarLetter(code: KeyCode): String? = when (code) {
        KeyCode.NEG -> "A"
        KeyCode.DMS -> "B"
        KeyCode.HYP -> "C"
        KeyCode.SIN -> "D"
        KeyCode.COS -> "E"
        KeyCode.TAN -> "F"
        KeyCode.RPAREN -> "X"
        KeyCode.SD -> "Y"
        KeyCode.MPLUS -> "M"
        else -> null
    }

    private fun persistState() {
        val cur = _uiState.value
        viewModelScope.launch {
            repository.saveState(
                angleUnit = cur.angleUnit,
                soundEnabled = cur.soundEnabled,
                hapticEnabled = cur.hapticEnabled,
                ans = cur.ans,
                vars = cur.vars
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
