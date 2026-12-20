package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ChallengeEntity
import com.example.data.local.TasbeehEntity
import com.example.ui.components.ArabicText
import com.example.ui.components.CircularTasbeehArc
import com.example.ui.components.IslamicPatternBackdrop
import com.example.ui.components.RubElHizbIcon
import com.example.ui.components.UrduText
import com.example.ui.components.formatCount
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLuminous

@Composable
fun CounterScreen(
    tasbeehat: List<TasbeehEntity>,
    activeTasbeeh: TasbeehEntity?,
    linkedChallenge: ChallengeEntity?,
    todayTotal: Long,
    undoAvailableCount: Int,
    isPaused: Boolean,
    keepScreenOn: Boolean,
    onTapCount: () -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onTogglePause: () -> Unit,
    onSwitchTasbeeh: (Long) -> Unit,
    onOpenChallenge: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view, keepScreenOn, isPaused) {
        val original = view.keepScreenOn
        view.keepScreenOn = keepScreenOn && !isPaused
        onDispose { view.keepScreenOn = original }
    }

    var showResetConfirm by remember { mutableStateOf(false) }
    var showSwitcher by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed && !isPaused) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "counter_button_scale"
    )

    val count = activeTasbeeh?.currentCount ?: 0L
    val target = activeTasbeeh?.targetCount ?: 0L
    val ringProgress = when {
        linkedChallenge != null && linkedChallenge.targetCount > 0 ->
            (linkedChallenge.completedCount.toFloat() / linkedChallenge.targetCount.toFloat()).coerceIn(0f, 1f)
        target > 0 -> (count.toFloat() / target.toFloat()).coerceIn(0f, 1f)
        else -> ((count % 33L).toFloat() / 33f)
    }
    val animatedArc by animateFloatAsState(
        targetValue = ringProgress,
        animationSpec = tween(220),
        label = "counter_ring_progress"
    )

    val tapCd = stringResource(R.string.cd_counter_tap)

    Box(modifier = Modifier.fillMaxSize()) {
        IslamicPatternBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Tasbeeh Switcher Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clickable { showSwitcher = true }
                            .testTag("counter_switcher_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = activeTasbeeh?.name ?: "Select Tasbeeh",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSwitcher,
                        onDismissRequest = { showSwitcher = false }
                    ) {
                        tasbeehat.forEach { t ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(t.name, style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            "Count: ${formatCount(t.currentCount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    showSwitcher = false
                                    onSwitchTasbeeh(t.id)
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Today: ${formatCount(todayTotal)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Linked Challenge Pill
            if (linkedChallenge != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clickable(onClick = onOpenChallenge)
                        .testTag("counter_challenge_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${linkedChallenge.title}: ${formatCount(linkedChallenge.completedCount)} / ${formatCount(linkedChallenge.targetCount)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Selected Tasbeeh Arabic + Urdu Meaning Card
            if (activeTasbeeh != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (activeTasbeeh.arabicText.isNotBlank()) {
                            ArabicText(
                                text = activeTasbeeh.arabicText,
                                fontSize = if (activeTasbeeh.arabicText.length > 80) 19.sp else 30.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (activeTasbeeh.urduTransliteration.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            UrduText(
                                text = activeTasbeeh.urduTransliteration,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (activeTasbeeh.urduMeaning.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            UrduText(
                                text = activeTasbeeh.urduMeaning,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Giant Circular Smart Counter Button with Bead Arc
            CircularTasbeehArc(
                progress = animatedArc,
                modifier = Modifier.size(276.dp),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                progressColor = if (isPaused) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.secondary,
                strokeWidth = 18f,
                showBeadTicks = true
            ) {
                Box(
                    modifier = Modifier
                        .size(214.dp)
                        .scale(buttonScale)
                        .shadow(elevation = if (isPaused) 2.dp else 12.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(
                            if (isPaused) {
                                Brush.radialGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                    )
                                )
                            } else {
                                Brush.radialGradient(
                                    listOf(EmeraldMedium, EmeraldDeep)
                                )
                            }
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(color = GoldLuminous),
                            role = Role.Button,
                            onClick = onTapCount
                        )
                        .semantics { contentDescription = tapCd }
                        .testTag("digital_counter_tap_button"),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle inner golden ring
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .clip(CircleShape)
                            .background(Color.Transparent)
                    ) {
                        RubElHizbIcon(
                            modifier = Modifier
                                .size(130.dp)
                                .align(Alignment.Center),
                            tint = (if (isPaused) Color.White else GoldLuminous).copy(alpha = 0.12f),
                            strokeWidth = 2f
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedContent(
                            targetState = count,
                            transitionSpec = {
                                fadeIn(tween(90)) togetherWith fadeOut(tween(90))
                            },
                            label = "counter_digit_anim"
                        ) { displayedCount ->
                            Text(
                                text = formatCount(displayedCount),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = when {
                                        displayedCount >= 100_000 -> 36.sp
                                        displayedCount >= 10_000 -> 42.sp
                                        else -> 50.sp
                                    },
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isPaused) "PAUSED" else "TAP TO COUNT",
                            style = MaterialTheme.typography.labelMedium,
                            letterSpacing = 1.6.sp,
                            color = if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant else GoldLuminous
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Progress Bar Section
            if (target > 0) {
                val pct = ((count.toFloat() / target.toFloat()) * 100f).coerceIn(0f, 100f)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Target: ${formatCount(target)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(java.util.Locale.US, "%.0f%% • Lifetime %s", pct, formatCount(activeTasbeeh?.lifetimeCount ?: 0L)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = GoldAntique,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            } else {
                Text(
                    text = "Lifetime total: ${formatCount(activeTasbeeh?.lifetimeCount ?: 0L)} • Auto-saved offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Undo • Pause/Resume • Reset controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton(
                        onClick = onUndo,
                        enabled = undoAvailableCount > 0,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("counter_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = stringResource(R.string.cd_undo)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (undoAvailableCount > 0) "Undo" else "Undo",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        onClick = onTogglePause,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaused) GoldAntique else MaterialTheme.colorScheme.primary,
                            contentColor = if (isPaused) EmeraldDeep else MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .widthIn(min = 132.dp)
                            .testTag("counter_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (isPaused) stringResource(R.string.cd_resume) else stringResource(R.string.cd_pause)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPaused) "Resume" else "Pause", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isPaused) "Tap to resume" else "Always auto-saving",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton(
                        onClick = { showResetConfirm = true },
                        enabled = count > 0L,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("counter_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_reset)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Current Counter?") },
            text = {
                Text(
                    "Reset \"${activeTasbeeh?.name ?: "Tasbeeh"}\" current count from ${formatCount(count)} back to 0? Your lifetime total and daily history records will remain safely preserved."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onReset()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) { Text("Reset") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
