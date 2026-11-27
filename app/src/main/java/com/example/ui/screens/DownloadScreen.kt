package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VideoRecordEntity
import com.example.data.model.LogoSettings
import com.example.ui.components.BinKamelLogoBitmapView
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
import com.example.ui.viewmodel.DownloadTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DownloadScreen(
    urlInput: String,
    logoSettings: LogoSettings,
    taskState: DownloadTaskState,
    onUrlChange: (String) -> Unit,
    onStartDownload: () -> Unit,
    onCancelTask: () -> Unit,
    onClearTask: () -> Unit,
    onToggleAutoMerge: (Boolean) -> Unit,
    onImportPickedVideo: (Uri) -> Unit,
    onOpenLogoStudio: () -> Unit,
    onEditVideo: (VideoRecordEntity) -> Unit,
    onPlayVideo: (VideoRecordEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportPickedVideo(uri)
        }
    }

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
                // Hero Studio Header Card
                HeroBrandCard()

                // URL Download Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "تحميل وحفظ الفيديو",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IvoryText
                                )
                                Text(
                                    text = "الصق رابط الفيديو أو شاركه من تطبيقات التواصل",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverText
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = GoldContainer,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    tint = WarmGoldBright,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Supported platform tags
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Facebook", "Instagram", "X", "TikTok", "YouTube", "MP4 مباشر").forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, ObsidianBorder)
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SilverText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = onUrlChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("url_input_field"),
                            placeholder = {
                                Text(
                                    text = "https://example.com/video.mp4",
                                    color = SilverText.copy(alpha = 0.6f)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = ObsidianBorder,
                                focusedContainerColor = ObsidianBg,
                                unfocusedContainerColor = ObsidianBg,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onStartDownload() }
                            ),
                            trailingIcon = {
                                Row {
                                    if (urlInput.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onUrlChange("") },
                                            modifier = Modifier.testTag("clear_link_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_clear_link),
                                                tint = SilverText
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val clipText = clipboardManager.getText()?.text.orEmpty()
                                            if (clipText.isNotBlank()) {
                                                onUrlChange(clipText.trim())
                                            }
                                        },
                                        modifier = Modifier.testTag("paste_link_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentPaste,
                                            contentDescription = stringResource(R.string.cd_paste_link),
                                            tint = WarmGoldBright
                                        )
                                    }
                                }
                            }
                        )

                        val isBusy = taskState is DownloadTaskState.Resolving ||
                            taskState is DownloadTaskState.Downloading ||
                            taskState is DownloadTaskState.MergingLogo

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onStartDownload,
                                enabled = !isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("download_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianBg
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (logoSettings.autoMergeOnDownload) "تحميل + دمج الشعار" else "تحميل الفيديو",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    videoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                enabled = !isBusy,
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("import_video_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = WarmGoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("من الاستوديو", color = WarmGoldBright)
                            }
                        }
                    }
                }

                // Task Status / Progress Card
                AnimatedVisibility(visible = taskState != DownloadTaskState.Idle) {
                    TaskStatusCard(
                        taskState = taskState,
                        onCancel = onCancelTask,
                        onDismiss = onClearTask,
                        onEditVideo = onEditVideo,
                        onPlayVideo = onPlayVideo,
                        onPickLocalVideo = {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                }

                // Auto-merge Logo Toggle Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(
                        1.dp,
                        if (logoSettings.autoMergeOnDownload) ChampagneGold.copy(alpha = 0.55f) else ObsidianBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GoldContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = WarmGoldBright,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "دمج شعار بن كامل تلقائياً",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "يُدمج الشعار في كل فيديو محمّل أو مستورد",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverText
                                    )
                                }
                            }

                            Switch(
                                checked = logoSettings.autoMergeOnDownload,
                                onCheckedChange = onToggleAutoMerge,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("auto_merge_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = ChampagneGold
                                )
                            )
                        }

                        // Live Miniature Logo Preview Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBg)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BinKamelLogoBitmapView(
                                logoSettings = logoSettings,
                                modifier = Modifier
                                    .width(136.dp)
                                    .height(48.dp)
                            )

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${logoSettings.style.arabicTitle} • ${logoSettings.corner.arabicLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmGoldBright
                                )
                                AssistChip(
                                    onClick = onOpenLogoStudio,
                                    label = { Text("تخصيص الشعار") },
                                    modifier = Modifier.testTag("customize_logo_chip"),
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = ObsidianSurfaceHigh,
                                        labelColor = IvoryText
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

@Composable
private fun HeroBrandCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_studio_banner),
            contentDescription = stringResource(R.string.cd_studio_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.94f),
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.45f)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "BIN KAMEL STUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText
                )
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverText
                )
            }

            Image(
                painter = painterResource(id = R.drawable.img_bin_kamel_icon),
                contentDescription = stringResource(R.string.cd_brand_emblem),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, ChampagneGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            )
        }
    }
}

@Composable
private fun TaskStatusCard(
    taskState: DownloadTaskState,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onEditVideo: (VideoRecordEntity) -> Unit,
    onPlayVideo: (VideoRecordEntity) -> Unit,
    onPickLocalVideo: () -> Unit
) {
    val containerColor = when (taskState) {
        is DownloadTaskState.Completed -> EmeraldContainer
        is DownloadTaskState.Error -> CoralContainer
        is DownloadTaskState.PlatformNotice -> ObsidianSurfaceHigh
        else -> ObsidianSurfaceHigh
    }
    val borderColor = when (taskState) {
        is DownloadTaskState.Completed -> EmeraldSuccess.copy(alpha = 0.5f)
        is DownloadTaskState.Error -> CoralError.copy(alpha = 0.5f)
        is DownloadTaskState.PlatformNotice -> ChampagneGold.copy(alpha = 0.5f)
        else -> ChampagneGold.copy(alpha = 0.45f)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (taskState) {
                is DownloadTaskState.Resolving -> {
                    Text(
                        text = "جاري فحص الرابط واستخراج مسار الفيديو...",
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryText
                    )
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = ChampagneGold,
                        trackColor = ObsidianBg
                    )
                    TextButton(onClick = onCancel) {
                        Text("إلغاء", color = SilverText)
                    }
                }

                is DownloadTaskState.Downloading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "جاري التحميل (${taskState.platform})...",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                        Text(
                            text = "${(taskState.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmGoldBright
                        )
                    }
                    LinearProgressIndicator(
                        progress = { taskState.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = ChampagneGold,
                        trackColor = ObsidianBg
                    )
                    TextButton(onClick = onCancel) {
                        Text("إلغاء التحميل", color = SilverText)
                    }
                }

                is DownloadTaskState.MergingLogo -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "جاري دمج شعار بن كامل تلقائياً...",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmGoldBright
                        )
                        Text(
                            text = "${(taskState.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmGoldBright
                        )
                    }
                    LinearProgressIndicator(
                        progress = { taskState.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = WarmGoldBright,
                        trackColor = ObsidianBg
                    )
                    TextButton(onClick = onCancel) {
                        Text("إلغاء", color = SilverText)
                    }
                }

                is DownloadTaskState.Completed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (taskState.record.hasLogoMerged) {
                                "تم الحفظ ودمج شعار بن كامل بنجاح!"
                            } else {
                                "تم حفظ الفيديو بنجاح!"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onPlayVideo(taskState.record) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSuccess,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تشغيل", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onEditVideo(taskState.record) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تحرير الفيديو")
                        }
                    }
                }

                is DownloadTaskState.PlatformNotice -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = WarmGoldBright
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "تنبيه حول رابط ${taskState.platform}",
                                style = MaterialTheme.typography.titleSmall,
                                color = WarmGoldBright
                            )
                            Text(
                                text = taskState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onPickLocalVideo,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChampagneGold,
                                        contentColor = ObsidianBg
                                    )
                                ) {
                                    Text("استيراد من الجهاز", fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = onDismiss) {
                                    Text("إغلاق", color = SilverText)
                                }
                            }
                        }
                    }
                }

                is DownloadTaskState.Error -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = CoralError
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = taskState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = SilverText)
                        }
                    }
                }

                DownloadTaskState.Idle -> Unit
            }
        }
    }
}
