package com.meubloqueador.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.meubloqueador.app.BlockActivity

class MyBlockerService : AccessibilityService() {

    companion object {
        val blockedDomains = listOf(
            "pornhub.com", "xvideos.com", "redtube.com",
            "xhamster.com", "chaturbate.com", "onlyfans.com",
            "facebook.com", "instagram.com", "twitter.com",
            "tiktok.com", "snapchat.com", "reddit.com"
        )

        val blockedApps = listOf(
            "com.instagram.android",
            "com.facebook.katana",
            "com.facebook.orca",
            "com.twitter.android",
            "com.zhiliaoapp.musically",
            "com.snapchat.android",
            "org.telegram.messenger",
            "whatsapp"
        )

        var isActivityVisible = false
    }

    private var lastPackage: String? = null
    private var lastUrl: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (isActivityVisible) return

        when (event?.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                handleWindowChanged(event)
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                handleContentChanged(event)
            }
        }
    }

    private fun handleWindowChanged(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        if (blockedApps.any { packageName.contains(it) }) {
            launchBlockActivity("App bloqueado: $packageName")
            return
        }

        if (isBrowser(packageName)) {
            lastPackage = packageName
            extractUrlFromBrowser(event)
        }
    }

    private fun handleContentChanged(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        if (isBrowser(packageName) && packageName == lastPackage) {
            extractUrlFromBrowser(event)
        }
    }

    private fun isBrowser(packageName: String): Boolean {
        val browsers = listOf(
            "com.android.browser",
            "com.chrome.beta",
            "com.chrome.dev",
            "com.google.android.apps.chrome",
            "com.brave.browser",
            "org.mozilla.firefox",
            "com.opera.browser",
            "com.microsoft.emmx"
        )
        return browsers.any { packageName.contains(it) }
    }

    private fun extractUrlFromBrowser(event: AccessibilityEvent) {
        val rootNode = rootInActiveWindow ?: return

        val url = findUrlInNode(rootNode)

        if (url != null && url != lastUrl) {
            lastUrl = url
            checkAndBlock(url)
        }

        rootNode.recycle()
    }

    private fun findUrlInNode(node: AccessibilityNodeInfo): String? {
        var url: String? = null

        if (node.className?.toString()?.contains("EditText") == true ||
            node.className?.toString()?.contains("TextView") == true) {

            val text = node.text?.toString() ?: ""
            val contentDesc = node.contentDescription?.toString() ?: ""

            if (text.contains(".") || contentDesc.contains(".")) {
                val fullText = if (text.isNotEmpty()) text else contentDesc
                if (isValidUrl(fullText)) {
                    url = fullText
                }
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                val childUrl = findUrlInNode(child)
                if (childUrl != null) {
                    url = childUrl
                    break
                }
                child.recycle()
            }
        }

        return url
    }

    private fun isValidUrl(text: String): Boolean {
        val cleanText = text.trim().lowercase()
        return cleanText.startsWith("http") ||
               cleanText.contains(".com") ||
               cleanText.contains(".org") ||
               cleanText.contains(".net")
    }

    private fun checkAndBlock(url: String) {
        val lowerUrl = url.lowercase()

        val blockedDomain = blockedDomains.find { lowerUrl.contains(it) }

        if (blockedDomain != null) {
            launchBlockActivity("Site bloqueado: $blockedDomain")
        }
    }

    private fun launchBlockActivity(reason: String) {
        val intent = Intent(this, BlockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("block_reason", reason)
        }
        startActivity(intent)
        isActivityVisible = true
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        super.onDestroy()
        isActivityVisible = false
    }
}