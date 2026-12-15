package com.aptab.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("aptab_settings", MODE_PRIVATE) }
    private val renderers = arrayOf("OpenGL ES", "Vulkan", "LTW")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(30, 41, 89), Color.rgb(8, 12, 24))
            )
        }
        screen.addView(label("Aptab Launcher", 34f, Color.rgb(34, 211, 238)))
        screen.addView(label("Author: Aptabgamer", 16f, Color.WHITE))
        screen.addView(button("▶  PLAY", Color.rgb(34, 197, 94)) { openGame() })
        screen.addView(button("⚙  SETTINGS", Color.rgb(59, 130, 246)) { showSettings() })
        screen.addView(button("☰  VERSIONS", Color.rgb(147, 51, 234)) { showVersions() })
        setContentView(screen)
    }

    private fun openGame() {
        val find = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val game = packageManager.queryIntentActivities(find, 0).firstOrNull {
            val id = it.activityInfo.packageName
            val name = it.loadLabel(packageManager).toString()
            id != packageName && (id.contains("amethyst") || id.contains("pojav") ||
                name.contains("Amethyst") || name.contains("Aptab"))
        }
        val open = game?.let { packageManager.getLaunchIntentForPackage(it.activityInfo.packageName) }
        if (open != null) startActivity(open) else message("Game app not found")
    }

    private fun showVersions() {
        message("Loading versions...")
        Thread {
            try {
                val json = java.net.URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").readText()
                val list = org.json.JSONObject(json).getJSONArray("versions")
                val ids = Array(list.length()) { list.getJSONObject(it).getString("id") }
                runOnUiThread {
                    if (!isFinishing) AlertDialog.Builder(this)
                        .setTitle("Choose version")
                        .setItems(ids) { _, i ->
                            prefs.edit().putString("version", ids[i]).apply()
                            message("Selected ${ids[i]}")
                        }
                        .show()
                }
            } catch (e: Exception) {
                runOnUiThread { message("Could not load. Check internet") }
            }
        }.start()
    }

    private fun showSettings() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 24)
        }
        val user = input(box, "Username", prefs.getString("user", "Player"))
        val version = input(box, "Game version", prefs.getString("version", "1.21"))

        box.addView(TextView(this).apply { text = "Renderer" })
        val renderer = Spinner(this)
        renderer.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, renderers)
        renderer.setSelection(prefs.getInt("renderer", 0))
        box.addView(renderer)

        val ram = slider(box, "Memory", " MB", 512, 4096, prefs.getInt("ram", 1024))
        val res = slider(box, "Resolution", "%", 25, 100, prefs.getInt("res", 100))
        val size = slider(box, "Button size", "%", 50, 200, prefs.getInt("size", 100))
        val mouse = slider(box, "Mouse speed", "%", 25, 300, prefs.getInt("mouse", 100))

        val full = Switch(this).apply {
            text = "Fullscreen"
            isChecked = prefs.getBoolean("full", true)
        }
        box.addView(full)

        AlertDialog.Builder(this)
            .setTitle("Settings")
            .setView(ScrollView(this).apply { addView(box) })
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                prefs.edit()
                    .putString("user", user.text.toString())
                    .putString("version", version.text.toString())
                    .putInt("renderer", renderer.selectedItemPosition)
                    .putInt("ram", ram.progress + 512)
                    .putInt("res", res.progress + 25)
                    .putInt("size", size.progress + 50)
                    .putInt("mouse", mouse.progress + 25)
                    .putBoolean("full", full.isChecked)
                    .apply()
            }
            .show()
    }

    private fun input(box: LinearLayout, name: String, value: String?): EditText {
        box.addView(TextView(this).apply { text = name })
        val field = EditText(this).apply { setText(value) }
        box.addView(field)
        return field
    }

    private fun slider(box: LinearLayout, name: String, unit: String, low: Int, high: Int, value: Int): SeekBar {
        val title = TextView(this).apply { text = "$name: $value$unit" }
        val bar = SeekBar(this).apply {
            max = high - low
            progress = value - low
        }
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                title.text = "$name: ${p + low}$unit"
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        box.addView(title)
        box.addView(bar)
        return bar
    }

    private fun message(words: String) =
        Toast.makeText(this, words, Toast.LENGTH_SHORT).show()

    private fun label(words: String, size: Float, color: Int) = TextView(this).apply {
        text = words
        textSize = size
        gravity = Gravity.CENTER
        setTextColor(color)
    }

    private fun button(words: String, color: Int, action: () -> Unit) = Button(this).apply {
        text = words
        textSize = 18f
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = 48f
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 160
        ).apply { topMargin = 40 }
        setOnClickListener { action() }
    }
}
