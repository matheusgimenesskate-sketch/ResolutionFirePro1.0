package com.resolutionfirepro.app.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.resolutionfirepro.app.GameConfig

@Composable
fun HomeScreen(
    games: List<GameConfig>,
    shizukuActive: Boolean,
    usagePermission: Boolean,
    overlayPermission: Boolean,
    onShizukuClick: () -> Unit,
    onUsagePermissionClick: () -> Unit,
    onOverlayPermissionClick: () -> Unit,
    onAddAppClick: () -> Unit,
    onGameToggle: (GameConfig, Boolean) -> Unit,
    onGameSettingsClick: (GameConfig) -> Unit,
    onGameRemove: (GameConfig) -> Unit,
    onResetAllClick: () -> Unit,
    onHomeTabClick: () -> Unit,
    onSettingsTabClick: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        AppLogo()

        Spacer(Modifier.height(24.dp))

        BigActionButton(
            text = if (shizukuActive) "Shizuku ativado ✓" else "Ativar Shizuku",
            onClick = onShizukuClick,
            background = if (shizukuActive) Color(0xFF0B3D1F) else CardBackground,
            borderColor = if (shizukuActive) SuccessGreen else PureWhite,
            textColor = if (shizukuActive) SuccessGreen else PureWhite
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PermissionChip(
                label = "Uso de apps",
                granted = usagePermission,
                onClick = onUsagePermissionClick,
                modifier = Modifier.weight(1f)
            )
            PermissionChip(
                label = "Sobrepor tela",
                granted = overlayPermission,
                onClick = onOverlayPermissionClick,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        BigActionButton(
            text = "adicionar\nAPP",
            onClick = onAddAppClick,
            background = CardBackground,
            borderColor = CardBorder,
            textColor = PureWhite,
            glow = false,
            modifier = Modifier.fillMaxWidth(0.5f)
        )

        Spacer(Modifier.height(16.dp))

        FireCard(modifier = Modifier.fillMaxWidth()) {
            if (games.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum aplicativo adicionado",
                        color = SecondaryGray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    games.chunked(2).forEach { rowGames ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowGames.forEach { game ->
                                GameCard(
                                    game = game,
                                    context = context,
                                    onToggle = { enabled -> onGameToggle(game, enabled) },
                                    onSettingsClick = { onGameSettingsClick(game) },
                                    onRemove = { onGameRemove(game) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowGames.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        BigActionButton(
            text = "RESETAR TUDO",
            onClick = onResetAllClick,
            background = CardBackground,
            borderColor = FireRed,
            textColor = FireRed
        )

        Spacer(Modifier.height(24.dp))

        BottomBar(
            selectedHome = true,
            onHomeClick = onHomeTabClick,
            onSettingsClick = onSettingsTabClick
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PermissionChip(
    label: String,
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(CardBackground)
            .border(1.dp, if (granted) SuccessGreen else CardBorder, shape)
            .combinedClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (granted) "$label ✓" else label,
            color = if (granted) SuccessGreen else SecondaryGray,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GameCard(
    game: GameConfig,
    context: Context,
    onToggle: (Boolean) -> Unit,
    onSettingsClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val icon = remember(game.packageName) { loadAppIcon(context, game.packageName) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(CardBackground)
            .border(1.dp, CardBorder, shape)
            .combinedClickable(
                onClick = { onToggle(!game.enabled) },
                onLongClick = { onRemove() }
            )
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1E1E)),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    androidx.compose.foundation.Image(
                        bitmap = icon.asImageBitmap(),
                        contentDescription = game.appName,
                        modifier = Modifier.size(40.dp)
                    )
                } else {
                    Text(
                        text = game.appName.take(1).uppercase(),
                        color = FireRed,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = game.appName,
                color = PureWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "${game.width}x${game.height}",
                color = FireRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Switch(
                checked = game.enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = FireRed,
                    uncheckedThumbColor = SecondaryGray,
                    uncheckedTrackColor = CardBorder
                ),
                modifier = Modifier.height(28.dp)
            )
        }

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Configurações do jogo",
                tint = SecondaryGray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun loadAppIcon(context: Context, packageName: String): Drawable? {
    return try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (_: PackageManager.NameNotFoundException) {
        null
    }
}
