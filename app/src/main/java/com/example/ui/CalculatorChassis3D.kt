package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.KeyCode
import com.example.ui.theme.AcKeyBottom
import com.example.ui.theme.AcKeyMid
import com.example.ui.theme.AcKeyTop
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AlphaPink
import com.example.ui.theme.ChassisBottom
import com.example.ui.theme.ChassisMid
import com.example.ui.theme.ChassisTop
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetallicDark
import com.example.ui.theme.MetallicLight
import com.example.ui.theme.MetallicMid
import com.example.ui.theme.NumKeyBottom
import com.example.ui.theme.NumKeyMid
import com.example.ui.theme.NumKeyTop
import com.example.ui.theme.OpKeyBottom
import com.example.ui.theme.OpKeyMid
import com.example.ui.theme.OpKeyTop
import com.example.ui.theme.ReplayInk
import com.example.ui.theme.SciKeyBottom
import com.example.ui.theme.SciKeyMid
import com.example.ui.theme.SciKeyTop
import com.example.ui.theme.ShiftGold
import com.example.ui.theme.SolarCellBottom
import com.example.ui.theme.SolarCellMid
import com.example.ui.theme.SolarCellTop
import com.example.ui.theme.SolarFrameBottom
import com.example.ui.theme.SolarFrameTop
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VpamIce
import kotlin.math.cos
import kotlin.math.sin

private enum class KeyVisualStyle {
    SCIENTIFIC, NUMERIC, OPERATOR, ACTION_GREEN
}

private data class KeySpec(
    val keyCode: KeyCode,
    val label: String,
    val goldLegend: String? = null,
    val pinkLegend: String? = null,
    val style: KeyVisualStyle = KeyVisualStyle.SCIENTIFIC,
    val compactText: Boolean = false,
    val testTagName: String? = null
)

@Composable
internal fun CalculatorChassis3D(
    state: CalculatorUiState,
    formatDisplayExpr: (String) -> String,
    formatNumberOutput: (Double) -> String,
    onKeyPress: (KeyCode) -> Unit,
    modifier: Modifier = Modifier
) {
    val animRotX by animateFloatAsState(
        targetValue = state.rotX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "rotX"
    )
    val animRotY by animateFloatAsState(
        targetValue = state.rotY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "rotY"
    )
    val animRotZ by animateFloatAsState(
        targetValue = state.rotZ,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "rotZ"
    )

    val chassisDesc = stringResource(R.string.cd_calculator_chassis)
    val chassisShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 34.dp, bottomEnd = 34.dp)

    Box(
        modifier = modifier
            .widthIn(max = 400.dp)
            .fillMaxWidth()
            .graphicsLayer {
                rotationX = animRotX
                rotationY = animRotY
                rotationZ = animRotZ
                cameraDistance = 18f * density
            }
            .semantics { contentDescription = chassisDesc }
    ) {
        // Extruded 3D chassis thickness layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 9.dp)
                .clip(chassisShape)
                .background(Color(0xFF07080B))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(26.dp, chassisShape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(chassisShape)
                .background(Brush.verticalGradient(listOf(ChassisTop, ChassisMid, ChassisBottom)))
                .border(1.dp, Color.White.copy(alpha = 0.17f), chassisShape)
                .drawBehind {
                    val rad = Math.toRadians((128.0 + animRotY * 1.4 - animRotX * 1.1))
                    val dx = cos(rad).toFloat() * size.width
                    val dy = sin(rad).toFloat() * size.height
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.11f),
                                Color.White.copy(alpha = 0.02f),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(dx.coerceAtLeast(100f), dy.coerceAtLeast(100f))
                        )
                    )
                }
                .padding(horizontal = 16.dp, vertical = 15.dp)
        ) {
            ChassisHeader()

            Spacer(modifier = Modifier.height(10.dp))

            NaturalLcdDisplay(
                state = state,
                formatDisplayExpr = formatDisplayExpr,
                formatNumberOutput = formatNumberOutput
            )

            Spacer(modifier = Modifier.height(12.dp))

            ControlDeck(
                state = state,
                onKeyPress = onKeyPress
            )

            Spacer(modifier = Modifier.height(9.dp))

            ScientificMatrix(
                state = state,
                onKeyPress = onKeyPress
            )

            Spacer(modifier = Modifier.height(10.dp))

            NumericMatrix(
                onKeyPress = onKeyPress
            )

            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(0.62f)
                    .height(3.5.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun ChassisHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = "CASIO",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                letterSpacing = 1.6.sp,
                color = TextPrimary
            )
            Text(
                text = "fx-991ES PLUS",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                letterSpacing = 0.3.sp,
                color = Color(0xFFE8EDF5)
            )
            Text(
                text = "NATURAL-V.P.A.M.",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 9.5.sp,
                letterSpacing = 0.4.sp,
                color = VpamIce
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.verticalGradient(listOf(SolarFrameTop, SolarFrameBottom)))
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
                    .padding(3.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(3.dp))
                ) {
                    drawRect(
                        brush = Brush.verticalGradient(listOf(SolarCellTop, SolarCellMid, SolarCellBottom)),
                        size = size
                    )
                    val cols = 4
                    val step = size.width / cols
                    for (i in 1 until cols) {
                        drawLine(
                            color = Color(0xFFFFC8AF).copy(alpha = 0.16f),
                            start = Offset(step * i, 0f),
                            end = Offset(step * i, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }
            }
            Text(
                text = "2nd edition",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = Color(0xFFCBD5E1),
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}

@Composable
private fun ControlDeck(
    state: CalculatorUiState,
    onKeyPress: (KeyCode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
            MetallicPillButton(
                legend = "SHIFT",
                legendColor = ShiftGold,
                activeRingColor = if (state.shift) ShiftGold else null,
                testTag = "key_shift",
                onClick = { onKeyPress(KeyCode.SHIFT) }
            )
            MetallicPillButton(
                legend = "ALPHA",
                legendColor = AlphaPink,
                activeRingColor = when {
                    state.alpha -> AlphaPink
                    state.sto -> AccentCyan
                    else -> null
                },
                testTag = "key_alpha",
                onClick = { onKeyPress(KeyCode.ALPHA) }
            )
        }

        ReplayPad(onKeyPress = onKeyPress)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
            MetallicPillButton(
                legend = "MODE",
                legendColor = Color(0xFFE2E8F0),
                activeRingColor = if (state.modeMenuOpen) AccentCyan else null,
                testTag = "key_mode",
                onClick = { onKeyPress(KeyCode.MODE) }
            )
            MetallicPillButton(
                legend = "ON",
                legendColor = Color(0xFFE2E8F0),
                activeRingColor = if (!state.isPoweredOn) AccentCyan.copy(alpha = 0.7f) else null,
                testTag = "key_on",
                onClick = { onKeyPress(KeyCode.ON) }
            )
        }
    }
}

@Composable
private fun MetallicPillButton(
    legend: String,
    legendColor: Color,
    activeRingColor: Color?,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val yOffset by animateDpAsState(if (isPressed) 2.dp else 0.dp, label = "pillPress")

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = legend,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.5.sp,
            color = legendColor,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.9f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 2.5f
                )
            )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .offset(y = yOffset)
                .size(width = 36.dp, height = 22.dp)
                .shadow(if (isPressed) 1.dp else 4.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(MetallicLight, MetallicMid, MetallicDark)))
                .border(
                    width = if (activeRingColor != null) 2.dp else 0.8.dp,
                    color = activeRingColor ?: Color.White.copy(alpha = 0.42f),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    role = Role.Button,
                    onClickLabel = legend,
                    onClick = onClick
                )
                .testTag(testTag)
                .semantics { contentDescription = legend }
        )
    }
}

@Composable
private fun ReplayPad(
    onKeyPress: (KeyCode) -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 62.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(MetallicLight, MetallicMid, MetallicDark)))
            .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "REPLAY",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 8.5.sp,
            letterSpacing = 0.4.sp,
            color = ReplayInk,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )

        ReplayDirButton("▲", "Up", Alignment.TopCenter, Modifier.padding(top = 1.dp), "key_up") { onKeyPress(KeyCode.UP) }
        ReplayDirButton("▼", "Down", Alignment.BottomCenter, Modifier.padding(bottom = 1.dp), "key_down") { onKeyPress(KeyCode.DOWN) }
        ReplayDirButton("◀", "Left", Alignment.CenterStart, Modifier.padding(start = 4.dp), "key_left") { onKeyPress(KeyCode.LEFT) }
        ReplayDirButton("▶", "Right", Alignment.CenterEnd, Modifier.padding(end = 4.dp), "key_right") { onKeyPress(KeyCode.RIGHT) }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.ReplayDirButton(
    glyph: String,
    desc: String,
    alignment: Alignment,
    extraMod: Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .align(alignment)
            .then(extraMod)
            .size(28.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClickLabel = desc, onClick = onClick)
            .testTag(testTag)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            color = ReplayInk
        )
    }
}

@Composable
private fun ScientificMatrix(
    state: CalculatorUiState,
    onKeyPress: (KeyCode) -> Unit
) {
    val rows: List<List<KeySpec?>> = remember {
        listOf(
            listOf(
                KeySpec(KeyCode.CALC, "CALC", goldLegend = "SOLVE", pinkLegend = "="),
                KeySpec(KeyCode.INT, "∫■□", goldLegend = "d/dx", pinkLegend = ":"),
                null,
                null,
                KeySpec(KeyCode.INV, "x⁻¹", goldLegend = "x!"),
                KeySpec(KeyCode.LOGAB, "log■", goldLegend = "Σ")
            ),
            listOf(
                KeySpec(KeyCode.FRAC, "■/□", goldLegend = "a b/c"),
                KeySpec(KeyCode.SQRT, "√■", goldLegend = "³√■"),
                KeySpec(KeyCode.SQ, "x²", goldLegend = "x³", pinkLegend = "DEC"),
                KeySpec(KeyCode.POW, "x^■", goldLegend = "ˣ√■", pinkLegend = "HEX"),
                KeySpec(KeyCode.LOG, "log", goldLegend = "10ˣ", pinkLegend = "BIN"),
                KeySpec(KeyCode.LN, "ln", goldLegend = "eˣ", pinkLegend = "OCT")
            ),
            listOf(
                KeySpec(KeyCode.NEG, "(−)", goldLegend = "∠", pinkLegend = "A"),
                KeySpec(KeyCode.DMS, "° ’ ”", goldLegend = "FACT", pinkLegend = "B"),
                KeySpec(KeyCode.HYP, "hyp", goldLegend = "Abs", pinkLegend = "C"),
                KeySpec(KeyCode.SIN, "sin", goldLegend = "sin⁻¹", pinkLegend = "D"),
                KeySpec(KeyCode.COS, "cos", goldLegend = "cos⁻¹", pinkLegend = "E"),
                KeySpec(KeyCode.TAN, "tan", goldLegend = "tan⁻¹", pinkLegend = "F")
            ),
            listOf(
                KeySpec(KeyCode.RCL, "RCL", goldLegend = "STO"),
                KeySpec(KeyCode.ENG, "ENG", goldLegend = "←", pinkLegend = "i"),
                KeySpec(KeyCode.LPAREN, "(", goldLegend = "%"),
                KeySpec(KeyCode.RPAREN, ")", goldLegend = ",", pinkLegend = "X"),
                KeySpec(KeyCode.SD, "S⇔D", goldLegend = "a+bi", pinkLegend = "Y", testTagName = "key_sd"),
                KeySpec(KeyCode.MPLUS, "M+", goldLegend = "M−", pinkLegend = "M")
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                row.forEach { spec ->
                    if (spec == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        CalculatorKeySlot(
                            spec = spec,
                            keyHeight = 27.dp,
                            isActiveHighlight = spec.keyCode == KeyCode.HYP && state.hyp,
                            onClick = { onKeyPress(spec.keyCode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericMatrix(
    onKeyPress: (KeyCode) -> Unit
) {
    val rows: List<List<KeySpec>> = remember {
        listOf(
            listOf(
                KeySpec(KeyCode.N7, "7", goldLegend = "CONST", style = KeyVisualStyle.NUMERIC, testTagName = "key_7"),
                KeySpec(KeyCode.N8, "8", goldLegend = "CONV", style = KeyVisualStyle.NUMERIC, testTagName = "key_8"),
                KeySpec(KeyCode.N9, "9", goldLegend = "CLR", style = KeyVisualStyle.NUMERIC, testTagName = "key_9"),
                KeySpec(KeyCode.DEL, "DEL", goldLegend = "INS", style = KeyVisualStyle.ACTION_GREEN, testTagName = "key_del"),
                KeySpec(KeyCode.AC, "AC", goldLegend = "OFF", style = KeyVisualStyle.ACTION_GREEN, testTagName = "key_ac")
            ),
            listOf(
                KeySpec(KeyCode.N4, "4", goldLegend = "MATRIX", style = KeyVisualStyle.NUMERIC, testTagName = "key_4"),
                KeySpec(KeyCode.N5, "5", goldLegend = "VECTOR", style = KeyVisualStyle.NUMERIC, testTagName = "key_5"),
                KeySpec(KeyCode.N6, "6", goldLegend = "nPr", style = KeyVisualStyle.NUMERIC, testTagName = "key_6"),
                KeySpec(KeyCode.MUL, "×", goldLegend = "nCr", style = KeyVisualStyle.OPERATOR, testTagName = "key_mul"),
                KeySpec(KeyCode.DIV, "÷", style = KeyVisualStyle.OPERATOR, testTagName = "key_div")
            ),
            listOf(
                KeySpec(KeyCode.N1, "1", goldLegend = "STAT", style = KeyVisualStyle.NUMERIC, testTagName = "key_1"),
                KeySpec(KeyCode.N2, "2", goldLegend = "CMPLX", style = KeyVisualStyle.NUMERIC, testTagName = "key_2"),
                KeySpec(KeyCode.N3, "3", goldLegend = "BASE", style = KeyVisualStyle.NUMERIC, testTagName = "key_3"),
                KeySpec(KeyCode.ADD, "+", goldLegend = "Pol", style = KeyVisualStyle.OPERATOR, testTagName = "key_add"),
                KeySpec(KeyCode.SUB, "−", goldLegend = "Rec", style = KeyVisualStyle.OPERATOR, testTagName = "key_sub")
            ),
            listOf(
                KeySpec(KeyCode.N0, "0", goldLegend = "Rnd", style = KeyVisualStyle.NUMERIC, testTagName = "key_0"),
                KeySpec(KeyCode.DOT, "•", goldLegend = "Ran#", pinkLegend = "RanInt", style = KeyVisualStyle.NUMERIC, testTagName = "key_dot"),
                KeySpec(KeyCode.EXP10, "×10ˣ", goldLegend = "π", pinkLegend = "e", style = KeyVisualStyle.NUMERIC, compactText = true, testTagName = "key_exp10"),
                KeySpec(KeyCode.ANS, "Ans", goldLegend = "DRG►", style = KeyVisualStyle.NUMERIC, compactText = true, testTagName = "key_ans"),
                KeySpec(KeyCode.EQUALS, "=", style = KeyVisualStyle.OPERATOR, testTagName = "key_equals")
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { spec ->
                    CalculatorKeySlot(
                        spec = spec,
                        keyHeight = 36.dp,
                        isActiveHighlight = false,
                        onClick = { onKeyPress(spec.keyCode) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorKeySlot(
    spec: KeySpec,
    keyHeight: Dp,
    isActiveHighlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val yOffset by animateDpAsState(if (isPressed) 2.dp else 0.dp, label = "keyPress")

    val gradientColors = when (spec.style) {
        KeyVisualStyle.SCIENTIFIC -> listOf(SciKeyTop, SciKeyMid, SciKeyBottom)
        KeyVisualStyle.NUMERIC -> listOf(NumKeyTop, NumKeyMid, NumKeyBottom)
        KeyVisualStyle.OPERATOR -> listOf(OpKeyTop, OpKeyMid, OpKeyBottom)
        KeyVisualStyle.ACTION_GREEN -> listOf(AcKeyTop, AcKeyMid, AcKeyBottom)
    }

    val keyFontSize = when {
        spec.style == KeyVisualStyle.SCIENTIFIC -> 11.sp
        spec.style == KeyVisualStyle.ACTION_GREEN -> 13.5.sp
        spec.compactText -> 12.5.sp
        spec.style == KeyVisualStyle.OPERATOR -> 17.5.sp
        else -> 16.5.sp
    }

    val hasBothLegends = spec.goldLegend != null && spec.pinkLegend != null
    val legendFontSize = when {
        spec.style == KeyVisualStyle.SCIENTIFIC && hasBothLegends -> 8.2.sp
        spec.style == KeyVisualStyle.SCIENTIFIC -> 9.2.sp
        hasBothLegends -> 9.0.sp
        else -> 9.8.sp
    }
    val legendStyle = TextStyle(
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        letterSpacing = if (hasBothLegends) (-0.2).sp else 0.1.sp,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.92f),
            offset = Offset(0f, 1.5f),
            blurRadius = 2.5f
        )
    )

    val shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 8.dp, bottomEnd = 8.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(15.dp)
                .padding(horizontal = 1.dp),
            horizontalArrangement = if (hasBothLegends) {
                Arrangement.SpaceBetween
            } else {
                Arrangement.Center
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (spec.goldLegend != null) {
                Text(
                    text = spec.goldLegend,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = legendFontSize,
                    color = ShiftGold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    style = legendStyle
                )
            }
            if (spec.pinkLegend != null) {
                Text(
                    text = spec.pinkLegend,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = legendFontSize,
                    color = AlphaPink,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    style = legendStyle
                )
            }
        }

        Spacer(modifier = Modifier.height(2.5.dp))

        Box(
            modifier = Modifier
                .offset(y = yOffset)
                .fillMaxWidth()
                .height(keyHeight)
                .shadow(if (isPressed) 1.dp else 4.dp, shape)
                .clip(shape)
                .background(Brush.verticalGradient(gradientColors))
                .border(
                    width = if (isActiveHighlight) 1.6.dp else 0.7.dp,
                    color = if (isActiveHighlight) AccentCyan else Color.White.copy(alpha = 0.24f),
                    shape = shape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = Color.White),
                    role = Role.Button,
                    onClickLabel = spec.label,
                    onClick = onClick
                )
                .then(
                    if (spec.testTagName != null) Modifier.testTag(spec.testTagName) else Modifier
                )
                .semantics {
                    contentDescription = buildString {
                        append(spec.label)
                        spec.goldLegend?.let { append(", Shift $it") }
                        spec.pinkLegend?.let { append(", Alpha $it") }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = spec.label,
                fontFamily = if (spec.style == KeyVisualStyle.NUMERIC) JetBrainsMonoFontFamily else SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = keyFontSize,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
            )
        }
    }
}
