package com.example.aviatorhacker

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rvApps = findViewById<RecyclerView>(R.id.rvApps)
        val btnChangeLauncher = findViewById<Button>(R.id.btnChangeLauncher)

        rvApps.layoutManager = LinearLayoutManager(this)
        rvApps.adapter = AppAdapter(loadInstalledApps())

        btnChangeLauncher.setOnClickListener {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Intentionally empty for launcher
            }
        })
    }

    private fun loadInstalledApps(): List<AppInfoItem> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveList = pm.queryIntentActivities(intent, 0)
        return resolveList
            .map { info ->
                AppInfoItem(
                    label = info.loadLabel(pm).toString(),
                    packageName = info.activityInfo.packageName,
                    icon = info.loadIcon(pm)
                )
            }
            .filter { it.packageName != packageName }
            .sortedBy { it.label.lowercase() }
    }
}
