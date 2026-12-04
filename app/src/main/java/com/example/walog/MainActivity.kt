package com.example.walog

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var db: Db
    private lateinit var status: TextView
    private lateinit var btnPerm: Button
    private lateinit var btnFilter: Button
    private lateinit var list: ListView
    private var onlyDeleted = false
    private val fmt = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = Db(this)
        status = findViewById(R.id.status)
        btnPerm = findViewById(R.id.btnPerm)
        btnFilter = findViewById(R.id.btnFilter)
        list = findViewById(R.id.list)

        btnPerm.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        btnFilter.setOnClickListener {
            onlyDeleted = !onlyDeleted
            refresh()
        }
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            db.clear()
            refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun hasAccess(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)

    private fun refresh() {
        val ok = hasAccess()
        btnPerm.visibility = if (ok) View.GONE else View.VISIBLE
        status.text = if (ok) {
            "Wada karanawa. Me app eka install karapu passe awapu messages witarai save wenne."
        } else {
            "Notification access dila nae. Eka on karanna.\n" +
                "(Android 13+ walata: Settings > Apps > WA Deleted Recover > ⋮ > Allow restricted settings, passe access denna.)"
        }
        btnFilter.text = if (onlyDeleted) "Okkoma pennanna" else "Deleted witharai"

        val data = db.list(onlyDeleted)
        list.adapter = object : ArrayAdapter<Msg>(
            this, android.R.layout.simple_list_item_2, android.R.id.text1, data
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                val m = getItem(position)!!
                val t1 = v.findViewById<TextView>(android.R.id.text1)
                val t2 = v.findViewById<TextView>(android.R.id.text2)
                val time = fmt.format(Date(m.time))
                if (m.deleted) {
                    t1.text = "🗑 DELETED  ${m.sender}  ·  $time"
                    t1.setTextColor(Color.parseColor("#D32F2F"))
                } else {
                    t1.text = "${m.sender}  ·  $time"
                    t1.setTextColor(t2.textColors)
                }
                t2.text = m.text
                return v
            }
        }
    }
}
