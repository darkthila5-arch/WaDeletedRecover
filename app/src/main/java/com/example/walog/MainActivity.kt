package com.example.walog

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var db: Db
    private val adapter = MsgAdapter()

    private lateinit var statusDot: View
    private lateinit var statusTitle: TextView
    private lateinit var statusHint: TextView
    private lateinit var btnPerm: MaterialButton
    private lateinit var chips: ChipGroup
    private lateinit var chipAll: Chip
    private lateinit var chipDeleted: Chip
    private lateinit var empty: View
    private lateinit var emptyText: TextView
    private lateinit var list: RecyclerView

    private var onlyDeleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = Db.get(this)
        statusDot = findViewById(R.id.statusDot)
        statusTitle = findViewById(R.id.statusTitle)
        statusHint = findViewById(R.id.statusHint)
        btnPerm = findViewById(R.id.btnPerm)
        chips = findViewById(R.id.chips)
        chipAll = findViewById(R.id.chipAll)
        chipDeleted = findViewById(R.id.chipDeleted)
        empty = findViewById(R.id.empty)
        emptyText = findViewById(R.id.emptyText)
        list = findViewById(R.id.list)

        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter

        btnPerm.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        chips.setOnCheckedStateChangeListener { _, ids ->
            onlyDeleted = ids.firstOrNull() == R.id.chipDeleted
            refresh()
        }
        findViewById<ImageButton>(R.id.btnClear).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Okkoma clear karanawada?")
                .setMessage("Save karapu messages okkoma me phone eken ain wenawa.")
                .setPositiveButton("Clear") { _, _ ->
                    db.clear()
                    refresh()
                }
                .setNegativeButton("Epa", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        WaListener.onChange = { runOnUiThread { refresh() } }
        refresh()
    }

    override fun onPause() {
        super.onPause()
        WaListener.onChange = null
    }

    private fun hasAccess(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)

    private fun refresh() {
        val ok = hasAccess()
        statusDot.backgroundTintList =
            ColorStateList.valueOf(Color.parseColor(if (ok) "#2E7D32" else "#D32F2F"))
        if (ok) {
            statusTitle.text = "Wada karanawa"
            statusHint.text =
                "Me app eka install karapu passe awapu messages witarai save wenne. " +
                    "Battery optimization eken exclude karanna."
            btnPerm.visibility = View.GONE
        } else {
            statusTitle.text = "Notification access one"
            statusHint.text =
                "Access dunnama witharai messages save wenne.\n" +
                    "Android 13+: Settings > Apps > WA Deleted Recover > ⋮ > Allow restricted settings, passe access denna."
            btnPerm.visibility = View.VISIBLE
        }

        val seen = getSharedPreferences("diag", MODE_PRIVATE).getInt("count", 0)
        val svc = if (WaListener.connected) "connected ✓" else "NOT connected ✗"
        statusHint.text = statusHint.text.toString() +
            "\n\nService: $svc\nWhatsApp notifications seen: $seen"

        val all = db.list(false)
        val deleted = all.filter { it.deleted }
        chipAll.text = "Okkoma (${all.size})"
        chipDeleted.text = "Deleted (${deleted.size})"

        val shown = if (onlyDeleted) deleted else all
        adapter.submit(shown)
        empty.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (shown.isEmpty()) View.GONE else View.VISIBLE
        emptyText.text = if (onlyDeleted) "Deleted messages thama nae"
        else "Thama messages nae.\nWhatsApp message awama methana pennanawa."
    }
}
