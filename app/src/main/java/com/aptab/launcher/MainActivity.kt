package com.aptab.launcher

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
            setBackgroundColor(Color.rgb(15, 23, 42))
        }

        val title = TextView(this).apply {
            text = "Aptab Launcher"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(34, 211, 238))
        }

        val author = TextView(this).apply {
            text = "Author: Aptabgamer"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        val play = Button(this).apply {
            text = "Play"
            setOnClickListener {
                Toast.makeText(context, "Game engine not added yet", Toast.LENGTH_SHORT).show()
            }
        }

        val settings = Button(this).apply {
            text = "Settings"
            setOnClickListener {
                AlertDialog.Builder(context)
                    .setTitle("Settings")
                    .setMessage("Settings are coming soon")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }

        screen.addView(title)
        screen.addView(author)
        screen.addView(play)
        screen.addView(settings)
        setContentView(screen)
    }
}
