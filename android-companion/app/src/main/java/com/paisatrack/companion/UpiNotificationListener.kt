package com.paisatrack.companion

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.text.TextUtils
import java.util.Locale
import java.util.UUID

class UpiNotificationListener : NotificationListenerService() {
 override fun onNotificationPosted(sbn: StatusBarNotification) {
  val source = when (sbn.packageName) {
   "com.phonepe.app" -> "PhonePe"
   "com.google.android.apps.nbu.paisa.user" -> "Google Pay"
   "net.one97.paytm" -> "Paytm"
   else -> return
  }
  val extras = sbn.notification.extras
  val parts = mutableListOf<CharSequence?>()
  parts += extras.getCharSequence("android.title")
  parts += extras.getCharSequence("android.text")
  parts += extras.getCharSequence("android.bigText")
  extras.getCharSequenceArray("android.textLines")?.let { parts.addAll(it) }
  val message = TextUtils.join(" ", parts.filterNotNull()).toString()
  if (message.isBlank()) return
  val lower = message.lowercase(Locale.ROOT)
  val outgoing = listOf("paid", "sent", "debited", "payment to", "paid to", "you have paid", "txn successful").any { lower.contains(it) }
  val incoming = listOf("received", "credited", "payment received", "you got", "money added").any { lower.contains(it) }
  if (outgoing == incoming) return
  val match = Regex("""(?:₹|rs\.?\s*|inr\s*)([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE).find(message) ?: return
  val amount = match.groupValues[1].replace(",", "").toBigDecimalOrNull() ?: return
  val paise = try { amount.movePointRight(2).longValueExact() } catch (_: Exception) { return }
  if (paise <= 0L) return
  ExpenseStore.add(applicationContext, Expense(UUID.randomUUID().toString(), source,
   if (outgoing) "Expense" else "Income", paise, sbn.postTime))
 }
}
