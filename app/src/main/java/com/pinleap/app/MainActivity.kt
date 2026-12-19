package com.pinleap.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import kotlin.concurrent.thread

class MainActivity : Activity() {

    companion object {
        private const val MUDITA_MAPS_PACKAGE = "com.mudita.maps"
        private const val MUDITA_MAPS_ACTIVITY = "net.osmand.plus.activities.MapActivity"
        private const val CHROME_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }

    private var statusBadgeView: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val incomingUri = extractIncomingUri(intent)
            if (incomingUri != null) {
                forwardLocationToMudita(incomingUri)
                return
            }
            buildSetupUi()
        } catch (e: Exception) {
            showFallbackScreen()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        try {
            val incomingUri = extractIncomingUri(intent)
            if (incomingUri != null) {
                forwardLocationToMudita(incomingUri)
                return
            }
            updateServiceStatus()
        } catch (_: Exception) {
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            updateServiceStatus()
        } catch (_: Exception) {
        }
    }

    private fun extractIncomingUri(intent: Intent?): Uri? {
        if (intent == null) return null
        if (intent.action == Intent.ACTION_VIEW && intent.data != null) {
            return intent.data
        }
        if (intent.action == Intent.ACTION_SEND) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return null
            val urlMatch = Regex("""(https?://[^\s]+|geo:[^\s]+)""").find(sharedText) ?: return null
            return try {
                Uri.parse(urlMatch.value)
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    private fun showFallbackScreen() {
        val tv = TextView(this)
        tv.setBackgroundColor(Color.WHITE)
        tv.setTextColor(Color.BLACK)
        tv.setPadding(dp(20), dp(24), dp(20), dp(24))
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        tv.text = "PinLeap Setup - Open Settings > System > Accessibility > Downloaded apps > PinLeap > ON"
        setContentView(tv)
    }

    private fun buildSetupUi() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.WHITE)
        scroll.isFillViewport = true

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.WHITE)
        root.setPadding(dp(20), dp(24), dp(20), dp(24))
        root.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val boldFont = Typeface.DEFAULT_BOLD

        val appTitle = TextView(this)
        appTitle.text = "PinLeap"
        appTitle.setTextColor(Color.BLACK)
        appTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
        appTitle.setTypeface(boldFont)
        root.addView(appTitle)

        val subtitle = TextView(this)
        subtitle.text = "Google Maps & geo: -> Mudita Maps"
        subtitle.setTextColor(Color.BLACK)
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        subtitle.setTypeface(boldFont)
        subtitle.setPadding(0, dp(2), 0, dp(16))
        root.addView(subtitle)

        val statusBox = LinearLayout(this)
        statusBox.orientation = LinearLayout.VERTICAL
        statusBox.setPadding(dp(14), dp(12), dp(14), dp(12))
        val boxBg = GradientDrawable()
        boxBg.setColor(Color.WHITE)
        boxBg.setStroke(dp(2), Color.BLACK)
        boxBg.cornerRadius = dp(8).toFloat()
        statusBox.background = boxBg
        val boxLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        boxLp.bottomMargin = dp(18)
        statusBox.layoutParams = boxLp

        val statusHeader = TextView(this)
        statusHeader.text = "SERVICE STATUS"
        statusHeader.setTextColor(Color.BLACK)
        statusHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        statusHeader.setTypeface(boldFont)
        statusBox.addView(statusHeader)

        val badge = TextView(this)
        badge.text = "NOT ENABLED YET"
        badge.setTextColor(Color.BLACK)
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
        badge.setTypeface(boldFont)
        badge.setPadding(0, dp(4), 0, 0)
        statusBox.addView(badge)
        statusBadgeView = badge
        root.addView(statusBox)

        val stepsTitle = TextView(this)
        stepsTitle.text = "HOW TO ACTIVATE:"
        stepsTitle.setTextColor(Color.BLACK)
        stepsTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        stepsTitle.setTypeface(boldFont)
        stepsTitle.setPadding(0, 0, 0, dp(10))
        root.addView(stepsTitle)

        val steps = listOf(
            "1. Tap the black button below.",
            "2. Follow this path: Settings > System > Accessibility > Downloaded apps > PinLeap > ON",
            "3. Confirm with Allow / OK.",
            "4. Done! Tap any Google Maps link or location pin to jump straight to Mudita Maps."
        )

        for (step in steps) {
            val tv = TextView(this)
            tv.text = step
            tv.setTextColor(Color.BLACK)
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            tv.setTypeface(boldFont)
            tv.setLineSpacing(dp(3).toFloat(), 1.0f)
            tv.setPadding(0, 0, 0, dp(12))
            root.addView(tv)
        }

        val actionButton = Button(this)
        actionButton.text = "OPEN ACCESSIBILITY SETTINGS"
        actionButton.setTextColor(Color.WHITE)
        actionButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        actionButton.setTypeface(boldFont)
        actionButton.isAllCaps = true
        actionButton.setPadding(dp(16), dp(14), dp(16), dp(14))
        val btnBg = GradientDrawable()
        btnBg.setColor(Color.BLACK)
        btnBg.cornerRadius = dp(8).toFloat()
        actionButton.background = btnBg
        val btnLp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        btnLp.topMargin = dp(8)
        actionButton.layoutParams = btnLp
        actionButton.setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            } catch (_: Exception) {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                } catch (_: Exception) {
                }
            }
        }
        root.addView(actionButton)

        scroll.addView(root)
        setContentView(scroll)
        updateServiceStatus()
    }

    private fun updateServiceStatus() {
        val badge = statusBadgeView ?: return
        if (isAccessibilityEnabled()) {
            badge.text = "ACTIVE (READY TO USE)"
        } else {
            badge.text = "NOT ENABLED YET"
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        return try {
            val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return false
            val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            enabledServices.any {
                it.resolveInfo?.serviceInfo?.packageName == packageName
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun forwardLocationToMudita(initialUri: Uri) {
        thread {
            val resolvedUri = resolveRedirects(initialUri)
            val searchTarget = extractSearchTarget(resolvedUri)
            runOnUiThread {
                openMuditaMapsWithTarget(searchTarget)
            }
        }
    }

    private fun resolveRedirects(uri: Uri): Uri {
        val scheme = uri.scheme?.lowercase()
        if (scheme == "geo") return uri

        val host = uri.host?.lowercase() ?: return uri
        if (host != "maps.app.goo.gl" && host != "goo.gl" && host != "g.page") return uri

        var currentUrl = uri.toString()
        try {
            repeat(6) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("User-Agent", CHROME_USER_AGENT)
                }
                val code = conn.responseCode
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (code in 300..399 && !location.isNullOrBlank()) {
                    currentUrl = URL(URL(currentUrl), location).toString()
                } else {
                    return Uri.parse(currentUrl)
                }
            }
        } catch (_: Exception) {
        }
        return Uri.parse(currentUrl)
    }

    private fun extractSearchTarget(uri: Uri): String {
        if (uri.scheme?.equals("geo", ignoreCase = true) == true) {
            return extractGeoTarget(uri)
        }

        val fullUrl = uri.toString()

        // 1. Exact pin coordinates (!3dLAT!4dLNG)
        val exactPin = Regex("""!3d(-?[0-9]+\.[0-9]+)!4d(-?[0-9]+\.[0-9]+)""").find(fullUrl)
        if (exactPin != null) {
            val (lat, lng) = exactPin.destructured
            return "$lat, $lng"
        }

        // 2. Map center coordinates (@LAT,LNG)
        val atCoords = Regex("""@(-?[0-9]+\.[0-9]+),(-?[0-9]+\.[0-9]+)""").find(fullUrl)
        if (atCoords != null) {
            val (lat, lng) = atCoords.destructured
            return "$lat, $lng"
        }

        // 3. Query parameters (?q=..., ?query=..., ?destination=...)
        val queryParam = uri.getQueryParameter("q")
            ?: uri.getQueryParameter("query")
            ?: uri.getQueryParameter("destination")
        if (!queryParam.isNullOrBlank()) {
            return queryParam.trim()
        }

        // 4. Place name in path (/maps/place/NAME/...)
        val placeMatch = Regex("""/maps/place/([^/@?]+)""").find(uri.path ?: "")
        if (placeMatch != null) {
            val rawName = placeMatch.groupValues[1].replace('+', ' ')
            return try {
                URLDecoder.decode(rawName, "UTF-8").trim()
            } catch (_: Exception) {
                rawName.trim()
            }
        }

        return fullUrl
    }

    private fun extractGeoTarget(uri: Uri): String {
        val ssp = uri.schemeSpecificPart ?: return uri.toString()
        val parts = ssp.split("?", limit = 2)
        val coordsPart = parts[0].trim()
        val queryPart = if (parts.size > 1) parts[1] else null

        val coordRegex = Regex("""^(-?[0-9]+(?:\.[0-9]+)?)\s*,\s*(-?[0-9]+(?:\.[0-9]+)?)""")
        val baseMatch = coordRegex.find(coordsPart)
        val baseLat = baseMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
        val baseLng = baseMatch?.groupValues?.get(2)?.toDoubleOrNull() ?: 0.0
        val hasValidBaseCoords = baseMatch != null && !(baseLat == 0.0 && baseLng == 0.0)

        if (!queryPart.isNullOrBlank()) {
            val params = queryPart.split("&")
            for (param in params) {
                if (param.startsWith("q=", ignoreCase = true)) {
                    val rawQ = param.substring(2).replace('+', ' ')
                    val decodedQ = try {
                        URLDecoder.decode(rawQ, "UTF-8").trim()
                    } catch (_: Exception) {
                        rawQ.trim()
                    }

                    // Check if q is formatted as lat,lon(Label) or lat,lon
                    val qCoordMatch = Regex("""^(-?[0-9]+(?:\.[0-9]+)?)\s*,\s*(-?[0-9]+(?:\.[0-9]+)?)(?:\((.*)\))?$""").find(decodedQ)
                    if (qCoordMatch != null) {
                        val qLat = qCoordMatch.groupValues[1]
                        val qLng = qCoordMatch.groupValues[2]
                        if (qLat.toDoubleOrNull() != 0.0 || qLng.toDoubleOrNull() != 0.0) {
                            return "$qLat, $qLng"
                        }
                    }

                    // If base coords were 0,0 (e.g. geo:0,0?q=Address), use the decoded query text
                    if (!hasValidBaseCoords && decodedQ.isNotBlank()) {
                        return decodedQ
                    }
                }
            }
        }

        if (hasValidBaseCoords && baseMatch != null) {
            return "${baseMatch.groupValues[1]}, ${baseMatch.groupValues[2]}"
        }

        return ssp
    }

    private fun openMuditaMapsWithTarget(searchTarget: String) {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Location", searchTarget))
        } catch (_: Exception) {
        }

        // Single trigger only (no duplicate startService call)
        try {
            MapAutomationService.triggerSearch(searchTarget)
        } catch (_: Exception) {
        }

        try {
            val mapIntent = packageManager.getLaunchIntentForPackage(MUDITA_MAPS_PACKAGE)
                ?: Intent(Intent.ACTION_MAIN).setClassName(MUDITA_MAPS_PACKAGE, MUDITA_MAPS_ACTIVITY)
            mapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(mapIntent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Mudita Maps could not be opened.",
                Toast.LENGTH_LONG
            ).show()
        }

        if (!isFinishing) {
            finish()
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
