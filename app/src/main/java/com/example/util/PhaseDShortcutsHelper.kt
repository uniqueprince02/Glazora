package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent

data class InstalledShortcut(
    val packageName: String,
    val label: String
)

/**
 * Resolves real installed apps for Phase D App Folders, AI Shortcuts, and Search (Voice + Lens).
 * Strictly hides uninstalled apps — never shows dead shortcuts or fake entries.
 */
object PhaseDShortcutsHelper {

    private val aiCandidates: List<Pair<String, String>> = listOf(
        "com.google.android.apps.bard" to "Gemini",
        "com.openai.chatgpt" to "ChatGPT",
        "com.anthropic.claude" to "Claude",
        "com.microsoft.copilot" to "Copilot",
        "ai.perplexity.app.android" to "Perplexity"
    )

    fun installedAiApps(context: Context): List<InstalledShortcut> {
        val pm = context.packageManager
        return aiCandidates.mapNotNull { (pkg, fallbackLabel) ->
            val launch = runCatching { pm.getLaunchIntentForPackage(pkg) }.getOrNull()
            if (launch == null) {
                null
            } else {
                val realLabel = TapActionHelper.resolveInstalledAppLabel(context, pkg) ?: fallbackLabel
                InstalledShortcut(packageName = pkg, label = realLabel)
            }
        }
    }

    fun installedFolderApps(context: Context, preferredPackages: List<String>, maxCount: Int = 6): List<InstalledShortcut> {
        val pm = context.packageManager
        val fromConfig = preferredPackages.mapNotNull { pkg ->
            val launch = runCatching { pm.getLaunchIntentForPackage(pkg) }.getOrNull()
            if (launch == null) null
            else InstalledShortcut(
                packageName = pkg,
                label = TapActionHelper.resolveInstalledAppLabel(context, pkg) ?: pkg.substringAfterLast(".")
            )
        }
        if (fromConfig.isNotEmpty()) return fromConfig.take(maxCount)

        // Fallback: list up to maxCount real installed launcher apps (excluding Glazora itself)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return runCatching {
            pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_DEFAULT_ONLY)
                .mapNotNull { ri ->
                    val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = ri.loadLabel(pm).toString().ifBlank { pkg.substringAfterLast(".") }
                    InstalledShortcut(pkg, label)
                }
                .distinctBy { it.packageName }
                .take(maxCount)
        }.getOrDefault(emptyList())
    }

    fun isVoiceSearchAvailable(context: Context): Boolean {
        val intent = Intent(RecognizerIntent.ACTION_WEB_SEARCH)
        return runCatching {
            intent.resolveActivity(context.packageManager) != null
        }.getOrDefault(false)
    }

    fun resolveLensIntent(context: Context): Intent? {
        val pm = context.packageManager
        // Prefer standalone Google Lens app when installed
        val standalone = runCatching { pm.getLaunchIntentForPackage("com.google.ar.lens") }.getOrNull()
        if (standalone != null) {
            return standalone.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        // Fallback: Google app visual search URI only if resolvable
        val googleUri = Intent(Intent.ACTION_VIEW, Uri.parse("googleapp://lens"))
            .setPackage("com.google.android.googlequicksearchbox")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (runCatching { googleUri.resolveActivity(pm) != null }.getOrDefault(false)) {
            googleUri
        } else {
            null
        }
    }

    fun resolveWebSearchIntent(context: Context): Intent {
        val web = Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (runCatching { web.resolveActivity(context.packageManager) != null }.getOrDefault(false)) {
            web
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
