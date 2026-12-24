package com.killer.systemservice

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val status = findViewById<TextView>(R.id.txtStatus)
        val output = findViewById<TextView>(R.id.txtResults)
        findViewById<Button>(R.id.btnScan).setOnClickListener {
            status.text = "正在读取应用清单…"
            output.text = ""
            Thread {
                val apps = packageManager.getInstalledApplications(0).sortedBy { it.packageName }
                val report = buildString {
                    append("共读取到 ").append(apps.size).append(" 个应用条目。\n\n")
                    append("注意：应用名称、系统标记、无图标或权限数量都不能单独证明恶意。\n\n")
                    apps.forEach { app ->
                        val label = try { packageManager.getApplicationLabel(app).toString() } catch (_: Exception) { "未知名称" }
                        val type = if ((app.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0) "系统/预装" else "用户安装"
                        append("[").append(type).append("] ").append(label).append("\n")
                        append(app.packageName).append("\n\n")
                    }
                }
                runOnUiThread {
                    status.text = "基础检查完成：" + apps.size + " 个应用"
                    output.text = report
                }
            }.start()
        }
    }
}
