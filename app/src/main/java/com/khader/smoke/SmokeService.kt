package com.khader.smoke

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.view.WindowManager
import android.view.WindowManager.LayoutParams as LP

class SmokeService : Service() {
  private var view: SmokeView? = null
  override fun onBind(i: Intent?) = null

  override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
    getSystemService(NotificationManager::class.java)
      .createNotificationChannel(NotificationChannel("s", "Smoke", NotificationManager.IMPORTANCE_LOW))
    val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    startForeground(1, Notification.Builder(this, "s").setSmallIcon(android.R.drawable.star_on)
      .setContentTitle("إطار الدخان يعمل").setContentIntent(open).build())
    val wm = getSystemService(WindowManager::class.java)
    val lp = LP(LP.MATCH_PARENT, LP.MATCH_PARENT, LP.TYPE_APPLICATION_OVERLAY,
      LP.FLAG_NOT_FOCUSABLE or LP.FLAG_NOT_TOUCHABLE or LP.FLAG_LAYOUT_IN_SCREEN or LP.FLAG_LAYOUT_NO_LIMITS,
      PixelFormat.TRANSLUCENT)
    lp.alpha = getSharedPreferences("s", 0).getInt("alpha", 70).coerceAtMost(80) / 100f
    if (Build.VERSION.SDK_INT >= 28) lp.layoutInDisplayCutoutMode = LP.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    if (Build.VERSION.SDK_INT >= 30) lp.fitInsetsTypes = 0
    val v = view
    if (v == null) view = SmokeView(this).also { it.reload(); wm.addView(it, lp) }
    else { v.reload(); wm.updateViewLayout(v, lp) }
    return START_STICKY
  }

  override fun onDestroy() {
    view?.let { getSystemService(WindowManager::class.java).removeView(it) }
    view = null
  }
}
