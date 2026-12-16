package com.argitt.app

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

enum class ArgittTheme(val label: String) {
    AERO("Aero"),
    NY_AERO("Новогодний Aero"),
    MATERIAL("Material You"),
    NY_MATERIAL("Новогодний Material You"),
    LIQUID("Liquid Glass")
}

object BetaIcons {
    @DrawableRes val likeOn = R.drawable.ic_like_active
    @DrawableRes val likeOff = R.drawable.ic_like_inactive
    @DrawableRes val comment = R.drawable.ic_comment
    @DrawableRes val download = R.drawable.ic_download_nowm
    @DrawableRes val news = R.drawable.ic_news
    @DrawableRes val add = R.drawable.ic_add_video
    @DrawableRes val badgeCreator = R.drawable.badge_creator
}

data class BetaVideo(
    val uri: Uri,
    val author: String = "@kto_to",
    val title: String = "Тестовый ролик в Argitt Beta 0.1",
    val baseLikes: Int = 1
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ArgittBeta01Screen()
            }
        }
    }
}

@Composable
fun ArgittBeta01Screen() {
    val context = LocalContext.current
    var currentTheme by remember { mutableStateOf(ArgittTheme.AERO) }
    var showNewsDialog by remember { mutableStateOf(false) }
    var showThemeMenu by remember { mutableStateOf(false) }
    val videos = remember { mutableStateListOf<BetaVideo>() }
    val pagerState = rememberPagerState(pageCount = { maxOf(1, videos.size) })

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { videos.add(BetaVideo(uri = it)) }
    }

    val panelBg = when (currentTheme) {
        ArgittTheme.AERO -> Color(0xBB0D47A1)
        ArgittTheme.NY_AERO -> Color(0xBB006064)
        ArgittTheme.MATERIAL -> Color(0xFF252830)
        ArgittTheme.NY_MATERIAL -> Color(0xFF1B3320)
        ArgittTheme.LIQUID -> Color(0x33FFFFFF)
    }

    val borderStroke = when (currentTheme) {
        ArgittTheme.AERO -> BorderStroke(1.5.dp, Color(0xFF80D8FF))
        ArgittTheme.NY_AERO -> BorderStroke(1.5.dp, Color.White)
        ArgittTheme.MATERIAL -> null
        ArgittTheme.NY_MATERIAL -> BorderStroke(1.dp, Color(0xFFFFB74D))
        ArgittTheme.LIQUID -> BorderStroke(1.dp, Color(0x77FFFFFF))
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (videos.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Argitt", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("Beta 0.1 • Тема: ${currentTheme.label}", color = Color.LightGray, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { picker.launch("video/*") }) {
                    Text("Загрузить первое видео")
                }
            }
        } else {
            VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                BetaVideoPage(
                    video = videos[page],
                    isPlaying = pagerState.currentPage == page,
                    theme = currentTheme,
                    panelBg = panelBg,
                    borderStroke = borderStroke,
                    onDownloadClick = {
                        Toast.makeText(context, "Сохранение без водянки (Beta 0.1)", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { showThemeMenu = true },
                color = panelBg,
                shape = RoundedCornerShape(20.dp),
                border = borderStroke
            ) {
                Text(
                    text = "Стиль: ${currentTheme.label}",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            DropdownMenu(expanded = showThemeMenu, onDismissRequest = { showThemeMenu = false }) {
                ArgittTheme.entries.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.label) },
                        onClick = {
                            currentTheme = item
                            showThemeMenu = false
                        }
                    )
                }
            }

            Surface(
                onClick = { showNewsDialog = true },
                color = panelBg,
                shape = CircleShape,
                border = borderStroke
            ) {
                Image(
                    painter = painterResource(id = BetaIcons.news),
                    contentDescription = "Новости",
                    modifier = Modifier.size(40.dp).padding(8.dp)
                )
            }
        }

        Surface(
            onClick = { picker.launch("video/*") },
            color = panelBg,
            shape = CircleShape,
            border = borderStroke,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp)
        ) {
            Image(
                painter = painterResource(id = BetaIcons.add),
                contentDescription = "Добавить",
                modifier = Modifier.size(54.dp).padding(12.dp)
            )
        }

        if (showNewsDialog) {
            AlertDialog(
                onDismissRequest = { showNewsDialog = false },
                title = { Text("Новости Argitt • Beta 0.1") },
                text = {
                    Text(
                        "• Запущен базовый плеер\n" +
                        "• Добавлены 5 отдельных тем оформления\n" +
                        "• Подключены авторские иконки и значок «кто-то»"
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showNewsDialog = false }) { Text("Понял") }
                }
            )
        }
    }
}
@Composable
fun BetaVideoPage(
    video: BetaVideo,
    isPlaying: Boolean,
    theme: ArgittTheme,
    panelBg: Color,
    borderStroke: BorderStroke?,
    onDownloadClick: () -> Unit
) {
    val context = LocalContext.current
    var liked by remember { mutableStateOf(false) }

    val player = remember(video.uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(video.uri))
            repeatMode = ExoPlayer.REPEAT_MODE_ONE
            prepare()
        }
    }

    LaunchedEffect(isPlaying) { player.playWhenReady = isPlaying }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable { player.playWhenReady = !player.playWhenReady }
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 95.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArgittActionBtn(
                iconRes = if (liked) BetaIcons.likeOn else BetaIcons.likeOff,
                theme = theme,
                panelBg = panelBg,
                borderStroke = borderStroke,
                onClick = { liked = !liked }
            )
            Text("${video.baseLikes + if (liked) 1 else 0}", color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))

            ArgittActionBtn(
                iconRes = BetaIcons.comment,
                theme = theme,
                panelBg = panelBg,
                borderStroke = borderStroke,
                onClick = { Toast.makeText(context, "Комменты скоро в Beta 0.2", Toast.LENGTH_SHORT).show() }
            )
            Spacer(Modifier.height(14.dp))

            ArgittActionBtn(
                iconRes = BetaIcons.download,
                theme = theme,
                panelBg = panelBg,
                borderStroke = borderStroke,
                onClick = onDownloadClick
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 90.dp, end = 80.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(video.author, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.width(6.dp))
                Image(
                    painter = painterResource(id = BetaIcons.badgeCreator),
                    contentDescription = "кто-то",
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(video.title, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
        }
    }
}

@Composable
fun ArgittActionBtn(
    @DrawableRes iconRes: Int,
    theme: ArgittTheme,
    panelBg: Color,
    borderStroke: BorderStroke?,
    onClick: () -> Unit
) {
    val isAero = theme == ArgittTheme.AERO || theme == ArgittTheme.NY_AERO
    Surface(
        onClick = onClick,
        color = panelBg,
        shape = CircleShape,
        border = borderStroke,
        modifier = Modifier.size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isAero) {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                            )
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(26.dp).clip(CircleShape)
            )
        }
    }
}
