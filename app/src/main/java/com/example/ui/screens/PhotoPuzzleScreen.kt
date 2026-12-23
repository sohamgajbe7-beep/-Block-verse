package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.PlayerProfile
import com.example.engine.PhotoPuzzleEngine
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockverseTopBar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.SolarYellow
import kotlinx.coroutines.delay

@Composable
fun PhotoPuzzleScreen(
    profile: PlayerProfile,
    onBack: () -> Unit,
    onSolved: (Int, Int) -> Unit,
    onClickSfx: () -> Unit
) {
    val context = LocalContext.current
    var gridSize by remember { mutableIntStateOf(3) }
    var selectedPreset by remember { mutableIntStateOf(0) } // 0=cosmic, 1=crystal, 2=custom
    var customUri by remember { mutableStateOf<Uri?>(null) }
    var showPreview by remember { mutableStateOf(false) }
    var tiles by remember { mutableStateOf(PhotoPuzzleEngine.createShuffledOrder(3)) }
    var selectedSlot by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var seconds by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    var rewardGiven by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            customUri = uri
            selectedPreset = 2
            tiles = PhotoPuzzleEngine.createShuffledOrder(gridSize)
            selectedSlot = null
            moves = 0
            seconds = 0
            solved = false
            rewardGiven = false
        }
    }

    val sourceBitmap: Bitmap? = remember(selectedPreset, customUri) {
        val raw = runCatching {
            when (selectedPreset) {
                2 -> customUri?.let { u ->
                    context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it) }
                }
                1 -> BitmapFactory.decodeResource(context.resources, R.drawable.img_puzzle_candy)
                else -> BitmapFactory.decodeResource(context.resources, R.drawable.img_puzzle_cosmic)
            }
        }.getOrNull() ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_puzzle_cosmic)
        raw?.let { centerSquareCrop(it, 600) }
    }

    val sliceBitmaps: List<ImageBitmap> = remember(sourceBitmap, gridSize) {
        if (sourceBitmap == null) return@remember emptyList()
        val cellW = sourceBitmap.width / gridSize
        val cellH = sourceBitmap.height / gridSize
        buildList {
            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    add(Bitmap.createBitmap(sourceBitmap, c * cellW, r * cellH, cellW, cellH).asImageBitmap())
                }
            }
        }
    }

    LaunchedEffect(solved, gridSize, selectedPreset) {
        while (!solved) {
            delay(1000)
            seconds++
        }
    }

    fun reset(newSize: Int = gridSize) {
        onClickSfx()
        gridSize = newSize
        tiles = PhotoPuzzleEngine.createShuffledOrder(newSize)
        selectedSlot = null
        moves = 0
        seconds = 0
        solved = false
        rewardGiven = false
    }

    AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 520.dp)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BlockverseTopBar(
                title = "Photo Puzzle",
                onBack = onBack,
                coins = profile.coins
            )

            // Local privacy note & upload button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("photo_upload_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Photo", style = MaterialTheme.typography.labelLarge)
                }
                FilterChip(
                    selected = selectedPreset == 0,
                    onClick = { selectedPreset = 0; reset() },
                    label = { Text("Cosmic") },
                    modifier = Modifier.height(48.dp)
                )
                FilterChip(
                    selected = selectedPreset == 1,
                    onClick = { selectedPreset = 1; reset() },
                    label = { Text("Crystal") },
                    modifier = Modifier.height(48.dp)
                )
            }

            // Difficulty selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(3, 4, 5, 6).forEach { sz ->
                    FilterChip(
                        selected = gridSize == sz,
                        onClick = { reset(sz) },
                        label = { Text("${sz}×${sz}") },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("photo_size_$sz")
                    )
                }
            }

            // Stats Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Moves: $moves", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                Text("Time: ${seconds}s", style = MaterialTheme.typography.labelLarge, color = SolarYellow)
                Text(
                    "Aligned: ${PhotoPuzzleEngine.correctCount(tiles)}/${tiles.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPulse
                )
            }

            // Main Interactive Tile Grid
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val side = minOf(maxWidth, maxHeight)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(side)
                        .border(2.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                ) {
                    if (showPreview && sourceBitmap != null) {
                        Image(
                            bitmap = sourceBitmap.asImageBitmap(),
                            contentDescription = "Full photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(6.dp).clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(5.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (r in 0 until gridSize) {
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    for (c in 0 until gridSize) {
                                        val slot = r * gridSize + c
                                        val tileId = tiles.getOrElse(slot) { 0 }
                                        val isSelected = selectedSlot == slot
                                        val isRightSpot = tileId == slot
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .border(
                                                    width = if (isSelected) 3.dp else if (isRightSpot) 1.5.dp else 0.5.dp,
                                                    color = if (isSelected) SolarYellow else if (isRightSpot) EmeraldPulse else Color.White.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .clickable {
                                                    if (solved) return@clickable
                                                    onClickSfx()
                                                    val prev = selectedSlot
                                                    if (prev == null) {
                                                        selectedSlot = slot
                                                    } else if (prev == slot) {
                                                        selectedSlot = null
                                                    } else {
                                                        val next = PhotoPuzzleEngine.swap(tiles, prev, slot)
                                                        tiles = next
                                                        moves++
                                                        selectedSlot = null
                                                        if (PhotoPuzzleEngine.isSolved(next)) {
                                                            solved = true
                                                            if (!rewardGiven) {
                                                                rewardGiven = true
                                                                onSolved(gridSize, seconds)
                                                            }
                                                        }
                                                    }
                                                }
                                        ) {
                                            sliceBitmaps.getOrNull(tileId)?.let { bmp ->
                                                Image(
                                                    bitmap = bmp,
                                                    contentDescription = "Puzzle tile ${slot + 1}",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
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

            // Bottom Actions & Privacy Indicator
            Text(
                text = "Tap two tiles to swap them · Photos stay 100% local on device",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showPreview = !showPreview },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("photo_preview_button")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showPreview) "Hide Preview" else "Preview")
                }
                Button(
                    onClick = { reset() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("photo_shuffle_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reshuffle")
                }
            }
        }

        if (solved) {
            Dialog(onDismissRequest = { solved = false }) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF0C1635),
                    modifier = Modifier.border(2.dp, EmeraldPulse, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(54.dp))
                        Text("PHOTO SOLVED!", style = MaterialTheme.typography.headlineMedium, color = EmeraldPulse)
                        Text("Finished ${gridSize}×${gridSize} in $moves moves (${seconds}s)", color = Color.White)
                        Text("+${60 + gridSize * 20} Coins Earned", style = MaterialTheme.typography.titleMedium, color = SolarYellow)
                        Button(
                            onClick = { reset() },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Play Again", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

private fun centerSquareCrop(src: Bitmap, targetSize: Int): Bitmap {
    val size = minOf(src.width, src.height)
    val x = (src.width - size) / 2
    val y = (src.height - size) / 2
    val sq = Bitmap.createBitmap(src, x, y, size, size)
    return Bitmap.createScaledBitmap(sq, targetSize, targetSize, true)
}
