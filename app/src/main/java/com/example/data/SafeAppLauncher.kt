package com.example.data

import android.app.Activity
import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.Display

/**
 * Multi-stage crash-proof app launcher engineered for Android 14-17 / ColorOS 17
 * on OPPO Find N3 Flip cover screens.
 *
 * Strictly uses public Android SDK APIs (zero private reflection) and gracefully
 * falls back across launch strategies if ColorOS restricts cross-display overrides.
 */
object SafeAppLauncher {

    fun launchApp(
        context: Context,
        entry: AppEntry,
        mode: LaunchMode
    ): LaunchResult {
        val activeDisplayId = resolveActiveDisplayId(context)
        val explicitIntent = buildExplicitIntent(entry, mode)

        // Stage 1: Target active (cover) display using public ActivityOptions API (API 26+)
        if (mode == LaunchMode.COVER_AUTO && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val stage1 = runCatching {
                val options = ActivityOptions.makeBasic().apply {
                    setLaunchDisplayId(activeDisplayId)
                }
                context.startActivity(explicitIntent, options.toBundle())
            }
            if (stage1.isSuccess) {
                return LaunchResult.Success("Display #$activeDisplayId (Cover Safe)")
            }
        }

        // Stage 2: Direct explicit component launch without display override
        val stage2 = runCatching {
            val cleanIntent = buildExplicitIntent(
                entry = entry,
                mode = if (mode == LaunchMode.MULTI_TASK_FORCE) {
                    LaunchMode.MULTI_TASK_FORCE
                } else {
                    LaunchMode.FULLSCREEN_DIRECT
                }
            )
            context.startActivity(cleanIntent)
        }
        if (stage2.isSuccess) {
            val label = if (mode == LaunchMode.MULTI_TASK_FORCE) {
                "Multi-Task Langsung"
            } else {
                "Layar Penuh Langsung"
            }
            return LaunchResult.Success(label)
        }

        // Stage 3: Fallback via PackageManager launch intent
        val stage3 = runCatching {
            val fallback = context.packageManager.getLaunchIntentForPackage(entry.packageName)
                ?: return LaunchResult.Failure("Aplikasi tidak memiliki aktivitas utama yang dapat dibuka.")
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
        if (stage3.isSuccess) {
            return LaunchResult.Success("Fallback Aman Android 17")
        }

        val err = stage3.exceptionOrNull()?.localizedMessage
            ?: stage2.exceptionOrNull()?.localizedMessage
            ?: "Dibatasi oleh sistem"
        return LaunchResult.Failure("Gagal membuka ${entry.label}: $err")
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openDisplaySettings(context: Context): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun resolveActiveDisplayId(context: Context): Int {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val activity = context as? Activity
                activity?.display?.displayId ?: context.display.displayId
            } else {
                Display.DEFAULT_DISPLAY
            }
        }.getOrDefault(Display.DEFAULT_DISPLAY)
    }

    private fun buildExplicitIntent(entry: AppEntry, mode: LaunchMode): Intent {
        val flags = when (mode) {
            LaunchMode.COVER_AUTO ->
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            LaunchMode.FULLSCREEN_DIRECT ->
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            LaunchMode.MULTI_TASK_FORCE ->
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK
        }
        return Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(entry.packageName, entry.activityName)
            this.flags = flags
        }
    }
}
