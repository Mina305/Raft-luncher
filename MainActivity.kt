package com.raftlauncher

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.view.Gravity
import android.widget.*
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MainActivity : Activity() {
    private lateinit var path: TextView
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("launcher", MODE_PRIVATE) }
    private val folder: Uri? get() = prefs.getString("folder", null)?.let(Uri::parse)

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        root.addView(text("RAFT", 48f, Color.rgb(255, 170, 60)))
        root.addView(text("Android Launcher", 18f, Color.LTGRAY))
        root.addView(button("Select Game Folder") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 1)
        })
        path = text("", 14f, Color.GRAY).also(root::addView)
        root.addView(button("فحص ملفات اللعبة والجهاز") { check() })
        status = text("محرك التشغيل: غير مدمج بعد (المرحلة 1)", 15f, Color.WHITE)
        root.addView(status)
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.rgb(12, 18, 28))
            fitsSystemWindows = true
            addView(root)
        })
        showPath()
    }

    private fun text(s: String, size: Float, color: Int) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(0, 16, 0, 16)
    }

    private fun button(s: String, action: () -> Unit) = Button(this).apply {
        text = s
        setOnClickListener { action() }
    }

    private fun showPath() {
        path.text = folder?.let { DocumentsContract.getTreeDocumentId(it) } ?: "لم يتم اختيار مجلد"
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        val uri = data?.data ?: return
        if (request != 1 || result != RESULT_OK) return
        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        prefs.edit().putString("folder", uri.toString()).apply()
        showPath()
        check()
    }

    /** name -> (documentId, isDirectory) */
    private fun list(tree: Uri): Map<String, Pair<String, Boolean>> {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            tree, DocumentsContract.getTreeDocumentId(tree))
        val columns = arrayOf(Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_DOCUMENT_ID, Document.COLUMN_MIME_TYPE)
        val out = mutableMapOf<String, Pair<String, Boolean>>()
        contentResolver.query(children, columns, null, null, null)?.use { c ->
            while (c.moveToNext()) out[c.getString(0).lowercase()] =
                c.getString(1) to (c.getString(2) == Document.MIME_TYPE_DIR)
        }
        return out
    }

    private fun isX64(tree: Uri, id: String): Boolean {
        val bytes = ByteArray(4096)
        var n = 0
        contentResolver.openInputStream(DocumentsContract.buildDocumentUriUsingTree(tree, id))?.use {
            while (n < bytes.size) {
                val r = it.read(bytes, n, bytes.size - n)
                if (r < 0) break
                n += r
            }
        }
        if (n < 64 || bytes[0] != 'M'.code.toByte() || bytes[1] != 'Z'.code.toByte()) return false
        val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val pe = b.getInt(0x3C)
        if (pe < 0 || pe > n - 6) return false
        return b.getInt(pe) == 0x4550 && (b.getShort(pe + 4).toInt() and 0xFFFF) == 0x8664
    }

    private fun check() {
        val tree = folder ?: run { status.text = "اختر مجلد اللعبة أولاً"; return }
        try {
            val files = list(tree)
            val report = StringBuilder()
            fun line(ok: Boolean, name: String) = report.appendLine("${if (ok) "✅" else "❌"} $name")
            val exe = files["raft.exe"]
            line(exe != null, "Raft.exe")
            if (exe != null) line(isX64(tree, exe.first), "Raft.exe بصيغة x64")
            line(files["unityplayer.dll"]?.second == false, "UnityPlayer.dll")
            line(files["raft_data"]?.second == true, "Raft_Data")

            val mem = ActivityManager.MemoryInfo()
            getSystemService(ActivityManager::class.java).getMemoryInfo(mem)
            line("arm64-v8a" in Build.SUPPORTED_ABIS, "ARM64")
            report.appendLine("الجهاز: ${Build.MODEL}، Android ${Build.VERSION.RELEASE}")
            report.appendLine("RAM الكلية: %.1f GB (الحد الأدنى للعبة على PC: 6 GB)"
                .format(mem.totalMem / 1073741824.0))
            report.append("محرك التشغيل: غير مدمج بعد")
            status.text = report
        } catch (e: Exception) {
            status.text = "تعذرت قراءة المجلد، أعد اختياره.\n${e.message}"
        }
    }
}
