package com.tony.mcmarketplace

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {
    private val green = Color.rgb(85, 214, 107)
    private val bg = Color.rgb(16, 21, 16)
    private val panel = Color.rgb(29, 38, 29)
    private val muted = Color.rgb(174, 190, 174)
    private val PICK_ADDON = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun render() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(24))
        }
        scroll.addView(root)

        val brand = TextView(this).apply {
            text = "TONY  MC MARKETPLACE"
            textSize = 23f
            setTextColor(green)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(brand)
        root.addView(TextView(this).apply {
            text = "OFFLINE EDITION  •  BEDROCK ADD-ONS"
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(6), 0, dp(20))
        })

        val intro = TextView(this).apply {
            text = "Add-on gratis, tanpa marketplace eksternal"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        root.addView(intro)
        root.addView(TextView(this).apply {
            text = "Katalog bawaan bekerja offline. Impor file ke Minecraft, lalu aktifkan pack dari pengaturan world."
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(8), 0, dp(18))
        })

        addCard(root, "TONY Starter Pack", "Contoh behavior pack ringan. Berisi fungsi /function tony/hello untuk menguji impor pack.") {
            importBundledAddon()
        }

        val section = TextView(this).apply {
            text = "ADD-ON DARI PENYIMPANAN"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(green)
            setPadding(0, dp(22), 0, dp(8))
        }
        root.addView(section)
        addButton(root, "Pilih .mcaddon / .mcpack / .mcworld", green, Color.BLACK) {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                    "application/octet-stream",
                    "application/zip",
                    "application/x-mcaddon",
                    "application/x-mcpack"
                ))
            }
            startActivityForResult(intent, PICK_ADDON)
        }

        root.addView(TextView(this).apply {
            text = "Catatan: aplikasi ini tidak mengunduh add-on dari internet. Koleksi bawaan hanya bertambah jika file add-on baru dimasukkan ke project dan APK dibangun ulang."
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(18), 0, 0)
        })
        setContentView(scroll)
    }

    private fun addCard(parent: LinearLayout, title: String, description: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            setBackgroundColor(panel)
        }
        card.addView(TextView(this).apply {
            text = title
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        card.addView(TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(7), 0, dp(13))
        })
        val button = Button(this).apply {
            text = "IMPORT KE MINECRAFT"
            setTextColor(Color.BLACK)
            setBackgroundColor(green)
            setOnClickListener { action() }
        }
        card.addView(button)
        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(10)
        parent.addView(card, params)
    }

    private fun addButton(parent: LinearLayout, label: String, color: Int, textColor: Int, action: () -> Unit) {
        val b = Button(this).apply {
            text = label
            setTextColor(textColor)
            setBackgroundColor(color)
            setOnClickListener { action() }
        }
        parent.addView(b, LinearLayout.LayoutParams(-1, -2))
    }

    private fun importBundledAddon() {
        try {
            val input = assets.open("addons/TONY_Starter_Pack.mcaddon")
            val outFile = java.io.File(cacheDir, "TONY_Starter_Pack.mcaddon")
            input.use { src -> outFile.outputStream().use { dst -> src.copyTo(dst) } }
            val uri = androidx.core.content.FileProvider.getUriForFile(
                this, "$packageName.fileprovider", outFile
            )
            openMinecraft(uri, "application/octet-stream")
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menyiapkan add-on: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openMinecraft(uri: Uri, mime: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(Intent.createChooser(intent, "Impor add-on ke Minecraft"))
        } catch (e: Exception) {
            Toast.makeText(this, "Minecraft tidak ditemukan. Pastikan Minecraft Bedrock terpasang.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Legacy document picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_ADDON && resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            val name = uri.lastPathSegment ?: ""
            val mime = contentResolver.getType(uri) ?: "application/octet-stream"
            openMinecraft(uri, mime)
        }
    }
}
