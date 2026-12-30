package com.paisatrack.companion

import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
 private lateinit var content: LinearLayout
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val scroll = ScrollView(this)
  content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 28, 28, 28) }
  scroll.addView(content)
  setContentView(scroll)
  render()
 }
 override fun onResume() {
  super.onResume()
  if (::content.isInitialized) render()
 }
 private fun render() {
  content.removeAllViews()
  fun label(value: String, size: Float = 16f, bold: Boolean = false) {
   content.addView(TextView(this).apply {
    text = value; textSize = size
    if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    setPadding(0, 10, 0, 10)
   })
  }
  fun action(title: String, callback: () -> Unit) {
   content.addView(Button(this).apply { text = title; setOnClickListener { callback() } },
    ViewGroup.LayoutParams(-1, -2))
  }
  label("PaisaTrack", 28f, true)
  label("UPI notification companion")
  val active = Build.VERSION.SDK_INT >= 27 &&
   (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
    .isNotificationListenerAccessGranted(android.content.ComponentName(this, UpiNotificationListener::class.java))
  label(if (active) "Detection permission: Enabled" else "Detection permission: Not enabled", 16f, true)
  action("Enable notification access") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
  label("Supported: PhonePe • Google Pay • Paytm")
  label("Eligible payment notifications are inspected only after permission is granted. Minimal transaction data stays on this phone; nothing is uploaded.")
  label("Recent detected transactions", 20f, true)
  val items = ExpenseStore.read(this)
  if (items.isEmpty()) label("No transactions detected yet. Keep payment notifications enabled.")
  items.forEach { e ->
   val amount = "₹" + String.format(Locale.US, "%.2f", e.amountPaise / 100.0)
   val date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(e.timestamp))
   label("$date • \${e.source}\n\${e.direction}: $amount")
  }
  action("Export CSV") { shareCsv(items) }
  action("Clear local transactions") { ExpenseStore.clear(this); render() }
  label("Best-effort detection only: wording, language and versions vary. Some transactions may be missed. This is not a complete bank statement.", 13f)
 }
 private fun shareCsv(items: List<Expense>) {
  val csv = buildString {
   appendLine("date,source,type,amount_inr")
   items.forEach { e ->
    val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(e.timestamp))
    appendLine("$date,\"\${e.source}\",\${e.direction},\${"%.2f".format(Locale.US, e.amountPaise / 100.0)}")
   }
  }
  val send = Intent(Intent.ACTION_SEND).apply {
   type = "text/csv"
   putExtra(Intent.EXTRA_SUBJECT, "PaisaTrack transactions")
   putExtra(Intent.EXTRA_TEXT, csv)
  }
  startActivity(Intent.createChooser(send, "Share transaction CSV"))
 }
}
