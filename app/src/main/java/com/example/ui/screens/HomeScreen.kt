package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ChallengeEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.TasbeehEntity
import com.example.ui.components.ArabicText
import com.example.ui.components.CircularTasbeehArc
import com.example.ui.components.IslamicDivider
import com.example.ui.components.IslamicPatternBackdrop
import com.example.ui.components.UrduText
import com.example.ui.components.formatCount
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLuminous
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    tasbeehat: List<TasbeehEntity>,
    activeTasbeeh: TasbeehEntity?,
    todayTotal: Long,
    dailyTarget: Long,
    lifetimeTotal: Long,
    todayLogs: List<DailyLogEntity>,
    primaryChallenge: ChallengeEntity?,
    onOpenMenu: () -> Unit,
    onStartTasbeeh: () -> Unit,
    onOpenTasbeeh: (Long) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenAllTasbeehat: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val completedTodayCount = tasbeehat.count { t ->
        val log = todayLogs.firstOrNull { it.tasbeehId == t.id }
        t.targetCount > 0 && (log?.count ?: 0L) >= t.targetCount
    }
    val dailyProgress = if (dailyTarget > 0) (todayTotal.toFloat() / dailyTarget.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedDailyProgress by animateFloatAsState(
        targetValue = dailyProgress,
        animationSpec = tween(550),
        label = "home_daily_progress"
    )
    val todayLabel = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())
    val categories = listOf("Astaghfar", "Tasbeeh", "Durood", "Zikr", "Asma-ul-Husna", "Custom")

    Box(modifier = Modifier.fillMaxSize()) {
        IslamicPatternBackdrop(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(228.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_banner_1797775332137),
                            contentDescription = "Noor-e-Tasbeeh Islamic arch banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            EmeraldDeep.copy(alpha = 0.90f),
                                            EmeraldDeep.copy(alpha = 0.58f),
                                            EmeraldDeep.copy(alpha = 0.30f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onOpenMenu,
                                        modifier = Modifier.testTag("home_menu_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Menu,
                                            contentDescription = stringResource(R.string.cd_open_menu),
                                            tint = GoldLuminous
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = Color.White,
                                            fontSize = 21.sp
                                        )
                                        Text(
                                            text = todayLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = onOpenHistory,
                                        modifier = Modifier.testTag("home_history_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = stringResource(R.string.cd_history),
                                            tint = Color.White.copy(alpha = 0.92f)
                                        )
                                    }
                                    IconButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier.testTag("home_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = stringResource(R.string.cd_settings),
                                            tint = Color.White.copy(alpha = 0.92f)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    ArabicText(
                                        text = "بِسْمِ اللّٰهِ",
                                        fontSize = 20.sp,
                                        color = GoldLuminous,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Start
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatCount(todayTotal),
                                        style = MaterialTheme.typography.displayMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "of ${formatCount(dailyTarget)} daily Zikr",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = onStartTasbeeh,
                                        modifier = Modifier.testTag("start_tasbeeh_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GoldAntique,
                                            contentColor = EmeraldDeep
                                        ),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.start_tasbeeh),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                CircularTasbeehArc(
                                    progress = animatedDailyProgress,
                                    modifier = Modifier.size(96.dp),
                                    trackColor = Color.White.copy(alpha = 0.22f),
                                    progressColor = GoldLuminous,
                                    strokeWidth = 10f,
                                    showBeadTicks = false
                                ) {
                                    Text(
                                        text = "${(animatedDailyProgress * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricMiniCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenProgress)
                            .testTag("home_lifetime_card"),
                        icon = Icons.Rounded.AllInclusive,
                        label = "Lifetime Zikr",
                        value = formatCount(lifetimeTotal)
                    )
                    MetricMiniCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenProgress)
                            .testTag("home_completed_card"),
                        icon = Icons.Rounded.CheckCircle,
                        label = "Completed Today",
                        value = "$completedTodayCount Tasbeeh"
                    )
                }
            }

            // Current Active Tasbeeh Card
            if (activeTasbeeh != null) {
                item {
                    val activeProgress = if (activeTasbeeh.targetCount > 0) {
                        (activeTasbeeh.currentCount.toFloat() / activeTasbeeh.targetCount.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTasbeeh(activeTasbeeh.id) }
                            .testTag("home_active_tasbeeh_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.TouchApp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "ACTIVE TASBEEH",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = activeTasbeeh.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Text(
                                    text = formatCount(activeTasbeeh.currentCount),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (activeTasbeeh.arabicText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                ArabicText(
                                    text = activeTasbeeh.arabicText,
                                    fontSize = if (activeTasbeeh.arabicText.length > 70) 18.sp else 26.sp,
                                    maxLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (activeTasbeeh.urduMeaning.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                UrduText(
                                    text = activeTasbeeh.urduMeaning,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (activeTasbeeh.targetCount > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { activeProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Target: ${formatCount(activeTasbeeh.targetCount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${(activeProgress * 100).toInt()}% • Tap to continue",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 100,000 Zikr Challenge Section
            item {
                val challenge = primaryChallenge
                val target = challenge?.targetCount ?: 100_000L
                val completed = challenge?.completedCount ?: 0L
                val remaining = (target - completed).coerceAtLeast(0L)
                val pct = if (target > 0) (completed.toDouble() / target.toDouble() * 100.0) else 0.0
                val progress = (pct / 100.0).toFloat().coerceIn(0f, 1f)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenChallenge)
                        .testTag("home_challenge_card"),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(EmeraldDeep, EmeraldMedium)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularTasbeehArc(
                                progress = progress,
                                modifier = Modifier.size(82.dp),
                                trackColor = Color.White.copy(alpha = 0.2f),
                                progressColor = GoldLuminous,
                                strokeWidth = 10f,
                                showBeadTicks = false
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f%%", pct.coerceAtMost(999.9)),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldLuminous
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = GoldLuminous,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "100,000 ZIKR CHALLENGE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLuminous
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = challenge?.title ?: "Start a One Lakh Challenge",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formatCount(completed)} completed • ${formatCount(remaining)} left",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = GoldLuminous
                            )
                        }
                    }
                }
            }

            // Categories Quick Access
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tasbeeh Categories",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = onOpenAllTasbeehat,
                            modifier = Modifier.testTag("home_view_all_tasbeehat")
                        ) {
                            Text("View All")
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(categories) { category ->
                            val countInCat = tasbeehat.count { it.category == category }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenCategory(category) }
                                    .testTag("home_category_${category.lowercase()}"),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 1.dp,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$countInCat items",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Ornamental divider + Today's Completed/Recited Tasbeehat
            item {
                IslamicDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Quick Start Zikr",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(tasbeehat.take(5), key = { it.id }) { item ->
                val todayCount = todayLogs.firstOrNull { it.tasbeehId == item.id }?.count ?: 0L
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTasbeeh(item.id) }
                        .testTag("home_quick_tasbeeh_${item.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = androidx.compose.foundation.BorderStroke(
                        0.75.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Today: ${formatCount(todayCount)} • Lifetime: ${formatCount(item.lifetimeCount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ArabicText(
                            text = item.arabicText,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun MetricMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = androidx.compose.foundation.BorderStroke(
            0.75.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
