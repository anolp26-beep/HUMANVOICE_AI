package com.humanvoice.ai.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.humanvoice.ai.engine.ModelCatalog
import com.humanvoice.ai.model.AppLanguage
import com.humanvoice.ai.model.EmotionStyle
import com.humanvoice.ai.model.GeneratedClip
import com.humanvoice.ai.model.VoiceCatalog
import com.humanvoice.ai.model.VoiceCharacter
import com.humanvoice.ai.ui.theme.AccentCyan
import com.humanvoice.ai.ui.theme.AccentEmerald
import com.humanvoice.ai.ui.theme.AccentViolet
import com.humanvoice.ai.ui.theme.BgObsidian
import com.humanvoice.ai.ui.theme.BorderSubtle
import com.humanvoice.ai.ui.theme.SurfaceCard
import com.humanvoice.ai.ui.theme.SurfaceElevated
import com.humanvoice.ai.ui.theme.TextMuted
import com.humanvoice.ai.ui.theme.TextPrimary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HumanVoiceApp(viewModel: HumanVoiceViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    Scaffold(
        containerColor = BgObsidian,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { StudioHeader(state) },
        bottomBar = {
            Column {
                state.activeClip?.let { clip ->
                    MiniPlayerBar(
                        clip = clip,
                        isPlaying = state.isPlaying,
                        progress = state.playbackProgress,
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onExport = { viewModel.exportClip(clip, preferMp3 = true) }
                    )
                }
                NavigationBar(containerColor = SurfaceCard, tonalElevation = 0.dp) {
                    val items = listOf(
                        Triple(0, "Studio", Icons.Rounded.GraphicEq),
                        Triple(1, "Voices", Icons.Rounded.RecordVoiceOver),
                        Triple(2, "Library", Icons.Rounded.LibraryMusic)
                    )
                    items.forEach { (index, label, icon) ->
                        NavigationBarItem(
                            selected = state.selectedTab == index,
                            onClick = { viewModel.selectTab(index) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontWeight = FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = AccentCyan,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = AccentViolet.copy(alpha = 0.35f)
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (state.selectedTab) {
                0 -> StudioScreen(state, viewModel)
                1 -> VoicesScreen(state, viewModel)
                2 -> LibraryScreen(state, viewModel)
            }
        }
    }
}

@Composable
private fun StudioHeader(state: HumanVoiceUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgObsidian)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(AccentViolet, AccentCyan))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "HUMANVOICE AI",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    if (state.sherpaInstalled) "Neural Offline Engine" else "Local Studio • Free & Unlimited",
                    color = AccentEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Surface(
            color = SurfaceElevated,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Text(
                state.selectedLanguage.nativeLabel,
                color = AccentCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun StudioScreen(state: HumanVoiceUiState, viewModel: HumanVoiceViewModel) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language selector
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val selected = state.selectedLanguage == lang
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectLanguage(lang) },
                        label = { Text("${lang.displayName} • ${lang.nativeLabel}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentViolet,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceCard,
                            labelColor = TextMuted
                        ),
                        border = BorderStroke(1.dp, if (selected) AccentViolet else BorderSubtle)
                    )
                }
            }
        }

        // Script Editor Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Script",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            "${state.inputText.length} / 5000",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = { viewModel.updateText(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp),
                        placeholder = {
                            Text(
                                "Type or paste English or বাংলা text here...",
                                color = TextMuted
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentViolet,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = AccentCyan,
                            focusedContainerColor = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        // Active Voice Quick Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectTab(1) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Selected Voice", color = TextMuted, fontSize = 11.sp)
                        Text(
                            "${state.selectedVoice.name} • ${state.selectedVoice.gender.label} (${state.selectedVoice.ageGroup.label})",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            state.selectedVoice.tag,
                            color = AccentCyan,
                            fontSize = 12.sp
                        )
                    }
                    OutlinedButton(
                        onClick = { viewModel.selectTab(1) },
                        border = BorderStroke(1.dp, AccentViolet),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Change", color = AccentCyan, fontSize = 12.sp)
                    }
                }
            }
        }

        // Emotion Style Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Emotion Style",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EmotionStyle.entries.forEach { emotion ->
                        val selected = state.selectedEmotion == emotion
                        val title = if (state.selectedLanguage == AppLanguage.BENGALI) {
                            "${emotion.label} (${emotion.bengaliLabel})"
                        } else {
                            emotion.label
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectEmotion(emotion) },
                            label = { Text(title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentCyan.copy(alpha = 0.22f),
                                selectedLabelColor = AccentCyan,
                                containerColor = SurfaceCard,
                                labelColor = TextMuted
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) AccentCyan else BorderSubtle
                            )
                        )
                    }
                }
                Text(
                    state.selectedEmotion.description,
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        // Speed & Pitch Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Speed, null, tint = AccentCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Speed", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Text(String.format("%.2fx", state.speed), color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Slider(
                        value = state.speed,
                        onValueChange = { viewModel.updateSpeed(it) },
                        valueRange = 0.6f..1.8f,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentCyan,
                            activeTrackColor = AccentViolet,
                            inactiveTrackColor = BorderSubtle
                        )
                    )

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tune, null, tint = AccentViolet, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pitch Shift", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        val sign = if (state.pitchSemitones >= 0) "+" else ""
                        Text(
                            "$sign${state.pitchSemitones.roundToInt()} st",
                            color = AccentViolet,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Slider(
                        value = state.pitchSemitones,
                        onValueChange = { viewModel.updatePitch(it) },
                        valueRange = -6f..6f,
                        steps = 11,
                        colors = SliderDefaults.colors(
                            thumbColor = AccentViolet,
                            activeTrackColor = AccentCyan,
                            inactiveTrackColor = BorderSubtle
                        )
                    )
                }
            }
        }

        // Animated Waveform Indicator
        if (state.isPlaying || state.isGenerating) {
            item {
                AnimatedWaveformBar(isActive = state.isPlaying || state.isGenerating)
            }
        }

        // Generate CTA
        item {
            Button(
                onClick = { viewModel.generateSpeech() },
                enabled = !state.isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentViolet,
                    contentColor = Color.White
                )
            ) {
                if (state.isGenerating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Generating locally...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Voice", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun VoicesScreen(state: HumanVoiceUiState, viewModel: HumanVoiceViewModel) {
    val grouped = VoiceCatalog.characters.groupBy { it.language }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Voice Characters",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Male & female voices across young, adult, and elderly profiles.",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        grouped.forEach { (lang, voices) ->
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "${lang.displayName} (${lang.nativeLabel})",
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            items(voices, key = { it.id }) { voice ->
                VoiceCharacterCard(
                    voice = voice,
                    isSelected = state.selectedVoice.id == voice.id,
                    onClick = {
                        viewModel.selectVoice(voice)
                        viewModel.selectTab(0)
                    }
                )
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                "Open-Source Offline Models",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        items(ModelCatalog.openSourceModels, key = { it.id }) { model ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(model.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${model.language.displayName} • ~${model.approxSizeMb} MB • ${model.license}",
                        color = AccentEmerald,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(model.commercialSafeNote, color = TextMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun VoiceCharacterCard(
    voice: VoiceCharacter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SurfaceElevated else SurfaceCard
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) AccentViolet else BorderSubtle
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) AccentViolet else SurfaceElevated
                    )
                    .border(1.dp, BorderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    voice.name.first().toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${voice.name} • ${voice.gender.label} • ${voice.ageGroup.label}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(voice.tag, color = AccentCyan, fontSize = 12.sp)
                Text(voice.description, color = TextMuted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun LibraryScreen(state: HumanVoiceUiState, viewModel: HumanVoiceViewModel) {
    if (state.history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.LibraryMusic, null, tint = TextMuted, modifier = Modifier.size(44.dp))
                Spacer(Modifier.height(10.dp))
                Text("No audio clips yet", color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("Generate your first voice in Studio to export MP3/WAV.", color = TextMuted, fontSize = 13.sp)
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(state.history, key = { it.id }) { clip ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        clip.text,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${clip.voiceName} • ${clip.emotion.label} • ${clip.language.nativeLabel} • ${clip.formatLabel}",
                        color = AccentCyan,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.playClip(clip) },
                            border = BorderStroke(1.dp, AccentViolet),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = AccentViolet, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play", color = TextPrimary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.exportClip(clip, preferMp3 = true) },
                            border = BorderStroke(1.dp, AccentEmerald),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Download, null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export MP3", color = AccentEmerald, fontSize = 12.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { viewModel.deleteClip(clip) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    clip: GeneratedClip,
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onExport: () -> Unit
) {
    Surface(
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = AccentCyan,
                trackColor = BorderSubtle
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentViolet)
                ) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        clip.voiceName,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                    Text(
                        "${clip.emotion.label} • ${clip.language.displayName}",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onExport) {
                    Icon(Icons.Rounded.Download, contentDescription = "Export MP3", tint = AccentEmerald)
                }
            }
        }
    }
}

@Composable
private fun AnimatedWaveformBar(isActive: Boolean) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 24) {
            val h = if (isActive) {
                8f + 22f * abs(sin(phase + i * 0.45f))
            } else {
                6f
            }
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (i % 2 == 0) AccentViolet else AccentCyan)
            )
        }
    }
}
