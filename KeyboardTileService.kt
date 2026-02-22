package com.example.keyboardswitcher

import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.inputmethod.InputMethodManager
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class KeyboardTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        // Collapse the Quick Settings panel first, then show picker dialog
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // Android 14+: show dialog directly
            showKeyboardPickerDialog()
        } else {
            // Android 7-13: collapse panel then launch activity with dialog
            collapseStatusBar()
            val intent = Intent(this, KeyboardPickerActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivityAndCollapse(intent)
        }
    }

    private fun showKeyboardPickerDialog() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val intent = Intent(this, KeyboardPickerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }

    private fun collapseStatusBar() {
        try {
            val statusBarService = getSystemService("statusbar")
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val collapseMethod = statusBarManager.getMethod("collapsePanels")
            collapseMethod.invoke(statusBarService)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentKeyboard = getCurrentKeyboardName(this, imm)

        tile.apply {
            state = Tile.STATE_ACTIVE
            label = "Keyboard"
            contentDescription = "Current: $currentKeyboard"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                subtitle = currentKeyboard
            }
            updateTile()
        }
    }

    private fun getCurrentKeyboardName(context: Context, imm: InputMethodManager): String {
        val currentId = android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.DEFAULT_INPUT_METHOD
        )
        return imm.inputMethodList
            .find { it.id == currentId }
            ?.loadLabel(context.packageManager)
            ?.toString()
            ?: "Unknown"
    }
}
