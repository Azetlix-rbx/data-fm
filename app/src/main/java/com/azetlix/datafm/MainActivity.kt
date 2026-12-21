package com.azetlix.datafm

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import rikka.shizuku.Shizuku
import java.io.File

class MainActivity : Activity() {
    private var svc: IFileService? = null
    private var path = "/sdcard/Android/data"
    private var clip: String? = null
    private var cut = false
    private var items = listOf<String>()
    private lateinit var pathTv: TextView
    private lateinit var status: TextView
    private lateinit var list: ListView

    private val args by lazy {
        Shizuku.UserServiceArgs(ComponentName(packageName, FileService::class.java.name))
            .daemon(false).processNameSuffix("fs").version(1)
    }
    private val conn = object : ServiceConnection {
        override fun onServiceConnected(n: ComponentName, b: IBinder) {
            svc = IFileService.Stub.asInterface(b)
            runOnUiThread { status.text = "Shizuku подключён"; refresh() }
        }
        override fun onServiceDisconnected(n: ComponentName) { svc = null }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16, 48, 16, 16) }
        pathTv = TextView(this); status = TextView(this).apply { text = "Подключаюсь к Shizuku…" }
        val bar = LinearLayout(this)
        fun btn(t: String, f: () -> Unit) {
            bar.addView(Button(this).apply { text = t; setOnClickListener { f() } },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        btn("Вверх") { go(File(path).parent ?: "/") }
        btn("Data") { go("/sdcard/Android/data") }
        btn("Download") { go("/sdcard/Download") }
        btn("Папка") { newDir() }
        btn("Вставить") { paste() }
        list = ListView(this)
        root.addView(pathTv); root.addView(status); root.addView(bar)
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        list.setOnItemClickListener { _, _, i, _ -> val p = parts(items[i]); if (p[0] == "d") go("$path/${p[2]}") }
        list.setOnItemLongClickListener { _, _, i, _ -> menu(parts(items[i])[2]); true }

        Shizuku.addBinderReceivedListenerSticky { connect() }
        Shizuku.addRequestPermissionResultListener { _, r ->
            if (r == PackageManager.PERMISSION_GRANTED) connect() else status.text = "Разрешение не выдано"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching { Shizuku.unbindUserService(args, conn, true) }
    }

    private fun parts(s: String) = s.split("|", limit = 3)

    private fun connect() {
        if (svc != null) return
        if (!Shizuku.pingBinder()) { status.text = "Запусти Shizuku и вернись в приложение"; return }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) { Shizuku.requestPermission(1); return }
        Shizuku.bindUserService(args, conn)
    }

    private fun go(p: String) { path = p; refresh() }

    private fun refresh() {
        val s = svc ?: return
        pathTv.text = path
        Thread {
            val r = s.list(path).toList()
            runOnUiThread {
                items = r
                list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, r.map {
                    val p = parts(it)
                    (if (p[0] == "d") "📁 " else "📄 ") + p[2] + if (p[0] == "f") "  (${p[1].toLong() / 1024} КБ)" else ""
                })
            }
        }.start()
    }

    private fun exec(msg: String, f: (IFileService) -> Boolean) {
        val s = svc ?: return
        status.text = "$msg…"
        Thread {
            val ok = f(s)
            runOnUiThread { status.text = msg + if (ok) ": готово" else ": ошибка"; refresh() }
        }.start()
    }

    private fun menu(name: String) {
        AlertDialog.Builder(this).setTitle(name)
            .setItems(arrayOf("Копировать", "Вырезать", "Удалить")) { _, w ->
                when (w) {
                    0 -> { clip = "$path/$name"; cut = false; status.text = "В буфере: $name" }
                    1 -> { clip = "$path/$name"; cut = true; status.text = "Вырезано: $name" }
                    2 -> exec("Удаление") { it.delete("$path/$name") }
                }
            }.show()
    }

    private fun paste() {
        val c = clip ?: run { status.text = "Буфер пуст"; return }
        val mv = cut
        if (mv) clip = null
        exec("Вставка") { if (mv) it.move(c, path) else it.copy(c, path) }
    }

    private fun newDir() {
        val e = EditText(this)
        AlertDialog.Builder(this).setTitle("Новая папка").setView(e)
            .setPositiveButton("Создать") { _, _ -> exec("Создание") { it.mkdir("$path/${e.text}") } }.show()
    }
}
