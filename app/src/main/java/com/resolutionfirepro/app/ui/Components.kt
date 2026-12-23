package com.resolutionfirepro.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val CardShape = RoundedCornerShape(14.dp)

@Composable
fun FireCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(CardShape)
            .background(CardBackground)
            .border(1.dp, CardBorder, CardShape)
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "RESOLUTION",
            color = PureWhite,
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            lineHeight = 34.sp
        )
        Text(
            text = "FIRE",
            color = FireRed,
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            lineHeight = 40.sp
        )
        Text(
            text = "PRO",
            color = SoftGreen,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            lineHeight = 26.sp
        )
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = PureWhite,
        fontSize = 28.sp,
        fontWeight = FontWeight.Black,
        fontStyle = FontStyle.Italic,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun BigActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = CardBackground,
    borderColor: Color = PureWhite,
    textColor: Color = PureWhite,
    glow: Boolean = true
) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .then(
                if (glow) Modifier.shadow(12.dp, shape, ambientColor = borderColor, spotColor = borderColor)
                else Modifier
            )
            .clip(shape)
            .background(background)
            .border(1.5.dp, borderColor, shape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BottomBar(
    selectedHome: Boolean,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(CardBackground)
            .border(1.dp, CardBorder, RoundedCornerShape(36.dp))
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomIcon(
            selected = selectedHome,
            onClick = onHomeClick,
            content = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Início",
                    tint = if (selectedHome) PureWhite else SecondaryGray,
                    modifier = Modifier.size(28.dp)
                )
            }
        )
        BottomIcon(
            selected = !selectedHome,
            onClick = onSettingsClick,
            content = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Configurações",
                    tint = if (!selectedHome) PureWhite else SecondaryGray,
                    modifier = Modifier.size(28.dp)
                )
            }
        )
    }
}

@Composable
private fun BottomIcon(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val size: Dp = 56.dp
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (selected) Modifier.shadow(
                    16.dp,
                    CircleShape,
                    ambientColor = PureWhite,
                    spotColor = PureWhite
                ) else Modifier
            )
            .clip(CircleShape)
            .background(if (selected) CardBackground else Color.Transparent)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) PureWhite else Color.Transparent,
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun SpacerH(height: Dp) {
    Spacer(modifier = Modifier.height(height))
}
