package com.example.adrv.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.adrv.R
import com.example.adrv.data.AbonoStorage
import com.example.adrv.data.BarcodeAnalyzer
import com.example.adrv.data.PremiumManager
import com.example.adrv.model.AbonoData
import com.example.adrv.model.CardSkin
import com.example.adrv.ui.components.BarcodeImage
import com.example.adrv.ui.components.PremiumBadge
import com.example.adrv.ui.components.PremiumUnlockDialog
import com.example.adrv.ui.components.SkinSelectorSheet
import com.example.adrv.ui.components.bounceClick
import com.example.adrv.ui.theme.GoldAccent
import com.example.adrv.ui.theme.RayoRed
import java.io.File
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AbonoScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember { AbonoStorage(context) }
    val premiumManager = remember { PremiumManager.getInstance(context) }
    var isPremium by remember { mutableStateOf(premiumManager.isPremium()) }

    var allAbonos by remember { mutableStateOf(storage.loadAllAbonos()) }
    var selectedAbonoIndex by remember { mutableIntStateOf(0) }

    val currentAbono = allAbonos.getOrElse(selectedAbonoIndex) { allAbonos.firstOrNull() ?: AbonoData() }

    var showEditDialog by remember { mutableStateOf(false) }
    var showFullScreenAbono by remember { mutableStateOf(false) }
    var showSourceSelector by remember { mutableStateOf(false) }
    var showCameraScanner by remember { mutableStateOf(false) }
    var showSkinSheet by remember { mutableStateOf(false) }
    var showPremiumDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Apertura automática a pantalla completa si viene del acceso directo "Abono Torno" (Exclusivo PRO ⚡)
    LaunchedEffect(Unit) {
        if (com.example.adrv.NotificationNavigator.pendingOpenTorno) {
            com.example.adrv.NotificationNavigator.pendingOpenTorno = false
            if (isPremium) {
                if (currentAbono.barcodeNumber.isNotBlank()) {
                    showFullScreenAbono = true
                }
            } else {
                showPremiumDialog = true
            }
        }
    }

    fun updateCurrentAbono(newData: AbonoData) {
        val mutable = allAbonos.toMutableList()
        val idx = mutable.indexOfFirst { it.id == newData.id }
        if (idx >= 0) {
            mutable[idx] = newData
        } else {
            mutable.add(newData)
        }
        allAbonos = mutable
        storage.saveAllAbonos(mutable)
    }

    fun processImageUri(uri: Uri) {
        val path = storage.savePhotoFromUri(uri, isFront = true, abonoId = currentAbono.id)
        if (path != null) {
            val updated = currentAbono.copy(frontPhotoPath = path)
            updateCurrentAbono(updated)
            Toast.makeText(context, "¡Escaneando abono...", Toast.LENGTH_SHORT).show()

            BarcodeAnalyzer.analyzeImage(
                context = context,
                imageUri = uri,
                currentData = updated,
                onResult = { newData ->
                    updateCurrentAbono(newData)
                    Toast.makeText(context, "¡Datos completados con éxito!", Toast.LENGTH_LONG).show()
                },
                onFailure = {
                    Toast.makeText(context, "Error al escanear. Rellena los datos a mano.", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { processImageUri(it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCameraScanner = true
        } else {
            Toast.makeText(context, "Se necesita permiso de cámara para escanear el abono", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // --- SELECTOR MULTI-ABONO CHIPS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            allAbonos.forEachIndexed { idx, abono ->
                val isSelected = idx == selectedAbonoIndex
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedAbonoIndex = idx },
                    label = {
                        Text(
                            text = abono.alias.ifBlank { "Abono ${idx + 1}" },
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RayoRed,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(50.dp)
                )
            }

            // Botón para añadir otro carnet
            Surface(
                modifier = Modifier.bounceClick {
                    if (allAbonos.size >= 1 && !isPremium) {
                        showPremiumDialog = true
                    } else {
                        val newAbono = AbonoData(
                            id = UUID.randomUUID().toString(),
                            alias = "Abono ${allAbonos.size + 1}"
                        )
                        val mutable = allAbonos.toMutableList()
                        mutable.add(newAbono)
                        allAbonos = mutable
                        storage.saveAllAbonos(mutable)
                        selectedAbonoIndex = mutable.size - 1
                        showSourceSelector = true
                    }
                },
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = RayoRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (!isPremium && allAbonos.size >= 1) "+ Carnet (Pro ⚡)" else "+ Añadir carnet",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!currentAbono.isConfigured) {
            AbonoEmptyState(
                onScanClick = { showSourceSelector = true }
            )
        } else {
            // TARJETA DEL ABONO (ALTA Y CENTRADA EN PANTALLA)
            AnimatedContent(
                targetState = currentAbono,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "CardSwitchTransition"
            ) { abonoToDisplay ->
                OfficialPhysicalCardPass2D(
                    data = abonoToDisplay,
                    onClick = { showFullScreenAbono = true }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // BARRA DE ACCIONES ELEGANTE Y ESTILIZADA DEBAJO DEL CARNET
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Selector de Diseños / Skins (Permite a TODOS abrir la vista previa)
                    TextButton(
                        onClick = { showSkinSheet = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = if (isPremium) GoldAccent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Diseños",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // 2. Escanear / Repetir Foto
                    TextButton(
                        onClick = { showSourceSelector = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = RayoRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Escanear",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // 3. Editar Datos
                    TextButton(
                        onClick = { showEditDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Editar",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // 4. Eliminar Carnet (si hay más de 1 carnet)
                    if (allAbonos.size > 1) {
                        IconButton(
                            onClick = { showDeleteConfirmDialog = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar Carnet",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSourceSelector) {
        ModalBottomSheet(onDismissRequest = { showSourceSelector = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("¿Cómo quieres subir tu abono?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                showSourceSelector = false
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                    showCameraScanner = true
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Cámara", tint = RayoRed, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Usar Cámara", fontWeight = FontWeight.Medium)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                showSourceSelector = false
                                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Galería", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Abrir Galería", fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showCameraScanner) {
        CameraScannerDialog(
            onImageCaptured = { uri ->
                showCameraScanner = false
                processImageUri(uri)
            },
            onDismiss = { showCameraScanner = false }
        )
    }

    if (showFullScreenAbono) {
        FullScreenAbonoDialog(
            data = currentAbono,
            onDismiss = { showFullScreenAbono = false }
        )
    }

    if (showSkinSheet) {
        SkinSelectorSheet(
            sampleAbono = currentAbono,
            currentSkinId = currentAbono.skinId,
            isUserPremium = isPremium,
            onSkinSelected = { selectedSkin ->
                val updated = currentAbono.copy(skinId = selectedSkin.id)
                updateCurrentAbono(updated)
                showSkinSheet = false
            },
            onPromptPremium = {
                showSkinSheet = false
                showPremiumDialog = true
            },
            onDismiss = { showSkinSheet = false }
        )
    }

    if (showPremiumDialog) {
        PremiumUnlockDialog(
            premiumManager = premiumManager,
            onDismiss = {
                showPremiumDialog = false
                isPremium = premiumManager.isPremium()
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("¿Eliminar este carnet?", fontWeight = FontWeight.Bold) },
            text = { Text("Se eliminarán los datos de '${currentAbono.alias}'. Podrás volver a crearlo escaneando tu tarjeta.") },
            confirmButton = {
                Button(
                    onClick = {
                        val mutable = allAbonos.toMutableList()
                        mutable.removeAt(selectedAbonoIndex)
                        allAbonos = mutable
                        storage.saveAllAbonos(mutable)
                        selectedAbonoIndex = 0.coerceAtMost(mutable.size - 1)
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showEditDialog) {
        EditAbonoDialog(
            data = currentAbono,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                updateCurrentAbono(updated)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun AbonoEmptyState(onScanClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.60f),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CreditCard,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tu Pase 2D no está listo",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pulsa el botón de abajo y encuadra la foto delantera de tu carnet. La app extraerá tus datos al instante.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onScanClick,
                colors = ButtonDefaults.buttonColors(containerColor = RayoRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(50.dp)
                    .bounceClick {}
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear Abono", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun OfficialPhysicalCardPass2D(data: AbonoData, onClick: () -> Unit = {}) {
    if (data.barcodeNumber.isBlank()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.60f)
                .clickable { onClick() },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Cargando Pase...", color = Color.Gray)
            }
        }
        return
    }

    var isPressed by remember { mutableStateOf(false) }
    var touchX by remember { mutableFloatStateOf(0.5f) }
    var touchY by remember { mutableFloatStateOf(0.5f) }

    val rotationX by animateFloatAsState(
        targetValue = if (isPressed) (touchY - 0.5f) * -25f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "rotX"
    )
    val rotationY by animateFloatAsState(
        targetValue = if (isPressed) (touchX - 0.5f) * 25f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "rotY"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )
    val glareAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.6f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "glare"
    )

    val cardBg = when (data.skinId) {
        CardSkin.NEGRA_FRANJA.id -> Color(0xFF121316)
        else -> Color(0xFFE5E7EB)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.60f)
            .graphicsLayer {
                this.rotationX = rotationX
                this.rotationY = rotationY
                this.scaleX = scale
                this.scaleY = scale
                this.cameraDistance = 16f * density
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    isPressed = true
                    var moved = false
                    val width = size.width.toFloat()
                    val height = size.height.toFloat()

                    touchX = (down.position.x / width).coerceIn(0f, 1f)
                    touchY = (down.position.y / height).coerceIn(0f, 1f)

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.first()
                        if (change.positionChange().getDistance() > 3f) moved = true

                        touchX = (change.position.x / width).coerceIn(0f, 1f)
                        touchY = (change.position.y / height).coerceIn(0f, 1f)

                    } while (event.changes.any { it.pressed })

                    isPressed = false
                    if (!moved) {
                        onClick()
                    }
                }
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CardSkinLayout(data = data)

            if (glareAlpha > 0f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gradientX = touchX * size.width
                    val gradientY = touchY * size.height

                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = glareAlpha), Color.Transparent),
                            center = Offset(gradientX, gradientY),
                            radius = size.width * 0.9f
                        )
                    )
                }
            }
        }
    }
}

// MOTOR DE PLANTILLAS DINÁMICAS Y DESGRANADAS (FONDO, LOGO, DATOS Y TEMPORADA)
@Composable
fun CardSkinLayout(
    data: AbonoData,
    showUserData: Boolean = true
) {
    val context = LocalContext.current

    val drawableName = when (data.skinId) {
        CardSkin.NEGRA_FRANJA.id -> "abono_negra_franja_bg"
        CardSkin.FRANJA_ROJA.id -> "abono_franja_roja_bg"
        CardSkin.ESTRASBURGO_BUKANEROS.id -> "abono_estrasburgo_bukaneros_bg"
        CardSkin.CENTENARIO.id -> "abono_centenario_bg"
        CardSkin.GRADA.id -> "abono_grada_bg"
        else -> "abono_official_bg"
    }

    val imageResId = remember(context, drawableName) {
        context.resources.getIdentifier(drawableName, "drawable", context.packageName)
    }

    val logoResId = remember(context) {
        context.resources.getIdentifier("logo_abono_2627", "drawable", context.packageName)
    }

    val isDarkText = when (data.skinId) {
        CardSkin.NEGRA_FRANJA.id, CardSkin.ESTRASBURGO_BUKANEROS.id, CardSkin.GRADA.id -> false
        else -> true
    }

    val textColor = if (isDarkText) Color.Black else Color.White

    Box(modifier = Modifier.fillMaxSize()) {
        // Capa 1: Imagen de Fondo de Plantilla
        if (imageResId != 0) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            if (!isDarkText) {
                com.example.adrv.ui.components.RayoFranjaBackground(modifier = Modifier.fillMaxSize())
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Capa 2: Logotipo Superior Ampliado + Titular Oficial
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (logoResId != 0) {
                    Image(
                        painter = painterResource(id = logoResId),
                        contentDescription = "Logo 26/27",
                        modifier = Modifier.height(72.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(text = "26", fontWeight = FontWeight.Black, fontSize = 42.sp, color = if (isDarkText) Color(0xFF1E293B) else Color.White)
                        Text(text = "⚡", fontSize = 42.sp, color = RayoRed)
                        Text(text = "27", fontWeight = FontWeight.Black, fontSize = 42.sp, color = if (isDarkText) Color(0xFF1E293B) else Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "ABONO RAYO VALLECANO DE MADRID",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = if (isDarkText) Color(0xFF8C6D27) else Color.LightGray
                )
            }

            // Capa 3: Datos del Abonado (Ocultos en vista previa si showUserData == false)
            if (showUserData) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    Text(text = "ABONADO Nº : ${data.abonadoNo.ifBlank { "----" }}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = textColor)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = data.nombre.uppercase().ifBlank { "NOMBRE" }, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = textColor)
                    Text(text = data.apellidos.uppercase().ifBlank { "APELLIDOS" }, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = textColor)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(text = "PUERTAS : ${data.puertas.ifBlank { "--" }}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Text(text = data.grada.uppercase().ifBlank { "SECTOR" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "FILA: ${data.fila.ifBlank { "-" }}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                        Text(text = "ASIENTO: ${data.asiento.ifBlank { "-" }}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = data.categoria.uppercase().ifBlank { "ADULTO" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                        Text(text = data.codigoSocio.uppercase().ifBlank { "------" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Capa 4: Banda Roja de Temporada (Generada por código dinámicamente en TODAS las skins)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RayoRed)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = data.temporada.uppercase().ifBlank { "TEMPORADA 2026/2027" },
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }

            // Capa 5: Código de Barras (100% INTACTO PARA TORNOS)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BarcodeImage(
                    text = data.barcodeNumber,
                    format = data.barcodeFormat,
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(80.dp)
                )
            }
        }
    }
}

@Composable
fun CameraScannerDialog(onImageCaptured: (Uri) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        } catch (exc: Exception) {
                            Log.e("Camera", "Error al iniciar la cámara", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val cardHeight = canvasHeight * 0.65f
                val cardWidth = cardHeight * 0.63f
                val left = (canvasWidth - cardWidth) / 2
                val top = (canvasHeight - cardHeight) / 3

                val path = Path().apply {
                    addRect(Rect(0f, 0f, canvasWidth, canvasHeight))
                    addRoundRect(
                        RoundRect(
                            rect = Rect(left, top, left + cardWidth, top + cardHeight),
                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                        )
                    )
                    fillType = PathFillType.EvenOdd
                }

                drawPath(path, Color.Black.copy(alpha = 0.75f))
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(cardWidth, cardHeight),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            IconButton(onClick = onDismiss, modifier = Modifier.padding(32.dp).align(Alignment.TopStart)) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(32.dp))
            }

            Text(
                text = "Encuadra la parte frontal del abono\ndentro del marco",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(top = 220.dp)
            )

            Button(
                onClick = {
                    val photoFile = File.createTempFile("abono_scan", ".jpg", context.cacheDir)
                    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                    imageCapture.takePicture(
                        outputOptions,
                        executor,
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                val savedUri = Uri.fromFile(photoFile)
                                ContextCompat.getMainExecutor(context).execute {
                                    onImageCaptured(savedUri)
                                }
                            }
                            override fun onError(exc: ImageCaptureException) {
                                Log.e("Camera", "Error al guardar foto: ${exc.message}", exc)
                            }
                        }
                    )
                },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp).size(80.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = RayoRed)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Hacer Foto", tint = Color.White, modifier = Modifier.size(36.dp))
            }
        }
    }
}

@Composable
fun EditAbonoDialog(
    data: AbonoData,
    onDismiss: () -> Unit,
    onSave: (AbonoData) -> Unit
) {
    var alias by remember { mutableStateOf(data.alias) }
    var abonadoNo by remember { mutableStateOf(data.abonadoNo) }
    var nombre by remember { mutableStateOf(data.nombre) }
    var apellidos by remember { mutableStateOf(data.apellidos) }
    var puertas by remember { mutableStateOf(data.puertas) }
    var grada by remember { mutableStateOf(data.grada) }
    var fila by remember { mutableStateOf(data.fila) }
    var asiento by remember { mutableStateOf(data.asiento) }
    var categoria by remember { mutableStateOf(data.categoria) }
    var codigoSocio by remember { mutableStateOf(data.codigoSocio) }
    var temporada by remember { mutableStateOf(data.temporada) }
    var barcodeNumber by remember { mutableStateOf(data.barcodeNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Editar Datos del Abono", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = alias, onValueChange = { alias = it }, label = { Text("Nombre / Alias del Carnet") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = abonadoNo, onValueChange = { abonadoNo = it }, label = { Text("Abonado Nº") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = apellidos, onValueChange = { apellidos = it }, label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = puertas, onValueChange = { puertas = it }, label = { Text("Puertas") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = grada, onValueChange = { grada = it }, label = { Text("Grada") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = fila, onValueChange = { fila = it }, label = { Text("Fila") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = asiento, onValueChange = { asiento = it }, label = { Text("Asiento") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoría") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = codigoSocio, onValueChange = { codigoSocio = it }, label = { Text("Código Socio") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = temporada, onValueChange = { temporada = it }, label = { Text("Temporada") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = barcodeNumber, onValueChange = { barcodeNumber = it }, label = { Text("Número de Código de Barras") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        data.copy(
                            alias = alias,
                            abonadoNo = abonadoNo, nombre = nombre, apellidos = apellidos,
                            puertas = puertas, grada = grada, fila = fila, asiento = asiento,
                            categoria = categoria, codigoSocio = codigoSocio, temporada = temporada,
                            barcodeNumber = barcodeNumber
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = RayoRed)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun StaticPhysicalCardPass2D(
    data: AbonoData,
    showUserData: Boolean = true,
    onClick: () -> Unit = {}
) {
    val cardBg = when (data.skinId) {
        CardSkin.NEGRA_FRANJA.id -> Color(0xFF121316)
        else -> Color(0xFFE5E7EB)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.60f)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CardSkinLayout(data = data, showUserData = showUserData)
        }
    }
}

@Composable
fun FullScreenAbonoDialog(data: AbonoData, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity

    DisposableEffect(Unit) {
        val window = activity?.window
        val originalBrightness = window?.attributes?.screenBrightness
        window?.attributes = window?.attributes?.apply {
            screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
        }
        onDispose {
            window?.attributes = window?.attributes?.apply {
                screenBrightness = originalBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.90f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                StaticPhysicalCardPass2D(data = data, onClick = onDismiss)
            }
        }
    }
}