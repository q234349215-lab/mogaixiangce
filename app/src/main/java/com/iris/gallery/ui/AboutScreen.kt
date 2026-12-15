package com.iris.gallery.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iris.gallery.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    padding: PaddingValues = PaddingValues(0.dp),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var eggClicks by remember { mutableIntStateOf(0) }
    var activeToast by remember { mutableStateOf<Toast?>(null) }
    var showEasterEggSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(androidx.compose.ui.res.stringResource(R.string.section_about)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, androidx.compose.ui.res.stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { scaffoldPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        item {
            // App Header & Interactive Easter Egg Trigger with actual App Logo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF9D34F5),
                                    Color(0xFF4F16D8)
                                )
                            )
                        )
                        .clickable {
                            eggClicks++
                            activeToast?.cancel()
                            if (eggClicks >= 5) {
                                eggClicks = 0
                                activeToast = Toast.makeText(context, context.getString(R.string.toast_optics_unlocked), Toast.LENGTH_SHORT).apply { show() }
                                showEasterEggSheet = true
                            } else {
                                val remaining = 5 - eggClicks
                                val message = if (remaining == 1) context.getString(R.string.toast_easter_egg_hint_one)
                                else context.getString(R.string.toast_easter_egg_hint, remaining)
                                activeToast = Toast.makeText(context, message, Toast.LENGTH_SHORT).apply { show() }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher_foreground),
                        contentDescription = "Iris Gallery Logo",
                        modifier = Modifier.size(76.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    androidx.compose.ui.res.stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    androidx.compose.ui.res.stringResource(
                        R.string.version_format,
                        com.iris.gallery.BuildConfig.VERSION_NAME,
                        com.iris.gallery.BuildConfig.VERSION_CODE
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    androidx.compose.ui.res.stringResource(R.string.app_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        item {
            Text(
                androidx.compose.ui.res.stringResource(R.string.about_developer_project),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 8.dp)
            )
        }

        item {
            OutlinedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    AboutLinkRow(
                        icon = Icons.Outlined.Psychology,
                        title = androidx.compose.ui.res.stringResource(R.string.about_developer_label),
                        subtitle = androidx.compose.ui.res.stringResource(R.string.about_developer_name)
                    ) { openUrl("https://bn3di.is-a.dev") }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    AboutLinkRow(
                        icon = Icons.Outlined.Language,
                        title = androidx.compose.ui.res.stringResource(R.string.about_website_label),
                        subtitle = "https://bn3di.is-a.dev"
                    ) { openUrl("https://bn3di.is-a.dev") }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    AboutLinkRow(
                        icon = Icons.Outlined.Code,
                        title = androidx.compose.ui.res.stringResource(R.string.about_source_label),
                        subtitle = androidx.compose.ui.res.stringResource(R.string.about_source_url)
                    ) { openUrl("https://github.com/MohamadOday/iris-gallery") }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    AboutLinkRow(
                        icon = Icons.Outlined.VerifiedUser,
                        title = androidx.compose.ui.res.stringResource(R.string.about_license_label),
                        subtitle = androidx.compose.ui.res.stringResource(R.string.about_license_name)
                    ) { openUrl("https://github.com/MohamadOday/iris-gallery/blob/main/LICENSE") }
                }
            }
        }

        item {
            Text(
                androidx.compose.ui.res.stringResource(R.string.about_general_info),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 8.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppInfoItem(
                        androidx.compose.ui.res.stringResource(R.string.about_arch_title),
                        androidx.compose.ui.res.stringResource(R.string.about_arch_desc)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    AppInfoItem(
                        androidx.compose.ui.res.stringResource(R.string.about_ui_title),
                        androidx.compose.ui.res.stringResource(R.string.about_ui_desc)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    AppInfoItem(
                        androidx.compose.ui.res.stringResource(R.string.about_img_engine_title),
                        androidx.compose.ui.res.stringResource(R.string.about_img_engine_desc)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    AppInfoItem(
                        androidx.compose.ui.res.stringResource(R.string.about_vid_engine_title),
                        androidx.compose.ui.res.stringResource(R.string.about_vid_engine_desc)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    AppInfoItem(
                        androidx.compose.ui.res.stringResource(R.string.about_features_title),
                        androidx.compose.ui.res.stringResource(R.string.about_features_desc)
                    )
                }
            }
        }
    }
    }

    if (showEasterEggSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEasterEggSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            MesopotamiaOpticsSheet(onClose = {
                scope.launch { sheetState.hide() }.invokeOnCompletion { showEasterEggSheet = false }
            })
        }
    }
}

@Composable
private fun AppInfoItem(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AboutLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MesopotamiaOpticsSheet(onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ancient Cuneiform Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D2538),
                            Color(0xFF1E3A5F),
                            Color(0xFF2A1B0A)
                        )
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "𒀭 𒈹 𒌓 𒂗 𒆠",
                    fontSize = 24.sp,
                    color = Color(0xFFFFD700),
                    letterSpacing = 6.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "哈桑·伊本·海赛姆",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    "照相机与光学原理的起源",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFFE082),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Feature: 哈桑·伊本·海赛姆（阿尔哈曾）
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        Icons.Outlined.Camera,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            "Al-Hasan Ibn al-Haytham (Alhazen)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "约公元 965—1040 年，出生于伊拉克巴士拉",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    "早在现代数码传感器和智能手机相机出现之前，摄影的基础原理便已由伊拉克博学家、数学家和物理学家哈桑·伊本·海赛姆（الحسن ابن الهيثم）提出。他出生于伊斯兰黄金时代的巴士拉。",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // The Invention of Camera Obscura
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "1. 暗箱的发明",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "伊本·海赛姆首次系统地建造并解释了暗箱（他称之为“Al-Bayt Al-Muthlim”／البيت المظلم，意为“黑暗之屋”）。他证明，光线穿过细小的针孔后会沿直线传播，并在暗箱内部的平面上投射出外部世界上下颠倒、真实对应的影像。",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "“Camera”（相机）一词也与这一概念有关，其词源可追溯至阿拉伯语“Qamara”／قمرة，以及表示暗室的拉丁语“camera”。",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Debunking Ancient Greek Emission Theory
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "2. 革新视觉科学",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "一千多年来，包括欧几里得和托勒密在内的古希腊哲学家都认为，视觉是由眼睛发出不可见的光线并接触物体而产生的。伊本·海赛姆通过数学推导和实验推翻了这一观点，证明光线会从物体反射并进入瞳孔，并正确阐明了晶状体和视网膜在成像中的作用。",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Father of Modern Scientific Method
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "3. 《光学之书》与科学方法",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "他的代表作七卷本《Kitāb al-Manāẓir》（《光学之书》）为现代实证科学奠定了基础。他强调，科学真理不能仅凭权威或直觉来接受，而必须通过可重复的受控实验和数学证明加以验证；这比欧洲科学家系统采用科学方法早了约六百年。",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Mesopotamian Legacy
        OutlinedCard(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "美索不达米亚文明与光学传承",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "从古代苏美尔、巴比伦和美索不达米亚最早的数学、天文学与楔形文字，到巴士拉开创性的光学研究及暗箱原理，Iris 相册向这段悠久历史致敬，也延续了用影像保存记忆的传统。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FilledTonalButton(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 24.dp)
        ) {
            Text(androidx.compose.ui.res.stringResource(R.string.action_close))
        }
    }
}
