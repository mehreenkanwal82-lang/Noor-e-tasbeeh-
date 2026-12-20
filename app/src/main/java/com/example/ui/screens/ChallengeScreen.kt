package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ChallengeEntity
import com.example.data.local.TasbeehEntity
import com.example.ui.components.ArabicText
import com.example.ui.components.CircularTasbeehArc
import com.example.ui.components.formatCount
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLuminous
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(
    challenges: List<ChallengeEntity>,
    tasbeehat: List<TasbeehEntity>,
    onContinueChallenge: (ChallengeEntity) -> Unit,
    onCreateChallenge: (TasbeehEntity, Long, String) -> Unit,
    onDeleteChallenge: (ChallengeEntity) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var challengeToDelete by remember { mutableStateOf<ChallengeEntity?>(null) }

    val featured = challenges.firstOrNull { it.isActive && !it.isCompleted } ?: challenges.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("100,000 Zikr Challenge", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "One Lakh Tasbeeh dedication tracker",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("New Challenge") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("create_challenge_fab")
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (featured != null) {
                item {
                    val tasbeeh = tasbeehat.firstOrNull { it.id == featured.tasbeehId }
                    val remaining = (featured.targetCount - featured.completedCount).coerceAtLeast(0L)
                    val pctRaw = if (featured.targetCount > 0) {
                        featured.completedCount.toDouble() / featured.targetCount.toDouble() * 100.0
                    } else 0.0
                    val ringProgress by animateFloatAsState(
                        targetValue = (pctRaw / 100.0).toFloat().coerceIn(0f, 1f),
                        animationSpec = tween(550),
                        label = "challenge_ring"
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_challenge_banner_1797775348916),
                                contentDescription = "Geometric mandala banner for 100K Zikr Challenge",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                EmeraldDeep.copy(alpha = 0.78f),
                                                EmeraldDeep.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (featured.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = GoldLuminous,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (featured.isCompleted) "TARGET COMPLETED • MASHAALLAH" else "FEATURED CHALLENGE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldLuminous
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = featured.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                if (tasbeeh != null && tasbeeh.arabicText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    ArabicText(
                                        text = tasbeeh.arabicText,
                                        fontSize = if (tasbeeh.arabicText.length > 70) 17.sp else 24.sp,
                                        color = GoldLuminous,
                                        maxLines = 2
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                CircularTasbeehArc(
                                    progress = ringProgress,
                                    modifier = Modifier.size(186.dp),
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                    progressColor = GoldLuminous,
                                    strokeWidth = 18f,
                                    showBeadTicks = true
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = String.format(Locale.US, "%.2f%%", pctRaw),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = GoldLuminous,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formatCount(featured.completedCount),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "of ${formatCount(featured.targetCount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ChallengeStatBox(
                                        label = "Target",
                                        value = formatCount(featured.targetCount),
                                        modifier = Modifier.weight(1f)
                                    )
                                    ChallengeStatBox(
                                        label = "Completed",
                                        value = formatCount(featured.completedCount),
                                        modifier = Modifier.weight(1f)
                                    )
                                    ChallengeStatBox(
                                        label = "Remaining",
                                        value = formatCount(remaining),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { onContinueChallenge(featured) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldAntique,
                                        contentColor = EmeraldDeep
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("continue_featured_challenge_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (featured.isCompleted) "Continue Beyond Target" else "Continue Counting",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Start Your First 100,000 Challenge", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Choose any Tasbeeh with a goal of 10,000, 50,000, or 100,000 repetitions and track every tap automatically.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(onClick = { showCreateDialog = true }) {
                                Text("Create Challenge")
                            }
                        }
                    }
                }
            }

            if (challenges.isNotEmpty()) {
                item {
                    Text(
                        text = "All Challenges (${challenges.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(challenges, key = { it.id }) { ch ->
                    val t = tasbeehat.firstOrNull { it.id == ch.tasbeehId }
                    val remaining = (ch.targetCount - ch.completedCount).coerceAtLeast(0L)
                    val pct = if (ch.targetCount > 0) ch.completedCount.toDouble() / ch.targetCount.toDouble() * 100.0 else 0.0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onContinueChallenge(ch) }
                            .testTag("challenge_row_${ch.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ch.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${t?.name ?: "Tasbeeh"} • ${if (ch.isCompleted) "Completed" else "Active"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (ch.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { challengeToDelete = ch },
                                    modifier = Modifier.testTag("delete_challenge_${ch.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete challenge",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${formatCount(ch.completedCount)} / ${formatCount(ch.targetCount)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2f%% • %s left", pct, formatCount(remaining)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog && tasbeehat.isNotEmpty()) {
        CreateChallengeDialog(
            tasbeehat = tasbeehat,
            onDismiss = { showCreateDialog = false },
            onCreate = { selected, target, title ->
                onCreateChallenge(selected, target, title)
                showCreateDialog = false
            }
        )
    }

    challengeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { challengeToDelete = null },
            title = { Text("Remove Challenge?") },
            text = { Text("Remove \"${target.title}\"? Your individual Tasbeeh counts and daily history remain saved.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteChallenge(target)
                    challengeToDelete = null
                }) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { challengeToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChallengeStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun CreateChallengeDialog(
    tasbeehat: List<TasbeehEntity>,
    onDismiss: () -> Unit,
    onCreate: (TasbeehEntity, Long, String) -> Unit
) {
    var selectedTasbeeh by remember { mutableStateOf(tasbeehat.first()) }
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedTarget by remember { mutableLongStateOf(100_000L) }
    var customTargetText by remember { mutableStateOf("100000") }
    var titleText by remember { mutableStateOf("") }
    val presets = listOf(10_000L to "10K", 50_000L to "50K", 100_000L to "100K")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Zikr Challenge", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Select Tasbeeh", style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(selectedTasbeeh.name, modifier = Modifier.weight(1f))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        tasbeehat.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.name) },
                                onClick = {
                                    selectedTasbeeh = t
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Target Presets", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { (value, label) ->
                        FilterChip(
                            selected = selectedTarget == value,
                            onClick = {
                                selectedTarget = value
                                customTargetText = value.toString()
                            },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = customTargetText,
                    onValueChange = {
                        val digits = it.filter { ch -> ch.isDigit() }
                        customTargetText = digits
                        digits.toLongOrNull()?.let { v -> selectedTarget = v }
                    },
                    label = { Text("Target repetitions") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Challenge title (optional)") },
                    placeholder = { Text("${formatCount(selectedTarget)} ${selectedTasbeeh.name}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = (customTargetText.toLongOrNull() ?: selectedTarget).coerceAtLeast(1L)
                    onCreate(selectedTasbeeh, target, titleText)
                },
                modifier = Modifier.testTag("confirm_create_challenge")
            ) { Text("Start Challenge") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
