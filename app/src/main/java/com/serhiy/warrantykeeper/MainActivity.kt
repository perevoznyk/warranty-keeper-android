package com.serhiy.warrantykeeper

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.serhiy.warrantykeeper.ui.EditScreen
import com.serhiy.warrantykeeper.ui.ListScreen
import com.serhiy.warrantykeeper.ui.WarrantyTheme
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WarrantyTheme {
                WarrantyKeeperRoot()
            }
        }
    }
}

private const val SCREEN_LIST = -1L
private const val SCREEN_NEW = 0L   // any value > 0 is the id of the item being edited

@Composable
private fun WarrantyKeeperRoot(vm: WarrantyViewModel = viewModel()) {
    val context = LocalContext.current
    val items by vm.items.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableLongStateOf(SCREEN_LIST) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* if denied, reminders are simply not shown */ }

    // Asked only when the user saves an item that has a reminder (Android 13+).
    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) scope.launch { snackbar.showSnackbar(vm.exportCsv(uri)) }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch { snackbar.showSnackbar(vm.importCsv(uri)) }
    }

    BackHandler(enabled = screen != SCREEN_LIST) { screen = SCREEN_LIST }

    if (screen == SCREEN_LIST) {
        ListScreen(
            items = items,
            snackbar = snackbar,
            onAdd = { screen = SCREEN_NEW },
            onOpen = { screen = it },
            onExport = { exportLauncher.launch("warranty-keeper-${LocalDate.now()}.csv") },
            onImport = { importLauncher.launch(arrayOf("*/*")) },
        )
    } else {
        val initial = items.find { it.id == screen }
        if (screen == SCREEN_NEW || initial != null) {
            key(screen) {
                EditScreen(
                    initial = initial,
                    onSave = { w ->
                        if (w.reminderDays > 0) ensureNotificationPermission()
                        vm.save(w)
                        screen = SCREEN_LIST
                    },
                    onDelete = { vm.delete(it); screen = SCREEN_LIST },
                    onBack = { screen = SCREEN_LIST },
                )
            }
        } else {
            Box(Modifier.fillMaxSize()) // item still loading, or it was deleted
        }
    }
}
