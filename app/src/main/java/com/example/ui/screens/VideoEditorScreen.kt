package com.example.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.VideoRecordEntity
import com.example.data.model.LogoCorner
import com.example.data.model.LogoStyle
import com.example.media.AspectRatioPreset
import com.example.ui.components.BinKamelLogoBitmapView
import com.example.ui.components.formatDuration
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SilverText
import com.example.ui.theme.WarmGoldBright
import com.example.ui.viewmodel.EditorExportState
import com.example.ui.viewmodel.VideoEditorViewModel

private enum class EditorTab(val title: String) {
    TRIM("القص"),
    TRANSFORM("الأبعاد والتدوير"),
    WATERMARK("شعار بن كامل"),
    AUDIO("الصوت")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(
    viewModel: VideoEditorViewModel,
    onNavigateBack: () -> Unit,
    onExportFinishedAndPlay: (VideoRecordEntity) -> Unit,
    onSaveToGallery: (VideoRecordEntity) -> Unit,
    onShareVideo: (VideoRecordEntity) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(EditorTab.TRIM) }

    BackHandler {
        viewModel.cancelExport()
        onNavigateBack()
    }

    val context = LocalContext.current
    val exoPlayer = remember(uiState.sourceUri) {
        ExoPlayer.Builder(context).build().apply {
            uiState.sourceUri?.let { uri ->
                setMediaItem(MediaItem.fromUri(uri))
                prepare()
            }
        }
    }

    LaunchedEffect(uiState.muteAudio) {
        exoPlayer.volume = if (uiState.muteAudio) 0f else 1f
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = IvoryText
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.cancelExport()
                            onNavigateBack()
                        },
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = IvoryText
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.exportVideo() },
                        enabled = !uiState.isLoading && exportState !is EditorExportState.Exporting,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("export_video_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تصدير", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface)
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ChampagneGold)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Video Preview Stage with Live Watermark Overlay
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        val boxAspect = uiState.aspectPreset.ratio ?: (16f / 9f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(boxAspect.coerceIn(0.56f, 1.85f))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.Black)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        player = exoPlayer
                                        layoutParams = FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationZ = uiState.rotationDegrees
                                    }
                            )

                            if (uiState.applyLogoWatermark) {
                                val alignment = when (uiState.logoSettings.corner) {
                                    LogoCorner.TOP_RIGHT -> Alignment.TopEnd
                                    LogoCorner.TOP_LEFT -> Alignment.TopStart
                                    LogoCorner.BOTTOM_RIGHT -> Alignment.BottomEnd
                                    LogoCorner.BOTTOM_LEFT -> Alignment.BottomStart
                                }
                                val previewWidth = (uiState.logoSettings.scale * 420f).dp
                                BinKamelLogoBitmapView(
                                    logoSettings = uiState.logoSettings,
                                    modifier = Modifier
                                        .align(alignment)
                                        .padding(10.dp)
                                        .width(previewWidth)
                                        .height(previewWidth * 0.34f)
                                )
                            }
                        }
                    }

                    // Export Progress or Result Banner
                    when (val exp = exportState) {
                        is EditorExportState.Exporting -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "جاري معالجة وتصدير الفيديو...",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = WarmGoldBright
                                        )
                                        Text(
                                            text = "${(exp.progress * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = WarmGoldBright
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { exp.progress },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = ChampagneGold,
                                        trackColor = ObsidianBg
                                    )
                                    TextButton(onClick = { viewModel.cancelExport() }) {
                                        Text("إلغاء التصدير", color = SilverText)
                                    }
                                }
                            }
                        }

                        is EditorExportState.Success -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "تم تصدير الفيديو وحفظه في مكتبتك!",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = IvoryText
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onSaveToGallery(exp.savedRecord) },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldSuccess,
                                                contentColor = ObsidianBg
                                            )
                                        ) {
                                            Text("حفظ بالمعرض", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onShareVideo(exp.savedRecord) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("مشاركة")
                                        }
                                        OutlinedButton(
                                            onClick = { onExportFinishedAndPlay(exp.savedRecord) }
                                        ) {
                                            Text("تشغيل")
                                        }
                                    }
                                }
                            }
                        }

                        is EditorExportState.Error -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CoralContainer),
                                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = exp.message,
                                        color = IvoryText,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { viewModel.resetExportState() }) {
                                        Text("حسناً", color = WarmGoldBright)
                                    }
                                }
                            }
                        }

                        EditorExportState.Idle -> Unit
                    }

                    // Tool Selector Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EditorTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                label = { Text(tab.title, maxLines = 1) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = WarmGoldBright,
                                    containerColor = ObsidianSurface,
                                    labelColor = SilverText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    selectedBorderColor = ChampagneGold,
                                    borderColor = ObsidianBorder
                                )
                            )
                        }
                    }

                    // Active Editing Panel
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (selectedTab) {
                                EditorTab.TRIM -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = WarmGoldBright)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("قص المدة الزمنية", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                    }
                                    val totalFloat = uiState.durationMs.toFloat().coerceAtLeast(1000f)
                                    RangeSlider(
                                        value = uiState.trimStartMs.toFloat()..uiState.trimEndMs.toFloat(),
                                        onValueChange = { range ->
                                            viewModel.updateTrimRange(range.start.toLong(), range.endInclusive.toLong())
                                        },
                                        onValueChangeFinished = {
                                            exoPlayer.seekTo(uiState.trimStartMs)
                                        },
                                        valueRange = 0f..totalFloat,
                                        colors = SliderDefaults.colors(
                                            thumbColor = ChampagneGold,
                                            activeTrackColor = ChampagneGold,
                                            inactiveTrackColor = ObsidianSurfaceHigh
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "البداية: ${formatDuration(uiState.trimStartMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmGoldBright
                                        )
                                        Text(
                                            text = "النهاية: ${formatDuration(uiState.trimEndMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmGoldBright
                                        )
                                    }
                                }

                                EditorTab.TRANSFORM -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.AspectRatio, contentDescription = null, tint = WarmGoldBright)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("الأبعاد والتدوير", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.rotate90Degrees() },
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                                    ) {
                                        Icon(Icons.Rounded.RotateRight, contentDescription = null, tint = WarmGoldBright)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("تدوير 90° (الحالي: ${uiState.rotationDegrees.toInt()}°)", color = IvoryText)
                                    }

                                    Text("نسبة العرض والارتفاع", style = MaterialTheme.typography.labelLarge, color = SilverText)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AspectRatioPreset.entries.forEach { preset ->
                                            val isSelected = uiState.aspectPreset == preset
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clickable { viewModel.setAspectPreset(preset) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) GoldContainer else ObsidianBg,
                                                border = BorderStroke(1.dp, if (isSelected) ChampagneGold else ObsidianBorder)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = preset.arabicLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isSelected) WarmGoldBright else SilverText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                EditorTab.WATERMARK -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = WarmGoldBright)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("دمج شعار بن كامل", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                        }
                                        Switch(
                                            checked = uiState.applyLogoWatermark,
                                            onCheckedChange = { viewModel.toggleWatermark(it) },
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = ObsidianBg,
                                                checkedTrackColor = ChampagneGold
                                            )
                                        )
                                    }

                                    if (uiState.applyLogoWatermark) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            LogoStyle.entries.forEach { style ->
                                                val selected = uiState.logoSettings.style == style
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = { viewModel.updateWatermarkStyle(style) },
                                                    label = { Text(style.arabicTitle) },
                                                    modifier = Modifier.weight(1f),
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = GoldContainer,
                                                        selectedLabelColor = WarmGoldBright
                                                    )
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            LogoCorner.entries.forEach { corner ->
                                                val selected = uiState.logoSettings.corner == corner
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(40.dp)
                                                        .clickable { viewModel.updateWatermarkCorner(corner) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (selected) GoldContainer else ObsidianBg,
                                                    border = BorderStroke(1.dp, if (selected) ChampagneGold else ObsidianBorder)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = corner.arabicLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (selected) WarmGoldBright else SilverText
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Text("الشفافية: ${(uiState.logoSettings.opacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = SilverText)
                                        Slider(
                                            value = uiState.logoSettings.opacity,
                                            onValueChange = { viewModel.updateWatermarkOpacity(it) },
                                            valueRange = 0.25f..1.0f,
                                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = ChampagneGold)
                                        )

                                        Text("الحجم: ${(uiState.logoSettings.scale * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = SilverText)
                                        Slider(
                                            value = uiState.logoSettings.scale,
                                            onValueChange = { viewModel.updateWatermarkScale(it) },
                                            valueRange = 0.16f..0.40f,
                                            colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = ChampagneGold)
                                        )
                                    }
                                }

                                EditorTab.AUDIO -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (uiState.muteAudio) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = WarmGoldBright
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text("كتم الصوت الأصلي", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                                Text("إزالة المسار الصوتي عند التصدير", style = MaterialTheme.typography.bodySmall, color = SilverText)
                                            }
                                        }
                                        Switch(
                                            checked = uiState.muteAudio,
                                            onCheckedChange = { viewModel.toggleMuteAudio(it) },
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = ObsidianBg,
                                                checkedTrackColor = ChampagneGold
                                            )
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
