package com.pinleap.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MapAutomationService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: MapAutomationService? = null

        @Volatile
        private var pendingQuery: String? = null

        @Volatile
        private var queryTimestamp: Long = 0L

        fun triggerSearch(query: String) {
            pendingQuery = query
            queryTimestamp = System.currentTimeMillis()
            instance?.onMapsWindowReady()
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private var isExecuting = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val q = pendingQuery ?: return
        if (System.currentTimeMillis() - queryTimestamp > 20_000) {
            pendingQuery = null
            return
        }
        // Start only when com.mudita.maps is ACTUALLY visible on screen!
        if (event?.packageName?.toString() == "com.mudita.maps" && !isExecuting) {
            startAutomationSequence(q)
        }
    }

    private fun onMapsWindowReady() {
        val q = pendingQuery ?: return
        // Check if com.mudita.maps is already the active foreground window (warm start)
        val activePkg = rootInActiveWindow?.packageName?.toString()
        if (activePkg == "com.mudita.maps" && !isExecuting) {
            startAutomationSequence(q)
        }
    }

    private fun startAutomationSequence(query: String) {
        if (isExecuting) return
        isExecuting = true
        pendingQuery = null

        // Wait 1.1s after com.mudita.maps is visible so cold-start map rendering is finished
        handler.postDelayed({
            val dm = resources.displayMetrics
            val searchIconX = dm.widthPixels * 0.865f
            val searchIconY = dm.heightPixels * 0.085f
            tapScreen(searchIconX, searchIconY)

            // Wait 1.0s for search bar to open, then insert coordinates
            handler.postDelayed({
                insertTextIntoSearchField(query)

                // Wait 1.5s for search results to load, then tap first result
                handler.postDelayed({
                    val resultX = dm.widthPixels * 0.45f
                    val resultY = dm.heightPixels * 0.22f
                    tapScreen(resultX, resultY)

                    // Cooldown of 1.5s to ignore trailing window events
                    handler.postDelayed({
                        isExecuting = false
                    }, 1500)
                }, 1500)
            }, 1000)
        }, 1100)
    }

    private fun insertTextIntoSearchField(query: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Location", query))

        val root = rootInActiveWindow
        val editText = root?.let { findEditText(it) } ?: root?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)

        if (editText != null) {
            editText.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            val args = Bundle()
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, query)
            val setOk = editText.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            if (!setOk) {
                editText.performAction(AccessibilityNodeInfo.ACTION_PASTE)
            }
        } else {
            val dm = resources.displayMetrics
            tapScreen(dm.widthPixels * 0.45f, dm.heightPixels * 0.085f)
            handler.postDelayed({
                val focused = rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
                if (focused != null) {
                    val args = Bundle()
                    args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, query)
                    if (!focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
                        focused.performAction(AccessibilityNodeInfo.ACTION_PASTE)
                    }
                }
            }, 300)
        }
    }

    private fun findEditText(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.className?.toString() == "android.widget.EditText" || node.isEditable) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findEditText(child)
            if (found != null) return found
        }
        return null
    }

    private fun tapScreen(x: Float, y: Float) {
        val path = Path()
        path.moveTo(x, y)
        val stroke = GestureDescription.StrokeDescription(path, 0L, 60L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {
        isExecuting = false
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }
}
