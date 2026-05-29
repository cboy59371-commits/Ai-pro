package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProjectEntity
import com.example.data.SubtitleItem
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(viewModel: ProjectViewModel) {
    val context = LocalContext.current
    val history by viewModel.projectHistory.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.tertiary
                                        )
                                    )
                                )
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "AI Pro",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "STUDIO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.saveCurrentProject() },
                        modifier = Modifier.testTag("save_project_header")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = "Save project to local Room history",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = viewModel.selectedTab == 0,
                    onClick = { viewModel.selectedTab = 0 },
                    icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Photo Studio Tab") },
                    label = { Text("Photo Studio", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_photo_studio")
                )
                NavigationBarItem(
                    selected = viewModel.selectedTab == 1,
                    onClick = { viewModel.selectedTab = 1 },
                    icon = { Icon(Icons.Default.MovieFilter, contentDescription = "Video Studio Tab") },
                    label = { Text("Video Studio", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_video_studio")
                )
                NavigationBarItem(
                    selected = viewModel.selectedTab == 2,
                    onClick = { viewModel.selectedTab = 2 },
                    icon = { Icon(Icons.Default.Mic, contentDescription = "Voice Enhancer Tab") },
                    label = { Text("Voice Booth", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.tertiary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_voice_booth")
                )
                NavigationBarItem(
                    selected = viewModel.selectedTab == 3,
                    onClick = { viewModel.selectedTab = 3 },
                    icon = { Icon(Icons.Default.History, contentDescription = "Creations History Tab") },
                    label = { Text("Gallery", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onSurface,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.testTag("tab_history")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main views with smooth animated fade in
            AnimatedContent(
                targetState = viewModel.selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) togetherWith
                    fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                },
                label = "TabTransitions"
            ) { tab ->
                when (tab) {
                    0 -> PhotoStudioScreen(viewModel)
                    1 -> VideoStudioScreen(viewModel)
                    2 -> VoiceBoothScreen(viewModel)
                    3 -> GalleriesScreen(viewModel, history)
                }
            }

            // Notification Overlay banner
            viewModel.notificationMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// ================= PHOTO STUDIO SCREEN =================

@Composable
fun PhotoStudioScreen(viewModel: ProjectViewModel) {
    var promptIn by remember { mutableStateOf(viewModel.photoPromptText) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Canvas Preview
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Background Checkerboard drawing if background is removed
                if (viewModel.isBackgroundRemoved) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                val sizePx = 20.dp.toPx()
                                var y = 0f
                                while (y < size.height) {
                                    var x = (y / sizePx).toInt() % 2 * sizePx
                                    while (x < size.width) {
                                        drawRect(
                                            color = Color(0xFF231C3F),
                                            topLeft = Offset(x, y),
                                            size = Size(sizePx, sizePx)
                                        )
                                        x += sizePx * 2
                                    }
                                    y += sizePx
                                }
                            }
                    )
                }

                // Main Image under hardware filters (ColorMatrix)
                val colorMatrix = remember(
                    viewModel.photoBrightness,
                    viewModel.photoContrast,
                    viewModel.photoSaturation
                ) {
                    val matrix = ColorMatrix()
                    // Apply Saturation channel
                    matrix.setToSaturation(viewModel.photoSaturation)
                    
                    // Apply Contrast and Brightness shifts in single array
                    val brightnessOffset = (viewModel.photoBrightness - 1.0f) * 128f
                    val scale = viewModel.photoContrast
                    val r = floatArrayOf(
                        scale, 0f, 0f, 0f, brightnessOffset,
                        0f, scale, 0f, 0f, brightnessOffset,
                        0f, 0f, scale, 0f, brightnessOffset,
                        0f, 0f, 0f, 1f, 0f
                    )
                    ColorMatrix(r)
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = viewModel.photoSampleDrawableId),
                        contentDescription = "Active Image Preview Canvas",
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.colorMatrix(colorMatrix),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            // Subject cutting simulation
                            .graphicsLayer {
                                if (viewModel.isBackgroundRemoved && viewModel.activePhotoSample == "sample_portrait") {
                                    // Simulated high-precision circle mask for cutting subject outline
                                    clip = true
                                    shape = CircleShape
                                    scaleX = 0.85f
                                    scaleY = 0.85f
                                }
                            }
                    )
                    
                    // Vignette simulation layer
                    if (viewModel.photoVignette > 0.05f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = viewModel.photoVignette)
                                            ),
                                            center = center,
                                            radius = size.minDimension * 0.7f
                                        )
                                    )
                                }
                        )
                    }

                    // Processing Loading overlay
                    if (viewModel.isPhotoProcessing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                                Text("Engaging AI Core...", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    // Applied filter tag overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = viewModel.photoFilterName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Sample Selectors
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.activePhotoSample = "sample_portrait" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_select_portrait"),
                    border = BorderStroke(
                        1.dp,
                        if (viewModel.activePhotoSample == "sample_portrait") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (viewModel.activePhotoSample == "sample_portrait") MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f) else Color.Transparent
                    )
                ) {
                    Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Model Portrait", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = { viewModel.activePhotoSample = "sample_neon" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_select_neon"),
                    border = BorderStroke(
                        1.dp,
                        if (viewModel.activePhotoSample == "sample_neon") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (viewModel.activePhotoSample == "sample_neon") MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f) else Color.Transparent
                    )
                ) {
                    Icon(Icons.Default.Nightlife, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Neon street", fontSize = 12.sp)
                }
            }
        }

        // Prompt input block
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AI Smart Prompt Adjuster",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    TextField(
                        value = promptIn,
                        onValueChange = {
                            promptIn = it
                            viewModel.photoPromptText = it
                        },
                        placeholder = { Text("Describe look, e.g. 'Warm vintage film look' or 'Cold cyberpunk neon'", fontSize = 13.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("photo_prompt_input"),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = { viewModel.applyPhotoAiPrompt() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("photo_prompt_apply_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Apply AI Styling", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Manual sliders configuration
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Studio adjustment sliders",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    // Brightness slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Exposure / Brightness", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format("%.2fx", viewModel.photoBrightness), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        Slider(
                            value = viewModel.photoBrightness,
                            onValueChange = { viewModel.photoBrightness = it },
                            valueRange = 0.5f..1.5f,
                            colors = SliderDefaults.colors(
                                activeTrackColor = MaterialTheme.colorScheme.secondary,
                                thumbColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                    }

                    // Contrast slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Chroma / Contrast", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format("%.2fx", viewModel.photoContrast), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        Slider(
                            value = viewModel.photoContrast,
                            onValueChange = { viewModel.photoContrast = it },
                            valueRange = 0.5f..1.5f,
                            colors = SliderDefaults.colors(
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                thumbColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    // Saturation slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Saturation levels", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format("%.2fx", viewModel.photoSaturation), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        Slider(
                            value = viewModel.photoSaturation,
                            onValueChange = { viewModel.photoSaturation = it },
                            valueRange = 0.0f..2.0f,
                            colors = SliderDefaults.colors(
                                activeTrackColor = MaterialTheme.colorScheme.tertiary,
                                thumbColor = MaterialTheme.colorScheme.tertiary
                            )
                        )
                    }

                    // Vignette slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Vignette fade-out", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format("%.2fx", viewModel.photoVignette), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                        Slider(
                            value = viewModel.photoVignette,
                            onValueChange = { viewModel.photoVignette = it },
                            valueRange = 0.0f..1.0f,
                            colors = SliderDefaults.colors(
                                activeTrackColor = MaterialTheme.colorScheme.secondary,
                                thumbColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                    }
                }
            }
        }

        // Isolated background cutout action
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.toggleBackgroundRemoval() },
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("photo_bg_removal_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (viewModel.isBackgroundRemoved) Icons.Default.FlipToBack else Icons.Default.ContentCut,
                        contentDescription = "Cut background cutout outline"
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (viewModel.isBackgroundRemoved) "Restore Backdrop" else "AI Remove Background", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = { viewModel.resetPhotoSliders() },
                    modifier = Modifier
                        .weight(0.7f)
                        .testTag("photo_reset_sliders_btn"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset sliders to default linear states")
                    Spacer(Modifier.width(4.dp))
                    Text("Reset", fontSize = 11.sp)
                }
            }
        }

        // Analysis panel box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.QuestionAnswer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "AI Pro Edit Insight",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = viewModel.photoAnalysisResult,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Pro Save Workspace Button
        item {
            Button(
                onClick = { viewModel.saveCurrentProject("Photo: ${viewModel.photoFilterName}") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("photo_save_project_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = "Upload creation context to DB")
                Spacer(Modifier.width(6.dp))
                Text("Save Photo to Gallery History", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ================= VIDEO STUDIO SCREEN =================

@Composable
fun VideoStudioScreen(viewModel: ProjectViewModel) {
    var titleIn by remember { mutableStateOf(viewModel.videoTitleText) }
    var scriptIn by remember { mutableStateOf(viewModel.videoScriptText) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Video Preview Mock Frame
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                // High-End Drifting Linear Spectrum representing running media track
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Drifting geometric timeline elements for real playback feel
                    val driftX = viewModel.videoPlaybackProgress * size.width
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF2E1B4E), Color(0xFF0F0B1E), Color(0xFF14273E)),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        ),
                        size = size
                    )
                    
                    // Rotating lens vector lines
                    drawCircle(
                        color = Color(0xFFD0BCFF).copy(alpha = 0.05f),
                        radius = size.minDimension * 0.4f,
                        center = center
                    )
                    
                    // Live scrubbing seeker line
                    drawLine(
                        color = Color(0xFF00D8F6).copy(alpha = 0.25f),
                        start = Offset(driftX, 0f),
                        end = Offset(driftX, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Dynamic Floating Overlay Active Subtitle text
                if (viewModel.activeSubtitleText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = viewModel.activeSubtitleText,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Play indication helper label
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoCall,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "AI Audio/Video Timeline Sync",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )
                    }
                }

                // Subtitle Generation Progress Overlay Spinner
                if (viewModel.isVideoProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text("Analyzing script concepts & creating timed subtitle list...", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Timeline controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.toggleVideoPlayback() },
                            modifier = Modifier.testTag("btn_video_play_pause")
                        ) {
                            Icon(
                                imageVector = if (viewModel.isVideoPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(40.dp),
                                contentDescription = "Play simulated video track"
                            )
                        }

                        // Progress slider (0.0 to 1.0 representing 0s to 15s)
                        Slider(
                            value = viewModel.videoPlaybackProgress,
                            onValueChange = {
                                viewModel.videoPlaybackProgress = it
                                val currentSec = (it * 15f).toInt()
                                val match = viewModel.subtitleList.lastOrNull { sub -> sub.seconds <= currentSec }
                                viewModel.activeSubtitleText = match?.text ?: ""
                            },
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )

                        Text(
                            text = String.format("0:%02d", (viewModel.videoPlaybackProgress * 15).toInt()),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Video Configuration form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Subtitles,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AI Subtitle script generator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    // Video Name Field
                    Text("Video Project Name", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextField(
                        value = titleIn,
                        onValueChange = {
                            titleIn = it
                            viewModel.videoTitleText = it
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("video_title_input"),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // Video Script/Idea Field
                    Text("Script prompt", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextField(
                        value = scriptIn,
                        onValueChange = {
                            scriptIn = it
                            viewModel.videoScriptText = it
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .testTag("video_script_input"),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = { viewModel.generateVideoCaptions() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("video_compile_subtitles_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Auto-Generate Subtitles", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active listing of Subtitle Schedules
        item {
            Text(
                text = "Interactive Subtitle schedules",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        if (viewModel.subtitleList.isEmpty()) {
            item {
                Text(
                    text = "No captions scheduled yet. Write a prompt above.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }
        } else {
            items(viewModel.subtitleList) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.time,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = item.text,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Export/Save project button
        item {
            Button(
                onClick = { viewModel.saveCurrentProject("Video: ${viewModel.videoTitleText}") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("video_save_project_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = "Upload video project")
                Spacer(Modifier.width(6.dp))
                Text("Save Video to Gallery History", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ================= VOICE BOOTH SCREEN =================

@Composable
fun VoiceBoothScreen(viewModel: ProjectViewModel) {
    var transcriptIn by remember { mutableStateOf(viewModel.voiceInputText) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High-Quality Microphone Level Waveform Visualizer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Pulse waves depending on Noise Cancellation
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    val count = 28
                    val barWidth = 6.dp.toPx()
                    val padding = 4.dp.toPx()
                    val startOffset = (size.width - (count * (barWidth + padding))) / 2

                    // Seeded random sequence to generate visually exciting, consistent waves
                    val random = Random(123)
                    
                    for (i in 0 until count) {
                        val maxMultiplier = if (viewModel.isNoiseCancelled) 0.35f else 0.95f
                        val randValue = random.nextFloat() * maxMultiplier
                        val h = size.height * (0.15f + randValue)
                        val x = startOffset + i * (barWidth + padding)
                        val y = (size.height - h) / 2

                        // Smooth gradient depending on noise suppression status
                        val brush = if (viewModel.isNoiseCancelled) {
                            Brush.verticalGradient(listOf(Color(0xFF00D8F6), Color(0xFF005E7B)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFFF43F5E), Color(0xFF9B6AFF)))
                        }

                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                // Interactive state floating tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(
                            if (viewModel.isNoiseCancelled) Color(0xFF005E7B) else Color(0x614F2342),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (viewModel.isNoiseCancelled) Icons.Default.FilterListOff else Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (viewModel.isNoiseCancelled) "Noise Cancellation: ACTIVE" else "Raw Ambient Feed: ON",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Loading overlay while voice is processing
                if (viewModel.isVoiceProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        // Toggle triggers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.toggleNoiseCancellation() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_noise_suppression"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewModel.isNoiseCancelled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Hearing, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (viewModel.isNoiseCancelled) "Restore Ambient" else "AI Cancel Noise (-32dB)", fontSize = 11.sp)
                }
            }
        }

        // Voice script card area
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.AudioFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "AI Voice Script Optimizer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    // Raw transcript input
                    Text("Raw Audio transcript recording", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextField(
                        value = transcriptIn,
                        onValueChange = {
                            transcriptIn = it
                            viewModel.voiceInputText = it
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("voice_transcript_input"),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Button(
                        onClick = { viewModel.enhanceVoiceBooth() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("voice_enhance_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Clean & Optimize Transcript", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // AI Generated response script
        if (viewModel.enhancedOptimizedScript.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "✨ AI Optimized Script",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = viewModel.enhancedOptimizedScript,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )

                        Spacer(Modifier.height(4.dp))
                        
                        Text(
                            text = "Suggested Acoustic Sound Tone",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = viewModel.voiceToneRecommendation,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(4.dp))
                        
                        Text(
                            text = "Applied Frequency Equalizer Loops",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            viewModel.voiceSuggestedFilters.forEach { filter ->
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = filter, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Save Voice details
        item {
            Button(
                onClick = { viewModel.saveCurrentProject("Voice Script Analysis") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("voice_save_project_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = "Upload voice script to DB")
                Spacer(Modifier.width(6.dp))
                Text("Save Voice Booth to Gallery History", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ================= GALLERIES SCREEN (ROOM SAVES) =================

@Composable
fun GalleriesScreen(viewModel: ProjectViewModel, projects: List<ProjectEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Creations Gallery History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${projects.size} creations saved locally",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (projects.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearAllHistory() },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("clear_all_projects_btn")
                    ) {
                        Text("Clear All", fontSize = 12.sp)
                    }
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Gallery is vacant",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Open any tool and save your edits or AI compositions here.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(0.8f)
                        )
                    }
                }
            }
        } else {
            items(projects) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.loadProject(item) }
                        .testTag("saved_project_${item.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Project classification thumbnail icon
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (item.type) {
                                        "PHOTO" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                        "VIDEO" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (item.type) {
                                    "PHOTO" -> Icons.Default.PhotoLibrary
                                    "VIDEO" -> Icons.Default.SlowMotionVideo
                                    else -> Icons.Default.KeyboardVoice
                                },
                                contentDescription = null,
                                tint = when (item.type) {
                                    "PHOTO" -> MaterialTheme.colorScheme.secondary
                                    "VIDEO" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.tertiary
                                }
                            )
                        }

                        // Project details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = when (item.type) {
                                        "PHOTO" -> "Photo Adjustments"
                                        "VIDEO" -> "Video Timeline"
                                        else -> "Voice Optimizations"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "•",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = android.text.format.DateFormat.format("MM/dd HH:mm", item.timestamp).toString(),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Delete button
                        IconButton(
                            onClick = { viewModel.deleteProject(item) },
                            modifier = Modifier.testTag("delete_project_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Erase project",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}
