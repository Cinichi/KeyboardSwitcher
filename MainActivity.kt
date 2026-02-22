package com.example.keyboardswitcher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = dynamicLightColorScheme(this)
            ) {
                KeyboardSwitcherApp()
            }
        }
    }
}

data class KeyboardInfo(
    val id: String,
    val name: String,
    val packageName: String,
    val isEnabled: Boolean,
    val isCurrent: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyboardSwitcherApp() {
    val context = LocalContext.current
    var keyboards by remember { mutableStateOf(getInstalledKeyboards(context)) }

    // Refresh when app resumes
    LaunchedEffect(Unit) {
        keyboards = getInstalledKeyboards(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Keyboard Switcher",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Input Method Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Current keyboard info card
            val currentKeyboard = keyboards.find { it.isCurrent }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.KeyboardAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Current Keyboard",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            currentKeyboard?.name ?: "Unknown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Installed Keyboards",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            if (keyboards.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(keyboards) { keyboard ->
                        KeyboardCard(
                            keyboard = keyboard,
                            onSwitchClick = {
                                switchKeyboard(context)
                                keyboards = getInstalledKeyboards(context)
                            },
                            onEnableClick = {
                                context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                            }
                        )
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Manage Keyboards in Settings")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardCard(
    keyboard: KeyboardInfo,
    onSwitchClick: () -> Unit,
    onEnableClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (keyboard.isCurrent)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(if (keyboard.isCurrent) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        keyboard.name,
                        fontWeight = if (keyboard.isCurrent) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 16.sp
                    )
                    if (keyboard.isCurrent) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Active",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    keyboard.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                if (!keyboard.isEnabled) {
                    Text(
                        "Not enabled",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            if (keyboard.isCurrent) {
                AssistChip(
                    onClick = onSwitchClick,
                    label = { Text("Switch") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        labelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            } else if (!keyboard.isEnabled) {
                AssistChip(
                    onClick = onEnableClick,
                    label = { Text("Enable") }
                )
            } else {
                AssistChip(
                    onClick = onSwitchClick,
                    label = { Text("Use This") }
                )
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.KeyboardAlt,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "No keyboards found",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            "Install keyboards like Gboard, SwiftKey, or others from the Play Store.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

fun getInstalledKeyboards(context: Context): List<KeyboardInfo> {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    // Get currently active keyboard
    val currentInputMethodId = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.DEFAULT_INPUT_METHOD
    )

    // Get all enabled input methods
    val enabledMethods = imm.enabledInputMethodList

    // Get all installed input methods (includes disabled)
    val allMethods: List<InputMethodInfo> = imm.inputMethodList

    return allMethods
        .filter { it.serviceInfo.packageName != "android" } // skip system default
        .map { method ->
            val isEnabled = enabledMethods.any { it.id == method.id }
            val isCurrent = method.id == currentInputMethodId
            KeyboardInfo(
                id = method.id,
                name = method.loadLabel(context.packageManager).toString(),
                packageName = method.serviceInfo.packageName,
                isEnabled = isEnabled,
                isCurrent = isCurrent
            )
        }
        .sortedWith(compareByDescending<KeyboardInfo> { it.isCurrent }.thenByDescending { it.isEnabled })
}

fun switchKeyboard(context: Context) {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    // This shows the system keyboard picker dialog
    imm.showInputMethodPicker()
}
