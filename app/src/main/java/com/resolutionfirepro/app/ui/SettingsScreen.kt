package com.resolutionfirepro.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val resolutionSteps = listOf(
    Pair(16, 9),
    Pair(16, 10),
    Pair(3, 2),
    Pair(4, 3),
    Pair(5, 4)
)

@Composable
fun SettingsScreen(
    appName: String,
    deviceWidth: Int,
    deviceHeight: Int,
    deviceDensity: Int,
    initialWidth: Int,
    initialHeight: Int,
    initialDensity: Int,
    initialFpsEnabled: Boolean,
    initialFpsSize: Float,
    onSave: (width: Int, height: Int, density: Int, fpsEnabled: Boolean, fpsSize: Float) -> Unit,
    onRestore: () -> Unit,
    onHomeTabClick: () -> Unit,
    onSettingsTabClick: () -> Unit
) {
    val totalSteps = resolutionSteps.size + 1 // índice 0 = resolução original

    val initialStep = remember {
        calculateStep(initialWidth, initialHeight, deviceWidth, deviceHeight)
    }

    var step by remember { mutableIntStateOf(initialStep) }
    var fpsEnabled by remember { mutableStateOf(initialFpsEnabled) }
    var fpsSize by remember { mutableFloatStateOf(initialFpsSize) }

    val computedWidth = if (step == 0) deviceWidth else {
        val ratio = resolutionSteps[step - 1]
        ((deviceHeight.toFloat() * ratio.first) / ratio.second).roundToInt()
    }
    val computedHeight = deviceHeight
    val computedDensity = if (step == 0) deviceDensity else {
        val scale = computedWidth.toFloat() / deviceWidth.toFloat()
        (deviceDensity * scale).roundToInt().coerceAtLeast(120)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        ScreenTitle(text = "CONFIGURAÇÕES")

        if (appName.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = appName,
                color = SecondaryGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "ESTICAR TELA",
            color = PureWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(12.dp))

        FireCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = step.toFloat(),
                    onValueChange = { step = it.roundToInt() },
                    valueRange = 0f..(totalSteps - 1).toFloat(),
                    steps = totalSteps - 2,
                    colors = SliderDefaults.colors(
                        thumbColor = FireRed,
                        activeTrackColor = FireRed,
                        inactiveTrackColor = Color(0xFF3A0A0A)
                    )
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ResolutionLabel(
                        text = "${deviceWidth}x${deviceHeight}",
                        selected = step == 0
                    )
                    resolutionSteps.forEachIndexed { index, ratio ->
                        val w = ((deviceHeight.toFloat() * ratio.first) / ratio.second).roundToInt()
                        ResolutionLabel(
                            text = "${w}x${deviceHeight}",
                            selected = step == index + 1
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Atual: ${deviceWidth}x${deviceHeight}",
                    color = SecondaryGray,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Selecionado: ${computedWidth}x${computedHeight}",
                    color = FireRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BigActionButton(
                text = "SALVAR",
                onClick = {
                    onSave(computedWidth, computedHeight, computedDensity, fpsEnabled, fpsSize)
                },
                modifier = Modifier.weight(1f)
            )
            BigActionButton(
                text = "RESTAURAR",
                onClick = {
                    step = 0
                    fpsEnabled = false
                    fpsSize = 14f
                    onRestore()
                },
                background = CardBackground,
                borderColor = CardBorder,
                textColor = SecondaryGray,
                glow = false,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "ATIVAR CONTADOR DE FPS",
            color = PureWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Switch(
            checked = fpsEnabled,
            onCheckedChange = { fpsEnabled = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = FireRed,
                uncheckedThumbColor = SecondaryGray,
                uncheckedTrackColor = CardBorder
            )
        )

        Spacer(Modifier.height(16.dp))

        FireCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "TAMANHO DO CONTADOR",
                    color = SecondaryGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = fpsSize,
                    onValueChange = { fpsSize = it },
                    valueRange = 10f..28f,
                    colors = SliderDefaults.colors(
                        thumbColor = FireRed,
                        activeTrackColor = FireRed,
                        inactiveTrackColor = Color(0xFF3A0A0A)
                    )
                )
                Text(
                    text = "${fpsSize.roundToInt()} sp",
                    color = PureWhite,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        BottomBar(
            selectedHome = false,
            onHomeClick = onHomeTabClick,
            onSettingsClick = onSettingsTabClick
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ResolutionLabel(
    text: String,
    selected: Boolean
) {
    Text(
        text = text,
        color = if (selected) PureWhite else SecondaryGray,
        fontSize = 9.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

private fun calculateStep(
    width: Int,
    height: Int,
    deviceWidth: Int,
    deviceHeight: Int
): Int {
    if (width == deviceWidth && height == deviceHeight) return 0
    val targetRatio = height.toFloat() / width.toFloat()
    resolutionSteps.forEachIndexed { index, ratio ->
        val stepRatio = ratio.second.toFloat() / ratio.first.toFloat()
        if (kotlin.math.abs(stepRatio - targetRatio) < 0.05f) {
            return index + 1
        }
    }
    return 0
}
