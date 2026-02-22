package com.example.keyboardswitcher

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

class KeyboardPickerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make the activity background transparent
        window.setBackgroundDrawableResource(android.R.color.transparent)

        setContent {
            MaterialTheme {
                KeyboardPickerDialog(
                    onDismiss = { finish() }
                )
            }
        }
    }
}

@Composable
fun KeyboardPickerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    val currentKeyboardId = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.DEFAULT_INPUT_METHOD
    )

    // Only show enabled keyboards in the picker
    val enabledKeyboards = remember {
        imm.enabledInputMethodList
            .filter { it.serviceInfo.packageName != "android" }
            .map { method ->
                KeyboardInfo(
                    id = method.id,
                    name = method.loadLabel(context.packageManager).toString(),
                    packageName = method.serviceInfo.packageName,
                    isEnabled = true,
                    isCurrent = method.id == currentKeyboardId
                )
            }
            .sortedByDescending { it.isCurrent }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(indication = null, interactionSource = remember {
                    androidx.compose.foundation.interaction.MutableInteractionSource()
                }) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            // Bottom sheet style dialog
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp)
                    .clickable(enabled = false) {}, // Prevent dismiss when clicking card
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E1E2E)
                ),
                elevation = CardDefaults.cardElevation(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                ) {
                    // Drag handle
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.3f))
                            .align(Alignment.CenterHorizontally)
                    )

                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6C63FF).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.KeyboardAlt,
                                contentDescription = null,
                                tint = Color(0xFF6C63FF),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Switch Keyboard",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "${enabledKeyboards.size} keyboards available",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    if (enabledKeyboards.isEmpty()) {
                        // No keyboards enabled
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No keyboards enabled", color = Color.White.copy(alpha = 0.6f))
                                Spacer(Modifier.height(8.dp))
                                TextButton(onClick = {
                                    context.startActivity(
                                        android.content.Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                    onDismiss()
                                }) {
                                    Text("Open Settings", color = Color(0xFF6C63FF))
                                }
                            }
                        }
                    } else {
                        LazyColumn {
                            items(enabledKeyboards) { keyboard ->
                                KeyboardPickerItem(
                                    keyboard = keyboard,
                                    onClick = {
                                        if (!keyboard.isCurrent) {
                                            // Use system keyboard picker for the switch
                                            imm.showInputMethodPicker()
                                        }
                                        onDismiss()
                                    }
                                )
                            }
                        }

                        Divider(
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // "More keyboards" option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    context.startActivity(
                                        android.content.Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                    onDismiss()
                                }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("⚙️", fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(16.dp))
                            Text(
                                "Manage keyboards",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardPickerItem(
    keyboard: KeyboardInfo,
    onClick: () -> Unit
) {
    val bgColor = if (keyboard.isCurrent)
        Color(0xFF6C63FF).copy(alpha = 0.15f)
    else
        Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Keyboard emoji avatar
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (keyboard.isCurrent) Color(0xFF6C63FF).copy(alpha = 0.3f)
                    else Color.White.copy(alpha = 0.08f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                getKeyboardEmoji(keyboard.packageName),
                fontSize = 20.sp
            )
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                keyboard.name,
                color = if (keyboard.isCurrent) Color.White else Color.White.copy(alpha = 0.85f),
                fontWeight = if (keyboard.isCurrent) FontWeight.Bold else FontWeight.Normal,
                fontSize = 15.sp
            )
            Text(
                keyboard.packageName,
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        if (keyboard.isCurrent) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6C63FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Active",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// Give each known keyboard a fun emoji
fun getKeyboardEmoji(packageName: String): String {
    return when {
        packageName.contains("gboard", ignoreCase = true) ||
        packageName.contains("inputmethod.latin", ignoreCase = true) -> "🅖"
        packageName.contains("swiftkey", ignoreCase = true) -> "🔵"
        packageName.contains("samsung", ignoreCase = true) -> "🌀"
        packageName.contains("swype", ignoreCase = true) -> "〰️"
        packageName.contains("fleksy", ignoreCase = true) -> "🌈"
        packageName.contains("grammarly", ignoreCase = true) -> "✏️"
        packageName.contains("chrooma", ignoreCase = true) -> "🎨"
        packageName.contains("typewise", ignoreCase = true) -> "⬡"
        else -> "⌨️"
    }
}
