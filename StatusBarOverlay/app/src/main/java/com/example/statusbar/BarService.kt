package com.example.statusbar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BarService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var cm: ConnectivityManager
    private var bar: View? = null
    private lateinit var time: TextView
    private lateinit var day: TextView
    private lateinit var label: TextView
    private lateinit var mailN: TextView
    private lateinit var chatN: TextView
    private lateinit var net: ImageView
    private lateinit var sig: SignalView
    private lateinit var batt: BatteryView

    private val fTime = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fDay = SimpleDateFormat("EEE", Locale.getDefault())
    private val labels = listOf("Contacts", "Messages", "Calendar", "Phone")
    private var labelIdx = 0

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            if (i.action == Intent.ACTION_BATTERY_CHANGED) battery(i) else clock()
        }
    }
    private val netCb = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(n: Network, caps: NetworkCapabilities) = bars(caps)
        override fun onLost(n: Network) = bars(null)
    }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("bar", "Status bar", NotificationManager.IMPORTANCE_MIN))
        startForeground(1, Notification.Builder(this, "bar")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Status bar running").build())
        if (bar == null) build()
        return START_STICKY
    }

    private fun build() {
        wm = getSystemService(WindowManager::class.java)
        cm = getSystemService(ConnectivityManager::class.java)
        val v = LayoutInflater.from(this).inflate(R.layout.bar, null)
        time = v.findViewById(R.id.time); day = v.findViewById(R.id.day)
        label = v.findViewById(R.id.label); mailN = v.findViewById(R.id.mailN)
        chatN = v.findViewById(R.id.chatN); net = v.findViewById(R.id.net)
        sig = v.findViewById(R.id.sig); batt = v.findViewById(R.id.battery)
        label.setOnClickListener { labelIdx = (labelIdx + 1) % labels.size; label.text = labels[labelIdx] }

        val h = (116 * resources.displayMetrics.density).toInt()
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        wm.addView(v, lp)
        bar = v

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK); addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED); addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        val sticky = ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        sticky?.let { battery(it) }
        clock()
        cm.registerDefaultNetworkCallback(netCb)
        NotifListener.onChange = { counts() }
        counts()
    }

    private fun clock() {
        val d = Date()
        time.text = fTime.format(d); day.text = fDay.format(d)
    }

    private fun battery(i: Intent) {
        val lvl = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) * 100 /
            i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        batt.segments = when { lvl > 66 -> 3; lvl > 33 -> 2; lvl > 8 -> 1; else -> 0 }
    }

    private fun bars(caps: NetworkCapabilities?) {
        val n = if (caps == null) 0 else {
            val k = caps.linkDownstreamBandwidthKbps
            if (k < 1000) 1 else if (k < 20000) 2 else 3
        }
        bar?.post { sig.bars = n; net.alpha = if (caps == null) 0.25f else 1f }
    }

    private fun counts() {
        bar?.post { mailN.text = NotifListener.mail.toString(); chatN.text = NotifListener.chat.toString() }
    }

    override fun onDestroy() {
        NotifListener.onChange = null
        try { unregisterReceiver(receiver); cm.unregisterNetworkCallback(netCb) } catch (_: Exception) {}
        bar?.let { wm.removeView(it) }
        bar = null
        super.onDestroy()
    }
}
