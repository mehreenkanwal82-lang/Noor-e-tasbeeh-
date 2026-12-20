package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TasbeehEntity
import com.example.ui.components.ArabicText
import com.example.ui.components.UrduText
import com.example.ui.components.formatCount
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehatScreen(
    tasbeehat: List<TasbeehEntity>,
    initialCategory: String = "All",
    onSelectTasbeeh: (Long) -> Unit,
    onAddCustom: (
        name: String,
        arabic: String,
        urduTranslit: String,
        urduMeaning: String,
        target: Long,
        targetDate: String?
    ) -> Unit,
    onUpdateTasbeeh: (TasbeehEntity) -> Unit,
    onDeleteCustom: (TasbeehEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTasbeeh by remember { mutableStateOf<TasbeehEntity?>(null) }
    var deletingTasbeeh by remember { mutableStateOf<TasbeehEntity?>(null) }

    val categories = listOf("All", "Istighfar", "Tasbeeh", "Durood", "Zikr", "Asma-ul-Husna", "Custom")

    val filtered = remember(tasbeehat, searchQuery, selectedCategory) {
        tasbeehat.filter { t ->
            val catOk = selectedCategory == "All" || t.category == selectedCategory
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val queryOk = q.isEmpty() ||
                t.name.lowercase(Locale.ROOT).contains(q) ||
                t.arabicText.contains(q) ||
                t.urduMeaning.contains(q) ||
                t.urduTransliteration.contains(q)
            catOk && queryOk
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("All Tasbeehat", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${tasbeehat.size} recitations available offline",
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
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Custom Tasbeeh") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_custom_tasbeeh_fab")
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .widthIn(max = 720.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Arabic, Urdu, or name...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("tasbeeh_search_input")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("filter_chip_${cat.lowercase()}")
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (selectedCategory == "Custom") "No custom Tasbeeh yet" else "No matching Tasbeeh found",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap '+ Custom Tasbeeh' below to add your own recitation and personal target.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        TasbeehCategoryCard(
                            tasbeeh = item,
                            onClick = { onSelectTasbeeh(item.id) },
                            onEdit = { editingTasbeeh = item },
                            onDelete = { deletingTasbeeh = item }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        TasbeehFormDialog(
            title = "Add Custom Tasbeeh",
            existing = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, arabic, translit, meaning, target, targetDate ->
                onAddCustom(name, arabic, translit, meaning, target, targetDate)
                showAddDialog = false
            }
        )
    }

    editingTasbeeh?.let { current ->
        TasbeehFormDialog(
            title = if (current.isCustom) "Edit Custom Tasbeeh" else "Edit Target",
            existing = current,
            onDismiss = { editingTasbeeh = null },
            onSave = { name, arabic, translit, meaning, target, targetDate ->
                onUpdateTasbeeh(
                    current.copy(
                        name = if (current.isCustom) name else current.name,
                        arabicText = if (current.isCustom) arabic else current.arabicText,
                        urduTransliteration = if (current.isCustom) translit else current.urduTransliteration,
                        urduMeaning = if (current.isCustom) meaning else current.urduMeaning,
                        targetCount = target,
                        targetDateIso = targetDate?.takeIf { it.isNotBlank() }
                    )
                )
                editingTasbeeh = null
            }
        )
    }

    deletingTasbeeh?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingTasbeeh = null },
            title = { Text("Delete Custom Tasbeeh?") },
            text = {
                Text("Remove \"${target.name}\"? Your other Tasbeehat and records will not be affected.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCustom(target)
                        deletingTasbeeh = null
                    },
                    modifier = Modifier.testTag("confirm_delete_tasbeeh")
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingTasbeeh = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TasbeehCategoryCard(
    tasbeeh: TasbeehEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (tasbeeh.targetCount > 0) {
        (tasbeeh.currentCount.toFloat() / tasbeeh.targetCount.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val percentInt = (progress * 100).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("tasbeeh_card_${tasbeeh.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tasbeeh.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (tasbeeh.targetDateIso != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Due ${tasbeeh.targetDateIso}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tasbeeh.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_tasbeeh_${tasbeeh.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_tasbeeh),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (tasbeeh.isCustom) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_tasbeeh_${tasbeeh.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.cd_delete_tasbeeh),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (tasbeeh.arabicText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                ArabicText(
                    text = tasbeeh.arabicText,
                    fontSize = if (tasbeeh.arabicText.length > 80) 18.sp else 26.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (tasbeeh.urduTransliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                UrduText(
                    text = tasbeeh.urduTransliteration,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (tasbeeh.urduMeaning.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                UrduText(
                    text = tasbeeh.urduMeaning,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (tasbeeh.targetCount > 0) {
                            "${formatCount(tasbeeh.currentCount)} / ${formatCount(tasbeeh.targetCount)}"
                        } else {
                            "Count: ${formatCount(tasbeeh.currentCount)}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Lifetime: ${formatCount(tasbeeh.lifetimeCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (tasbeeh.targetCount > 0) "$percentInt%" else "Count",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            if (tasbeeh.targetCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun TasbeehFormDialog(
    title: String,
    existing: TasbeehEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        arabic: String,
        translit: String,
        meaning: String,
        target: Long,
        targetDate: String?
    ) -> Unit
) {
    val isFullEdit = existing == null || existing.isCustom
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var arabic by remember { mutableStateOf(existing?.arabicText ?: "") }
    var translit by remember { mutableStateOf(existing?.urduTransliteration ?: "") }
    var meaning by remember { mutableStateOf(existing?.urduMeaning ?: "") }
    var targetText by remember { mutableStateOf((existing?.targetCount ?: 100L).toString()) }
    var targetDate by remember { mutableStateOf(existing?.targetDateIso ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isFullEdit) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tasbeeh name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_tasbeeh_name_input")
                    )
                    OutlinedTextField(
                        value = arabic,
                        onValueChange = { arabic = it },
                        label = { Text("Arabic text (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = translit,
                        onValueChange = { translit = it },
                        label = { Text("Urdu transliteration (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = meaning,
                        onValueChange = { meaning = it },
                        label = { Text("Urdu meaning") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = existing.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Personal target (0 for unlimited)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_tasbeeh_target_input")
                )
                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it },
                    label = { Text("Target date (optional, YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedTarget = targetText.toLongOrNull() ?: 0L
                    onSave(name, arabic, translit, meaning, parsedTarget, targetDate.trim().ifBlank { null })
                },
                enabled = !isFullEdit || name.isNotBlank(),
                modifier = Modifier.testTag("save_tasbeeh_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
