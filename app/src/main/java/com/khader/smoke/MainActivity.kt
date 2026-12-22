package com.khader.smoke

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*
import java.io.File

class MainActivity : Activity() {
  private val prefs by lazy { getSharedPreferences("s", 0) }
  private var running = false
  private lateinit var box: LinearLayout

  override fun onCreate(s: Bundle?) {
    super.onCreate(s)
    box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 96); layoutDirection = View.LAYOUT_DIRECTION_RTL }
    setContentView(ScrollView(this).apply { addView(box) })
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
    button("تشغيل الإطار") {
      if (!Settings.canDrawOverlays(this))
        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
      else { running = true; apply() }
    }
    button("إيقاف") { running = false; stopService(Intent(this, SmokeService::class.java)) }
    label("الشكل")
    listOf("دخان صورتي", "خيوط", "سحب").forEachIndexed { i, n -> button(n) { save("shape", i) } }
    val row = LinearLayout(this)
    PICS.forEachIndexed { i, id ->
      row.addView(ImageView(this).apply {
        setImageBitmap(android.graphics.BitmapFactory.decodeResource(resources, id,
          android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }))
        adjustViewBounds = true; setPadding(8, 8, 8, 8)
        setOnClickListener { save("shape", i + 4) }
      }, LinearLayout.LayoutParams(220, 400))
    }
    box.addView(HorizontalScrollView(this).apply { addView(row) })
    button("اختيار صورة من المعرض") {
      startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE), 2)
    }
    slider("تدوير الألوان", "hue", 0, 360)
    slider("سماكة الإطار", "thick", 30, 50, 8)
    slider("الشفافية", "alpha", 70, 80, 10)
    slider("السرعة", "speed", 40, 100)
    slider("التأثر بحركة الجوال", "motion", 60, 100)
    label("تطوير: khader abo salha\nmankhader@gmail.com")
  }

  private fun label(t: String) = TextView(this).also { it.text = t; it.setPadding(0, 32, 0, 8); box.addView(it) }
  private fun button(t: String, f: () -> Unit) = box.addView(Button(this).apply { text = t; setOnClickListener { f() } })
  private fun apply() { if (running) startForegroundService(Intent(this, SmokeService::class.java)) }
  private fun save(k: String, v: Int) { prefs.edit().putInt(k, v).apply(); apply() }

  private fun slider(name: String, key: String, def: Int, top: Int, low: Int = 0) {
    label(name)
    box.addView(SeekBar(this).apply {
      max = top - low; progress = prefs.getInt(key, def) - low
      setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(s: SeekBar, p: Int, u: Boolean) {}
        override fun onStartTrackingTouch(s: SeekBar) {}
        override fun onStopTrackingTouch(s: SeekBar) = save(key, s.progress + low)
      })
    })
  }

  override fun onActivityResult(req: Int, res: Int, data: Intent?) {
    val uri = data?.data ?: return
    if (req != 2 || res != RESULT_OK) return
    contentResolver.openInputStream(uri)?.use { i -> File(filesDir, "custom").outputStream().use { i.copyTo(it) } }
    save("shape", 3)
  }
}
