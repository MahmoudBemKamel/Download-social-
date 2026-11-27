package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LogoCorner
import com.example.data.model.LogoSettings
import com.example.data.model.LogoStyle
import com.example.ui.components.BinKamelLogoBitmapView
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SilverText
import com.example.ui.theme.WarmGoldBright

private enum class PreviewBackdrop(val label: String) {
    STUDIO_FRAME("إطار فيديو"),
    DARK("داكن"),
    LIGHT("فاتح")
}

@Composable
fun LogoStudioScreen(
    logoSettings: LogoSettings,
    onToggleAutoMerge: (Boolean) -> Unit,
    onSelectStyle: (LogoStyle) -> Unit,
    onSelectCorner: (LogoCorner) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onScaleChange: (Float) -> Unit,
    onToggleTagline: (Boolean) -> Unit,
    onSaveLogoPng: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewBackdrop by remember { mutableStateOf(PreviewBackdrop.STUDIO_FRAME) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "استوديو شعار بن كامل",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryText
                    )
                    Text(
                        text = "صمّم المظهر المثالي لشعار بن كامل ليُدمج تلقائياً في كل فيديو محمّل",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverText
                    )
                }

                // Live Video Watermark Preview Stage
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "معاينة حية على الفيديو",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmGoldBright
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PreviewBackdrop.entries.forEach { backdrop ->
                                    FilterChip(
                                        selected = previewBackdrop == backdrop,
                                        onClick = { previewBackdrop = backdrop },
                                        label = { Text(backdrop.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldContainer,
                                            selectedLabelColor = WarmGoldBright,
                                            containerColor = ObsidianBg,
                                            labelColor = SilverText
                                        )
                                    )
                                }
                            }
                        }

                        // Physical LTR coordinates for exact corner alignment parity with Media3
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                            ) {
                                when (previewBackdrop) {
                                    PreviewBackdrop.STUDIO_FRAME -> {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_studio_banner),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    PreviewBackdrop.DARK -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF0A0D12), Color(0xFF1D2430))
                                                    )
                                                )
                                        )
                                    }

                                    PreviewBackdrop.LIGHT -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFFE9ECEF), Color(0xFFC8D0DA))
                                                    )
                                                )
                                        )
                                    }
                                }

                                val alignment = when (logoSettings.corner) {
                                    LogoCorner.TOP_RIGHT -> Alignment.TopEnd
                                    LogoCorner.TOP_LEFT -> Alignment.TopStart
                                    LogoCorner.BOTTOM_RIGHT -> Alignment.BottomEnd
                                    LogoCorner.BOTTOM_LEFT -> Alignment.BottomStart
                                }

                                val previewWidthDp = (logoSettings.scale * 480f).dp
                                BinKamelLogoBitmapView(
                                    logoSettings = logoSettings,
                                    modifier = Modifier
                                        .align(alignment)
                                        .padding(12.dp)
                                        .width(previewWidthDp)
                                        .height(previewWidthDp * 0.34f)
                                )
                            }
                        }

                        Button(
                            onClick = onSaveLogoPng,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_logo_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("حفظ شعار بن كامل كصورة شفافة PNG", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Style Selection
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "نمط الشعار",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )

                        LogoStyle.entries.forEach { style ->
                            val isSelected = logoSettings.style == style
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) GoldContainer else ObsidianBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ChampagneGold else ObsidianBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectStyle(style) }
                                    .testTag("logo_style_${style.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        BinKamelLogoBitmapView(
                                            logoSettings = logoSettings.copy(style = style, opacity = 1f),
                                            modifier = Modifier
                                                .width(108.dp)
                                                .height(38.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = style.arabicTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) WarmGoldBright else IvoryText
                                            )
                                            Text(
                                                text = style.arabicSubtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SilverText
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = WarmGoldBright
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Placement & Sliders
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "موضع الشعار والشفافية",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LogoCorner.entries.take(2).forEach { corner ->
                                CornerChip(
                                    corner = corner,
                                    selected = logoSettings.corner == corner,
                                    onClick = { onSelectCorner(corner) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LogoCorner.entries.drop(2).forEach { corner ->
                                CornerChip(
                                    corner = corner,
                                    selected = logoSettings.corner == corner,
                                    onClick = { onSelectCorner(corner) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("الشفافية", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                Text(
                                    text = "${(logoSettings.opacity * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmGoldBright
                                )
                            }
                            Slider(
                                value = logoSettings.opacity,
                                onValueChange = onOpacityChange,
                                valueRange = 0.25f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ChampagneGold,
                                    activeTrackColor = ChampagneGold,
                                    inactiveTrackColor = ObsidianSurfaceHigh
                                )
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("حجم الشعار", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                Text(
                                    text = "${(logoSettings.scale * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmGoldBright
                                )
                            }
                            Slider(
                                value = logoSettings.scale,
                                onValueChange = onScaleChange,
                                valueRange = 0.16f..0.40f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ChampagneGold,
                                    activeTrackColor = ChampagneGold,
                                    inactiveTrackColor = ObsidianSurfaceHigh
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إظهار النص اللاتيني BIN KAMEL",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )
                            Switch(
                                checked = logoSettings.showTagline,
                                onCheckedChange = onToggleTagline,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = ChampagneGold
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تفعيل الدمج التلقائي عند التحميل",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )
                            Switch(
                                checked = logoSettings.autoMergeOnDownload,
                                onCheckedChange = onToggleAutoMerge,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("studio_auto_merge_switch"),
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

@Composable
private fun CornerChip(
    corner: LogoCorner,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) GoldContainer else ObsidianBg,
        border = BorderStroke(1.dp, if (selected) ChampagneGold else ObsidianBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = corner.arabicLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) WarmGoldBright else SilverText
            )
        }
    }
}
