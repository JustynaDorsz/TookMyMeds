package com.tookmymeds.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

/** A larger view of the circle, with Undo for a tap made by mistake. */
class MainActivity : Activity() {
    private val ui = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            render()
            // Often enough to notice 4:00 passing while the screen is open.
            ui.postDelayed(this, 15000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<ImageView>(R.id.circle).setOnClickListener { Meds.mark(this) }
        findViewById<TextView>(R.id.undo).setOnClickListener { Meds.undo(this) }
        findViewById<TextView>(R.id.update).setOnClickListener { updateTapped() }
    }

    override fun onResume() {
        super.onResume()
        Meds.onChange = { ui.post { render() } }
        ui.post(ticker)
        MedsWidget.render(this)
        Updater.checkSoon(this, force = true)
        try {
            UpdateJob.schedule(this)
        } catch (e: Exception) {
            // Updates are still checked whenever the app is opened.
        }
    }

    override fun onPause() {
        super.onPause()
        Meds.onChange = null
        ui.removeCallbacks(ticker)
    }

    private fun render() {
        val taken = Meds.taken(this)
        val size = (240 * resources.displayMetrics.density).toInt()
        findViewById<ImageView>(R.id.circle).setImageBitmap(Art.bitmap(taken, size))
        findViewById<TextView>(R.id.headline).text = if (taken) "Taken" else "Not taken yet"
        val reset = "Resets every night at " + Config.RESET_HOUR + ":00."
        findViewById<TextView>(R.id.detail).text =
            if (taken) "Marked at " + Meds.clock(Store(this).takenAt) + ". " + reset else "Tap the circle when you take them. $reset"
        findViewById<View>(R.id.undo).visibility = if (taken) View.VISIBLE else View.GONE

        val update = findViewById<TextView>(R.id.update)
        val status = Store(this).updateStatus ?: ("Build " + Updater.installedBuild(this))
        if (Updater.allowed(this)) {
            update.text = "$status Updates install automatically. Tap to check now."
            update.setTextColor(getColor(R.color.muted))
        } else {
            update.text = "$status\nTap here to allow automatic updates."
            update.setTextColor(getColor(R.color.warm))
        }
    }

    private fun updateTapped() {
        if (Updater.allowed(this)) {
            Updater.checkSoon(this, force = true)
            Toast.makeText(this, "Checking for updates", Toast.LENGTH_SHORT).show()
        } else {
            // Opens Android's "Install unknown apps" switch for TookMyMeds.
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
        }
    }
}
