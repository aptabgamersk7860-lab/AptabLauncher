package com.aptab.launcher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Aptab Launcher: a small front end for Minecraft: Java Edition launchers on Android.
 *
 * It does not run the game itself. It shows which supported launchers are installed,
 * remembers your notes (version, renderer, mods) and opens the launcher you pick.
 */
class MainActivity : Activity() {

    private data class Target(val label: String, val packageName: String)

    private val targets = listOf(
        Target("Zalith Launcher 2", "com.movtery.zalithlauncher.v2"),
        Target("Zalith Launcher", "com.movtery.zalithlauncher"),
        Target("MojoLauncher", "git.artdeell.mjlaunch"),
        Target("PojavLauncher", "net.kdt.pojavlaunch"),
    )

    private val prefs by lazy { getSharedPreferences("aptab", Context.MODE_PRIVATE) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun isInstalled(packageName: String): Boolean = try {
        packageManager.getPackageInfo(packageName, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private fun open(target: Target) {
        val intent = packageManager.getLaunchIntentForPackage(target.packageName)
        if (intent == null) {
            Toast.makeText(this, "${target.label} is not installed", Toast.LENGTH_SHORT).show()
            return
        }
        prefs.edit().putString("last_launcher", target.packageName).apply()
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(32), dp(20), dp(20))
        }

        root.addView(TextView(this).apply {
            text = "Aptab Launcher"
            textSize = 28f
            setTypeface(typeface, Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Pick a Minecraft Java launcher to open."
            textSize = 15f
            setPadding(0, dp(4), 0, dp(20))
        })

        val installed = targets.filter { isInstalled(it.packageName) }
        val last = prefs.getString("last_launcher", null)

        if (installed.isEmpty()) {
            root.addView(TextView(this).apply {
                text = "No supported launcher found. Install Zalith Launcher 2, " +
                    "MojoLauncher or PojavLauncher, then reopen this app."
                textSize = 16f
                setPadding(0, 0, 0, dp(20))
            })
        } else {
            installed.forEach { target ->
                root.addView(Button(this).apply {
                    text = if (target.packageName == last) "${target.label}  (last used)" else target.label
                    isAllCaps = false
                    setOnClickListener { open(target) }
                }, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) })
            }
        }

        root.addView(TextView(this).apply {
            text = "My setup notes"
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(24), 0, dp(4))
        })
        root.addView(TextView(this).apply {
            text = "Version, renderer, mods: anything you want to remember."
            textSize = 13f
        })
        root.addView(EditText(this).apply {
            setText(prefs.getString("notes", ""))
            hint = "e.g. 26.2, NG-GL4ES, Fabric + Sodium"
            minLines = 4
            gravity = Gravity.TOP or Gravity.START
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    prefs.edit().putString("notes", s?.toString().orEmpty()).apply()
                }
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            })
        })

        root.addView(View(this), LinearLayout.LayoutParams(1, dp(16)))

        setContentView(ScrollView(this).apply { addView(root) })
    }
}
