package com.picpick.android

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.text.DateFormat
import java.util.Date
import java.util.Calendar
import kotlinx.coroutines.delay

data class Photo(val uri: Uri, val date: Long, val size: Long, val name: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PicPickScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PicPickScreen() {
    val context = LocalContext.current
    val resolver = context.contentResolver
    var photos by remember { mutableStateOf(emptyList<Photo>()) }
    var index by remember { mutableIntStateOf(0) }
    var marked by remember { mutableStateOf(setOf<Uri>()) }
    var kept by remember { mutableStateOf(setOf<Uri>()) }
    var history by remember { mutableStateOf(listOf<Pair<Uri, Boolean>>()) }
    var fromDate by remember { mutableStateOf<Long?>(null) }
    var toDate by remember { mutableStateOf<Long?>(null) }
    var showDelete by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        loading = true
        val items = mutableListOf<Photo>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_ADDED, MediaStore.Images.Media.SIZE, MediaStore.Images.Media.DISPLAY_NAME)
        val selectionParts = mutableListOf<String>()
        val args = mutableListOf<String>()
        fromDate?.let { selectionParts += "${MediaStore.Images.Media.DATE_ADDED} >= ?"; args += (it / 1000).toString() }
        toDate?.let { selectionParts += "${MediaStore.Images.Media.DATE_ADDED} <= ?"; args += (it / 1000).toString() }
        val selection = selectionParts.takeIf { it.isNotEmpty() }?.joinToString(" AND ")
        try {
            resolver.query(collection, projection, selection, args.toTypedArray().takeIf { args.isNotEmpty() }, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val dateCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val sizeCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val nameCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    items += Photo(ContentUris.withAppendedId(collection, id), c.getLong(dateCol) * 1000, c.getLong(sizeCol), c.getString(nameCol) ?: "照片")
                }
            }
            photos = items
            index = 0
            marked = emptySet(); kept = emptySet(); history = emptyList()
        } catch (_: SecurityException) { message = "没有照片访问权限" }
        loading = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) load() else message = "请允许访问照片后使用"
    }
    val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) { load(); message = "已完成删除" } else message = "删除已取消"
    }

    LaunchedEffect(message) {
        if (message != null) {
            delay(2500)
            message = null
        }
    }

    LaunchedEffect(fromDate, toDate) {
        if (fromDate != null && (context.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED || context.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED || (Build.VERSION.SDK_INT >= 34 && context.checkSelfPermission(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED))) load()
    }

    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= 34) arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            else if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        if (perms.any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }) load()
        else permissionLauncher.launch(perms)
    }

    fun decide(remove: Boolean) {
        if (index >= photos.size) return
        val p = photos[index]
        history = history + (p.uri to remove)
        if (remove) marked = marked + p.uri else kept = kept + p.uri
        index++
    }
    val current = photos.getOrNull(index)
    val totalBytes = photos.filter { it.uri in marked }.sumOf { it.size }

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("PicPick", fontWeight = FontWeight.Bold); Text("轻松整理你的相册", style = MaterialTheme.typography.labelSmall) } },
                    actions = {
                        IconButton(onClick = { dark = !dark }) { Icon(Icons.Default.DarkMode, "切换主题") }
                        IconButton(onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(context, { _, y, m, d ->
                                cal.set(y, m, d, 0, 0, 0); fromDate = cal.timeInMillis
                                cal.set(y, m, d, 23, 59, 59); toDate = cal.timeInMillis
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        }) { Icon(Icons.Default.DateRange, "日期筛选") }
                    }
                )
            },
            bottomBar = {
                Surface(tonalElevation = 3.dp) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("待删除 ${marked.size} 张", fontWeight = FontWeight.SemiBold)
                            Text("预计释放 ${formatBytes(totalBytes)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                val last = history.lastOrNull()
                                if (last != null) {
                                    history = history.dropLast(1); index = (index - 1).coerceAtLeast(0)
                                    if (last.second) marked = marked - last.first else kept = kept - last.first
                                }
                            }, enabled = history.isNotEmpty()) { Icon(Icons.Default.Undo, null); Spacer(Modifier.width(4.dp)); Text("撤销") }
                            Button(onClick = { showDelete = true }, enabled = marked.isNotEmpty()) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(4.dp)); Text("删除") }
                        }
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("已整理 ${index.coerceAtMost(photos.size)} / ${photos.size}", style = MaterialTheme.typography.labelLarge)
                    Text("保留 ${kept.size} · 删除 ${marked.size}", style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(progress = { if (photos.isEmpty()) 0f else index.toFloat() / photos.size }, Modifier.fillMaxWidth().padding(top = 8.dp))
                Spacer(Modifier.height(16.dp))
                when {
                    loading -> CircularProgressIndicator()
                    current != null -> {
                        Text(DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(current.date)), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            AnimatedContent(targetState = current.uri, transitionSpec = { slideInHorizontally { it } togetherWith slideOutHorizontally { -it } }, label = "photo") { uri ->
                                AsyncImage(model = uri, contentDescription = current.name, contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxWidth().fillMaxHeight().clip(RoundedCornerShape(24.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .pointerInput(uri) {
                                            var dx = 0f
                                            detectDragGestures(onDragEnd = { if (dx > 100) decide(false) else if (dx < -100) decide(true); dx = 0f }) { change, amount ->
                                                dx += amount.x; change.consume()
                                            }
                                        })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(current.name, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            OutlinedButton(onClick = { decide(true) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                                Icon(Icons.Default.Close, null); Spacer(Modifier.width(6.dp)); Text("左滑删除")
                            }
                            Button(onClick = { decide(false) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Favorite, null); Spacer(Modifier.width(6.dp)); Text("右滑保留")
                            }
                        }
                    }
                    photos.isEmpty() -> {
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.PhotoLibrary, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("还没有可整理的照片", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
                        Text("请授予照片访问权限，或调整日期筛选", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = { load() }, modifier = Modifier.padding(top = 16.dp)) { Text("重新加载") }
                        Spacer(Modifier.weight(1f))
                    }
                    else -> {
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.CheckCircle, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("本轮照片已整理完成", style = MaterialTheme.typography.titleLarge)
                        Text("你可以查看待删除数量，确认后批量处理。")
                        Spacer(Modifier.weight(1f))
                    }
                }
                message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(4.dp)) }
            }
        }
        if (showDelete) AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("确认删除照片？") },
            text = { Text("将从系统相册删除 ${marked.size} 张照片，预计释放 ${formatBytes(totalBytes)}。此操作需要系统授权，建议先确认。") },
            confirmButton = { TextButton(onClick = {
                showDelete = false
                try {
                    if (Build.VERSION.SDK_INT >= 30) {
                        val request = MediaStore.createDeleteRequest(resolver, marked.toList())
                        deleteLauncher.launch(IntentSenderRequest.Builder(request.intentSender).build())
                    } else message = "当前系统版本请在系统相册中完成删除"
                } catch (_: Exception) { message = "无法发起删除请求，请检查权限" }
            }) { Text("继续删除", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("取消") } }
        )
    }
}

fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "${bytes} B"
    bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
    bytes < 1024L * 1024L * 1024L -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}
