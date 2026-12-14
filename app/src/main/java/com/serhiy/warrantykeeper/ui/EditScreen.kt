package com.serhiy.warrantykeeper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.serhiy.warrantykeeper.data.DEFAULT_MONTHS
import com.serhiy.warrantykeeper.data.DEFAULT_REMINDER_DAYS
import com.serhiy.warrantykeeper.data.MAX_MONTHS
import com.serhiy.warrantykeeper.data.Warranty
import com.serhiy.warrantykeeper.data.WarrantyIcon
import com.serhiy.warrantykeeper.data.timeLeftText
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val DURATION_PRESETS = listOf(12 to "1 year", 24 to "2 years", 36 to "3 years", 60 to "5 years")
private val REMINDER_PRESETS = listOf(0, 7, 15, 30, 60)
private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditScreen(
    initial: Warranty?,
    onSave: (Warranty) -> Unit,
    onDelete: (Warranty) -> Unit,
    onBack: () -> Unit,
) {
    val today = rememberToday()
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var shop by rememberSaveable { mutableStateOf(initial?.shop ?: "") }
    var dateDay by rememberSaveable {
        mutableLongStateOf(initial?.purchaseEpochDay ?: LocalDate.now().toEpochDay())
    }
    var monthsText by rememberSaveable {
        mutableStateOf((initial?.warrantyMonths ?: DEFAULT_MONTHS).toString())
    }
    var reminderDays by rememberSaveable {
        mutableIntStateOf(initial?.reminderDays ?: DEFAULT_REMINDER_DAYS)
    }
    var iconKey by rememberSaveable { mutableStateOf(initial?.iconType ?: WarrantyIcon.DEFAULT.key) }
    var showPicker by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }

    val months = monthsText.toIntOrNull() ?: 0
    val monthsValid = months in 1..MAX_MONTHS
    val purchase = LocalDate.ofEpochDay(dateDay)
    val expiry = if (monthsValid) purchase.plusMonths(months.toLong()) else purchase
    val daysLeft = ChronoUnit.DAYS.between(today, expiry)
    val totalDays = ChronoUnit.DAYS.between(purchase, expiry).coerceAtLeast(1)
    val progress = (daysLeft.toFloat() / totalDays).coerceIn(0f, 1f)

    val dirty = if (initial == null) {
        name.isNotBlank() || shop.isNotBlank()
    } else {
        name != initial.name || shop != initial.shop || dateDay != initial.purchaseEpochDay ||
            months != initial.warrantyMonths || reminderDays != initial.reminderDays ||
            iconKey != initial.iconType
    }
    val requestBack = { if (dirty) confirmDiscard = true else onBack() }
    BackHandler(enabled = dirty) { confirmDiscard = true }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (initial == null) "New item" else "Warranty") },
                navigationIcon = {
                    IconButton(onClick = requestBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (initial != null) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { pad ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .consumeWindowInsets(pad)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier
                    .widthIn(max = MaxContentWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Progress ring with time left
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 8.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(150.dp),
                        strokeWidth = 14.dp,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (monthsValid && daysLeft >= 0) daysLeft.toString() else "0",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (monthsValid && daysLeft < 0) "expired" else "days left",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (monthsValid) {
                    Text(
                        "${timeLeftText(expiry, today)} · until ${expiry.formatMedium()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item name") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 1,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(16.dp),
                )
                OutlinedTextField(
                    value = shop,
                    onValueChange = { shop = it },
                    label = { Text("Shop") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(16.dp),
                )
                OutlinedButton(
                    onClick = { showPicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(Icons.Default.CalendarMonth, null)
                    Spacer(Modifier.size(8.dp))
                    Text("Purchased ${purchase.formatMedium()}")
                }

                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Warranty duration", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DURATION_PRESETS.forEach { (m, label) ->
                            FilterChip(
                                selected = months == m,
                                onClick = { monthsText = m.toString() },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = monthsText,
                        onValueChange = { monthsText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Months") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        isError = !monthsValid,
                        supportingText = if (!monthsValid) {
                            { Text("Enter 1 to $MAX_MONTHS months") }
                        } else null,
                    )
                }

                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Icon", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WarrantyIcon.entries.forEach { icon ->
                            FilterChip(
                                selected = iconKey == icon.key,
                                onClick = { iconKey = icon.key },
                                label = { Text(icon.label) },
                                leadingIcon = {
                                    Icon(icon.vector, null, Modifier.size(FilterChipDefaults.IconSize))
                                }
                            )
                        }
                    }
                }

                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Remind me", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        REMINDER_PRESETS.forEach { d ->
                            FilterChip(
                                selected = reminderDays == d,
                                onClick = { reminderDays = d },
                                label = { Text(if (d == 0) "Off" else "$d days before") }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onSave(
                            Warranty(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                shop = shop.trim(),
                                purchaseEpochDay = dateDay,
                                warrantyMonths = months,
                                reminderDays = reminderDays,
                                iconType = iconKey,
                            )
                        )
                    },
                    enabled = name.isNotBlank() && monthsValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) { Text("Save") }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateDay * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateDay = Math.floorDiv(it, MILLIS_PER_DAY) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (confirmDelete && initial != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete item?") },
            text = { Text("“${initial.name}” will be removed from the list.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete(initial) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Discard changes?") },
            text = { Text("Your changes have not been saved.") },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; onBack() }) { Text("Discard") }
            },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Keep editing") } }
        )
    }
}
