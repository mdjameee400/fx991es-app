package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LcdHousingBottom
import com.example.ui.theme.LcdHousingTop
import com.example.ui.theme.LcdInk
import com.example.ui.theme.LcdOffBottom
import com.example.ui.theme.LcdOffMid
import com.example.ui.theme.LcdOffTop
import com.example.ui.theme.LcdOnBottom
import com.example.ui.theme.LcdOnMid
import com.example.ui.theme.LcdOnTop
import kotlin.math.abs

@Composable
internal fun NaturalLcdDisplay(
    state: CalculatorUiState,
    formatDisplayExpr: (String) -> String,
    formatNumberOutput: (Double) -> String,
    modifier: Modifier = Modifier
) {
    val lcdDescription = stringResource(R.string.cd_lcd_display)
    val inkArgb = remember { LcdInk.toArgb() }
    val bgOnArgb = remember { LcdOnMid.toArgb() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(LcdHousingTop, LcdHousingBottom)))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            .padding(6.dp)
            .semantics { contentDescription = lcdDescription }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(5.dp))
                .border(1.dp, Color.Black.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                if (!state.isPoweredOn) {
                    drawRect(
                        brush = Brush.verticalGradient(listOf(LcdOffTop, LcdOffMid, LcdOffBottom)),
                        size = size
                    )
                    return@Canvas
                }

                // Powered ON backlit LCD substrate
                drawRect(
                    brush = Brush.verticalGradient(listOf(LcdOnTop, LcdOnMid, LcdOnBottom)),
                    size = size
                )

                // Subtle vertical dot-matrix scanlines
                val stripeStep = 3.dp.toPx()
                var xPos = 0f
                while (xPos < w) {
                    drawRect(
                        color = LcdInk.copy(alpha = 0.025f),
                        topLeft = Offset(xPos, 0f),
                        size = Size(1.dp.toPx(), h)
                    )
                    xPos += stripeStep
                }

                val scale = h / 116f

                // Top Status Bar Indicators
                val topY = 6f * scale
                val boxSize = 14f * scale
                drawIndicatorBox(10f * scale, topY, boxSize, "S", state.shift, inkArgb, bgOnArgb, scale)
                drawIndicatorBox(28f * scale, topY, boxSize, "A", state.alpha || state.sto, inkArgb, bgOnArgb, scale)
                val mVal = state.vars["M"] ?: 0.0
                drawIndicatorBox(46f * scale, topY, boxSize, "M", abs(mVal) > 1e-12, inkArgb, bgOnArgb, scale)
                drawIndicatorBox(w * 0.52f, topY, boxSize, state.angleUnit.shortCode, true, inkArgb, bgOnArgb, scale)

                val mathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkArgb
                    textSize = 11f * scale
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
                drawContext.canvas.nativeCanvas.drawText("Math ▲", w - 10f * scale, topY + boxSize * 0.78f, mathPaint)

                // MODE SETUP menu
                if (state.modeMenuOpen) {
                    val menuPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = inkArgb
                        textSize = 12.5f * scale
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        textAlign = Paint.Align.LEFT
                    }
                    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = inkArgb
                        textSize = 10.5f * scale
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textAlign = Paint.Align.LEFT
                    }
                    val nc = drawContext.canvas.nativeCanvas
                    nc.drawText("1:COMP   2:STAT   3:EQN", 12f * scale, 42f * scale, menuPaint)
                    nc.drawText("4:DEG    5:RAD    6:GRAD", 12f * scale, 66f * scale, menuPaint)
                    nc.drawText("Active: ${state.angleUnit.name}  (4/5/6 or = to exit)", 12f * scale, 96f * scale, subPaint)
                    return@Canvas
                }

                // Error overlay
                if (state.errorMessage != null) {
                    val errPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = inkArgb
                        textSize = 19f * scale
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = inkArgb
                        textSize = 12f * scale
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    val nc = drawContext.canvas.nativeCanvas
                    nc.drawText(state.errorMessage, w / 2f, h * 0.54f, errPaint)
                    nc.drawText("[AC]  : Cancel", w / 2f, h * 0.82f, hintPaint)
                    return@Canvas
                }

                // Sample equation display (√2/2 + √2/3 = 5√2/6)
                if (state.isSampleEq) {
                    val w1 = drawNaturalFraction(34f * scale, 49f * scale, "√2", "2", true, 1.22f * scale, inkArgb)
                    val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = inkArgb
                        textSize = 20f * scale
                        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    drawContext.canvas.nativeCanvas.drawText("+", 34f * scale + w1 / 2f + 13f * scale, 54f * scale, plusPaint)
                    drawNaturalFraction(34f * scale + w1 + 26f * scale, 49f * scale, "√2", "3", true, 1.22f * scale, inkArgb)

                    if (state.showDecimal) {
                        val decPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = inkArgb
                            textSize = 23f * scale
                            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                            textAlign = Paint.Align.RIGHT
                        }
                        drawContext.canvas.nativeCanvas.drawText("1.178511302", w - 12f * scale, h - 12f * scale, decPaint)
                    } else {
                        drawNaturalFraction(w - 42f * scale, 82f * scale, "5√2", "6", true, 1.22f * scale, inkArgb)
                    }
                    return@Canvas
                }

                // Active Input Expression + Cursor
                val exprPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkArgb
                    textSize = 19.5f * scale
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.LEFT
                }

                val safeCursor = state.cursorIndex.coerceIn(0, state.expression.length)
                val beforeDisp = formatDisplayExpr(state.expression.substring(0, safeCursor))
                val afterDisp = formatDisplayExpr(state.expression.substring(safeCursor))
                val fullDisp = beforeDisp + afterDisp

                var shownBefore = beforeDisp
                var shownAfter = afterDisp
                val maxChars = 22
                if (fullDisp.length > maxChars) {
                    val overflow = fullDisp.length - maxChars
                    if (shownBefore.length > overflow) {
                        shownBefore = "◄" + shownBefore.drop(overflow + 1)
                    } else {
                        shownAfter = shownAfter.take((shownAfter.length - overflow).coerceAtLeast(0))
                    }
                }

                val startX = 12f * scale
                val exprBaseline = 45f * scale
                val nc = drawContext.canvas.nativeCanvas
                nc.drawText(shownBefore, startX, exprBaseline, exprPaint)
                val cursorX = startX + exprPaint.measureText(shownBefore)

                if (state.resultNumeric == null && state.cursorVisible) {
                    drawRect(
                        color = LcdInk,
                        topLeft = Offset(cursorX + 1f * scale, 27f * scale),
                        size = Size(2.5f * scale, 19f * scale)
                    )
                }

                nc.drawText(shownAfter, cursorX + 4f * scale, exprBaseline, exprPaint)

                // Bottom-Right Evaluated Result
                if (state.resultNumeric != null) {
                    if (!state.showDecimal && state.resultExact != null) {
                        val (num, den) = state.resultExact
                        if (den == "1") {
                            drawSingleValueLine(w - 12f * scale, h - 12f * scale, num, 1.22f * scale, inkArgb)
                        } else {
                            drawNaturalFraction(w - 40f * scale, 82f * scale, num, den, num.contains('√'), 1.18f * scale, inkArgb)
                        }
                    } else {
                        val outPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = inkArgb
                            textSize = 23f * scale
                            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                            textAlign = Paint.Align.RIGHT
                        }
                        nc.drawText(formatNumberOutput(state.resultNumeric), w - 12f * scale, h - 12f * scale, outPaint)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawIndicatorBox(
    x: Float,
    y: Float,
    boxSize: Float,
    label: String,
    active: Boolean,
    inkArgb: Int,
    bgArgb: Int,
    scale: Float
) {
    if (!active) return
    drawRect(
        color = Color(inkArgb),
        topLeft = Offset(x, y),
        size = Size(boxSize, boxSize)
    )
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = bgArgb
        textSize = 10f * scale
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    drawContext.canvas.nativeCanvas.drawText(label, x + boxSize / 2f, y + boxSize * 0.78f, labelPaint)
}

private fun DrawScope.drawNaturalFraction(
    centerX: Float,
    centerY: Float,
    numStr: String,
    denStr: String,
    hasRadical: Boolean,
    scale: Float,
    inkArgb: Int
): Float {
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkArgb
        textSize = 15.5f * scale
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val numWidth = textPaint.measureText(numStr)
    val denWidth = textPaint.measureText(denStr)
    val radExtra = if (hasRadical) 13f * scale else 0f
    val barWidth = maxOf(numWidth + radExtra, denWidth) + 10f * scale
    val nc = drawContext.canvas.nativeCanvas

    if (hasRadical && numStr.contains('√')) {
        val parts = numStr.split('√', limit = 2)
        val prefix = parts[0]
        val radicand = parts.getOrElse(1) { "" }
        val prefixW = if (prefix.isNotEmpty()) textPaint.measureText(prefix) else 0f
        val radW = textPaint.measureText(radicand)
        val totalW = prefixW + 10f * scale + radW
        val startX = centerX - totalW / 2f

        textPaint.textAlign = Paint.Align.LEFT
        val sy = centerY - 6f * scale
        if (prefix.isNotEmpty()) {
            nc.drawText(prefix, startX, sy, textPaint)
        }

        val sx = startX + prefixW
        val radPath = Path().apply {
            moveTo(sx, sy - 5f * scale)
            lineTo(sx + 3f * scale, sy)
            lineTo(sx + 7f * scale, sy - 13.5f * scale)
            lineTo(sx + 9.5f * scale + radW, sy - 13.5f * scale)
        }
        drawPath(
            path = radPath,
            color = Color(inkArgb),
            style = Stroke(width = 1.7f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        nc.drawText(radicand, sx + 8.5f * scale, sy, textPaint)
    } else {
        nc.drawText(numStr, centerX, centerY - 6f * scale, textPaint)
    }

    drawLine(
        color = Color(inkArgb),
        start = Offset(centerX - barWidth / 2f, centerY - 1.5f * scale),
        end = Offset(centerX + barWidth / 2f, centerY - 1.5f * scale),
        strokeWidth = 1.7f * scale
    )

    textPaint.textAlign = Paint.Align.CENTER
    nc.drawText(denStr, centerX, centerY + 15f * scale, textPaint)
    return barWidth
}

private fun DrawScope.drawSingleValueLine(
    rightX: Float,
    baselineY: Float,
    textStr: String,
    scale: Float,
    inkArgb: Int
) {
    val nc = drawContext.canvas.nativeCanvas
    if (!textStr.contains('√')) {
        val plainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkArgb
            textSize = 22.5f * scale
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        nc.drawText(textStr, rightX, baselineY, plainPaint)
        return
    }

    val radPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkArgb
        textSize = 18f * scale
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
    val match = Regex("""^(-?\d*)√(.+)$""").matchEntire(textStr)
    if (match == null) {
        radPaint.textAlign = Paint.Align.RIGHT
        nc.drawText(textStr, rightX, baselineY, radPaint)
        return
    }

    val prefix = match.groupValues[1]
    val radicand = match.groupValues[2]
    val radW = radPaint.measureText(radicand)
    val prefixW = if (prefix.isNotEmpty()) radPaint.measureText(prefix) else 0f
    val hookW = 9.5f * scale
    val totalW = prefixW + hookW + radW
    val startX = rightX - totalW

    radPaint.textAlign = Paint.Align.LEFT
    if (prefix.isNotEmpty()) {
        nc.drawText(prefix, startX, baselineY, radPaint)
    }

    val sx = startX + prefixW
    val radPath = Path().apply {
        moveTo(sx, baselineY - 5.5f * scale)
        lineTo(sx + 3f * scale, baselineY)
        lineTo(sx + 7f * scale, baselineY - 14f * scale)
        lineTo(sx + hookW + radW + 1f * scale, baselineY - 14f * scale)
    }
    drawPath(
        path = radPath,
        color = Color(inkArgb),
        style = Stroke(width = 1.8f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    nc.drawText(radicand, sx + 8.5f * scale, baselineY, radPaint)
}
