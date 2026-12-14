package com.serhiy.warrantykeeper.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.serhiy.warrantykeeper.data.Warranty
import com.serhiy.warrantykeeper.data.WarrantyIcon
import com.serhiy.warrantykeeper.data.daysLeft
import com.serhiy.warrantykeeper.data.expiryDate
import com.serhiy.warrantykeeper.data.isExpired
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private enum class Filter { ALL, EXPIRING, EXPIRED }

private const val EXPIRING_DAYS = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    items: List<Warranty>,
    snackbar: SnackbarHostState,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    val today = rememberToday()
    var filter by rememberSaveable { mutableStateOf(Filter.ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val active = remember(items, today) { items.filter { !it.isExpired(today) } }
    val expiring = remember(active, today) { active.filter { it.daysLeft(today) <= EXPIRING_DAYS } }
    val expired = remember(items, today) { items.filter { it.isExpired(today) } }

    val shown = remember(items, today, filter, query) {
        val base = when (filter) {
            Filter.ALL -> items
            Filter.EXPIRING -> expiring
            Filter.EXPIRED -> expired
        }
        base.filter {
            query.isBlank() || it.name.contains(query, ignoreCase = true) ||
                it.shop.contains(query, ignoreCase = true)
        }.sortedWith(
            // active first (soonest expiry on top), then expired (most recently expired on top)
            compareBy<Warranty>(
                { it.isExpired(today) },
                { if (it.isExpired(today)) -it.expiryDate().toEpochDay() else it.expiryDate().toEpochDay() }
            )
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = { Text("Warranty keeper", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Export to CSV") },
                            leadingIcon = { Icon(Icons.Default.FileDownload, null) },
                            onClick = { menuOpen = false; onExport() }
                        )
                        DropdownMenuItem(
                            text = { Text("Import from CSV") },
                            leadingIcon = { Icon(Icons.Default.FileUpload, null) },
                            onClick = { menuOpen = false; onImport() }
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { pad ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = MaxContentWidth),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = pad.calculateTopPadding(),
                    end = 16.dp,
                    bottom = pad.calculateBottomPadding() + 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SummaryCard(activeCount = active.size, expiringCount = expiring.size)
                }
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search by item or shop") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filter == Filter.ALL,
                            onClick = { filter = Filter.ALL },
                            label = { Text("All ${items.size}") }
                        )
                        FilterChip(
                            selected = filter == Filter.EXPIRING,
                            onClick = { filter = Filter.EXPIRING },
                            label = { Text("Expiring ${expiring.size}") }
                        )
                        FilterChip(
                            selected = filter == Filter.EXPIRED,
                            onClick = { filter = Filter.EXPIRED },
                            label = { Text("Expired ${expired.size}") }
                        )
                    }
                }
                items(shown, key = { it.id }) { w ->
                    WarrantyCard(w, today) { onOpen(w.id) }
                }
                if (shown.isEmpty()) {
                    item {
                        Text(
                            text = if (items.isEmpty()) "No items yet.\nTap Add to save your first purchase."
                            else "Nothing here.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(activeCount: Int, expiringCount: Int) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "COVERED RIGHT NOW",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.5.sp,
                )
                Text(
                    "$activeCount ${if (activeCount == 1) "item" else "items"}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    if (expiringCount == 0) "Nothing ends in the next $EXPIRING_DAYS days."
                    else "$expiringCount ending in the next $EXPIRING_DAYS days.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Icon(Icons.Default.VerifiedUser, null, Modifier.size(56.dp))
        }
    }
}

@Composable
private fun WarrantyCard(w: Warranty, today: LocalDate, onClick: () -> Unit) {
    val expired = w.isExpired(today)
    val (big, small) = remainingLabel(w, today)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (expired) MaterialTheme.colorScheme.surfaceVariant else Ink),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    WarrantyIcon.fromKey(w.iconType).vector, null,
                    tint = if (expired) MaterialTheme.colorScheme.onSurfaceVariant else Lime
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                // The name can be long: no line limit, it simply wraps.
                Text(
                    w.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                val sub = buildString {
                    if (w.shop.isNotBlank()) append(w.shop).append(" · ")
                    append(if (expired) "ended " else "ends ")
                    append(w.expiryDate().formatMedium())
                }
                Text(
                    sub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.widthIn(min = 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    big,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (expired) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    small,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun remainingLabel(w: Warranty, today: LocalDate): Pair<String, String> {
    val d = w.daysLeft(today)
    return when {
        d < 0 -> "–" to "expired"
        d <= 60 -> d.toString() to (if (d == 1L) "day left" else "days left")
        else -> ChronoUnit.MONTHS.between(today, w.expiryDate()).toString() to "mo left"
    }
}
