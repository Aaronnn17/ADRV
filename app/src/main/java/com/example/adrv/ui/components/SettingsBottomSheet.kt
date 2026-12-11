package com.example.adrv.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.adrv.BuildConfig
import com.example.adrv.data.AppUpdateInfo
import com.example.adrv.data.AppUpdateManager
import com.example.adrv.data.PremiumManager
import com.example.adrv.ui.theme.GoldAccent
import com.example.adrv.ui.theme.RayoRed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("adrv_prefs", Context.MODE_PRIVATE) }
    val premiumManager = remember { PremiumManager.getInstance(context) }

    var notificationsEnabled by remember { mutableStateOf(prefs.getBoolean("notifications_enabled", true)) }
    var notifyMatches by remember { mutableStateOf(prefs.getBoolean("notify_matches", true)) }
    var notifyNews by remember { mutableStateOf(prefs.getBoolean("notify_news", true)) }
    var allowedSources by remember { mutableStateOf(prefs.getStringSet("notify_sources", emptySet()) ?: emptySet()) }

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateInfoToDisplay by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var showPremiumDialog by remember { mutableStateOf(false) }
    var isPremiumActive by remember { mutableStateOf(premiumManager.isPremium()) }

    val availableSources = listOf("Unión Rayo", "Oficial", "Matagigantes", "Bukaneros")

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // --- CABECERA ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(RayoRed.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = RayoRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Ajustes",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Personaliza tu experiencia ADRV",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // --- TARJETA 0: ESTADO PREMIUM ⚡ ---
            SettingsSectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick { showPremiumDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RayoRed.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.adrv.R.drawable.logo_adrv),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Suscripción ADRV Premium ⚡",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isPremiumActive) "Socio Premium Activo" else "Desbloquea ventajas exclusivas",
                                fontSize = 12.sp,
                                color = if (isPremiumActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isPremiumActive) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    if (isPremiumActive) {
                        PremiumBadge()
                    } else {
                        Surface(
                            color = RayoRed,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = "Ver ventajas",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // --- TARJETA 1: APARIENCIA (MODO OSCURO & MODO AMOLED PRO) ---
            SettingsSectionCard {
                val themeController = com.example.adrv.LocalThemeController.current
                val iconRotation by animateFloatAsState(
                    targetValue = if (isDarkTheme) 0f else 180f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "themeIconRot"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick { onToggleTheme() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isDarkTheme) Color(0xFF6366F1).copy(alpha = 0.16f)
                                        else Color(0xFFF59E0B).copy(alpha = 0.16f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = if (isDarkTheme) Color(0xFF818CF8) else Color(0xFFF59E0B),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer { rotationZ = iconRotation }
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Modo Oscuro",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isDarkTheme) {
                                        if (themeController.isAmoledTheme && isPremiumActive) "Modo AMOLED (Negro Puro)" else "Tema oscuro estándar"
                                    } else "Tema claro activado",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        ElasticToggleSwitch(
                            checked = isDarkTheme,
                            onCheckedChange = { onToggleTheme() }
                        )
                    }

                    // Opción Exclusiva PRO: Modo AMOLED (Negros Puros)
                    AnimatedVisibility(
                        visible = isDarkTheme,
                        enter = fadeIn(tween(200)) + expandVertically(),
                        exit = fadeOut(tween(150)) + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (themeController.isAmoledTheme && isPremiumActive) Color.Black else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                                    )
                                    .jellyClick {
                                        if (!isPremiumActive) {
                                            showPremiumDialog = true
                                        } else {
                                            themeController.toggleAmoledTheme()
                                            Toast.makeText(
                                                context,
                                                if (!themeController.isAmoledTheme) "Modo AMOLED Negro Puro activado ⚡" else "Modo Oscuro Estándar activado",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Modo AMOLED (Negros Puros)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!isPremiumActive) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = GoldAccent.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(50.dp)
                                        ) {
                                            Text(
                                                text = "PRO ⚡",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = GoldAccent
                                            )
                                        }
                                    }
                                }

                                ElasticToggleSwitch(
                                    checked = themeController.isAmoledTheme && isPremiumActive,
                                    onCheckedChange = { checked ->
                                        if (!isPremiumActive) {
                                            showPremiumDialog = true
                                        } else {
                                            themeController.toggleAmoledTheme()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // --- TARJETA 1.5: ICONO DE LA APLICACIÓN (PRO ⚡) ---
            SettingsSectionCard {
                var isCustomIconEnabled by remember { mutableStateOf(com.example.adrv.data.AppIconManager.isCustomIconEnabled(context)) }
                var currentIconOption by remember { mutableStateOf(com.example.adrv.data.AppIconManager.getCurrentIcon(context)) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick {
                                if (!isPremiumActive) {
                                    showPremiumDialog = true
                                } else {
                                    isCustomIconEnabled = !isCustomIconEnabled
                                    com.example.adrv.data.AppIconManager.setCustomIconEnabled(context, isCustomIconEnabled)
                                    if (isCustomIconEnabled) {
                                        Toast.makeText(context, "Personalización de icono activada", Toast.LENGTH_SHORT).show()
                                    } else {
                                        currentIconOption = com.example.adrv.data.AppIconOption.DEFAULT
                                        Toast.makeText(context, "Icono restaurado al predeterminado", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RayoRed.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Icono de la App",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!isPremiumActive) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = GoldAccent.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(50.dp)
                                        ) {
                                            Text(
                                                text = "PRO ⚡",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = GoldAccent
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isCustomIconEnabled) "Lanzador personalizado activo" else "Icono oficial predeterminado",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        ElasticToggleSwitch(
                            checked = isCustomIconEnabled && isPremiumActive,
                            onCheckedChange = { checked ->
                                if (!isPremiumActive) {
                                    showPremiumDialog = true
                                } else {
                                    isCustomIconEnabled = checked
                                    com.example.adrv.data.AppIconManager.setCustomIconEnabled(context, checked)
                                    if (!checked) {
                                        currentIconOption = com.example.adrv.data.AppIconOption.DEFAULT
                                    }
                                }
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = isCustomIconEnabled && isPremiumActive,
                        enter = fadeIn(tween(200)) + expandVertically(),
                        exit = fadeOut(tween(150)) + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                            Text(
                                text = "Elige tu escudo histórico de la Franja:",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            com.example.adrv.data.AppIconOption.entries.forEach { option ->
                                val isSelected = option == currentIconOption
                                val drawableResId = remember(option.drawableName) {
                                    context.resources.getIdentifier(option.drawableName, "drawable", context.packageName)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) RayoRed.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                                        )
                                        .jellyClick {
                                            currentIconOption = option
                                            com.example.adrv.data.AppIconManager.setAppIcon(context, option)
                                            Toast.makeText(context, "Icono cambiado a '${option.title}'", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (drawableResId != 0) {
                                            androidx.compose.foundation.Image(
                                                painter = androidx.compose.ui.res.painterResource(id = drawableResId),
                                                contentDescription = null,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                        }
                                        Text(
                                            text = option.title,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = RayoRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- TARJETA 2: NOTIFICACIONES ---
            SettingsSectionCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick {
                                notificationsEnabled = !notificationsEnabled
                                prefs.edit().putBoolean("notifications_enabled", notificationsEnabled).apply()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (notificationsEnabled) RayoRed.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedBellIcon(
                                    enabled = notificationsEnabled,
                                    tint = if (notificationsEnabled) RayoRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Notificaciones Push",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (notificationsEnabled) "Alertas activas en segundo plano" else "Alertas silenciadas",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        ElasticToggleSwitch(
                            checked = notificationsEnabled,
                            onCheckedChange = {
                                notificationsEnabled = it
                                prefs.edit().putBoolean("notifications_enabled", it).apply()
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = notificationsEnabled,
                        enter = fadeIn(tween(200)) + expandVertically(),
                        exit = fadeOut(tween(150)) + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                            SettingsOptionRow(
                                icon = Icons.Default.CalendarMonth,
                                title = "Horarios y partidos",
                                subtitle = "Confirmaciones y cambios de fecha",
                                selected = notifyMatches,
                                onClick = {
                                    notifyMatches = !notifyMatches
                                    prefs.edit().putBoolean("notify_matches", notifyMatches).apply()
                                }
                            )

                            SettingsOptionRow(
                                icon = Icons.Default.Newspaper,
                                title = "Nuevas noticias",
                                subtitle = "Avisos de actualidad franjirroja",
                                selected = notifyNews,
                                onClick = {
                                    notifyNews = !notifyNews
                                    prefs.edit().putBoolean("notify_news", notifyNews).apply()
                                }
                            )

                            AnimatedVisibility(
                                visible = notifyNews,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (allowedSources.isEmpty()) {
                                            "Fuentes (Todas activas por defecto)"
                                        } else {
                                            "Fuentes seleccionadas (${allowedSources.size})"
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    availableSources.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            pair.forEach { source ->
                                                val isChecked = allowedSources.contains(source)
                                                val chipBg by animateColorAsState(
                                                    targetValue = if (isChecked) RayoRed else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                    label = "srcBg_$source"
                                                )
                                                val chipTextColor = if (isChecked) Color.White else MaterialTheme.colorScheme.onSurface

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(chipBg)
                                                        .jellyClick {
                                                            val newSet = allowedSources.toMutableSet()
                                                            if (isChecked) newSet.remove(source) else newSet.add(source)
                                                            allowedSources = newSet
                                                            prefs.edit().putStringSet("notify_sources", newSet).apply()
                                                        }
                                                        .padding(vertical = 9.dp, horizontal = 10.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = source,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = chipTextColor,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- TARJETA 3: ACTUALIZACIÓN DE LA APP ---
            SettingsSectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick {
                            if (!isCheckingUpdate) {
                                scope.launch {
                                    isCheckingUpdate = true
                                    val update = AppUpdateManager.checkForUpdates()
                                    isCheckingUpdate = false
                                    if (update.isUpdateAvailable) {
                                        updateInfoToDisplay = update
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "¡Estás en la última versión de ADRV (v${BuildConfig.VERSION_NAME})!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RayoRed.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = RayoRed,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = null,
                                    tint = RayoRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Buscar actualizaciones",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Versión instalada: v${BuildConfig.VERSION_NAME}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = RayoRed.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = if (isCheckingUpdate) "Buscando..." else "Comprobar",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RayoRed
                        )
                    }
                }
            }
        }
    }

    if (showPremiumDialog) {
        PremiumUnlockDialog(
            premiumManager = premiumManager,
            onDismiss = {
                showPremiumDialog = false
                isPremiumActive = premiumManager.isPremium()
            }
        )
    }

    updateInfoToDisplay?.let { info ->
        AppUpdateDialog(
            updateInfo = info,
            onDismiss = { updateInfoToDisplay = null }
        )
    }
}

@Composable
private fun SettingsSectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingsOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val checkBg by animateColorAsState(
        targetValue = if (selected) RayoRed else Color.Transparent,
        label = "optCheckBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) RayoRed else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        label = "optBorder"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
            .jellyClick { onClick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) RayoRed else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(checkBg)
                .border(1.5.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ElasticToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) RayoRed else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        animationSpec = tween(220),
        label = "trackColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = 420f
        ),
        label = "thumbOffset"
    )

    Box(
        modifier = Modifier
            .width(50.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .jellyClick { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}