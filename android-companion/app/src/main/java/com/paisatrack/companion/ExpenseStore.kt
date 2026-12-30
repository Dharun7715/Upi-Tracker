package com.paisatrack.companion

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Expense(val id: String, val source: String, val direction: String, val amountPaise: Long, val timestamp: Long)

object ExpenseStore {
 private const val PREFS = "paisa_track_local"
 private const val KEY = "expenses"
 @Synchronized fun add(context: Context, expense: Expense): Boolean {
  val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
  val current = read(context)
  if (current.any { it.source == expense.source && it.direction == expense.direction &&
   it.amountPaise == expense.amountPaise && kotlin.math.abs(it.timestamp - expense.timestamp) < 90_000 }) return false
  val array = JSONArray()
  (listOf(expense) + current).take(500).forEach {
   array.put(JSONObject().put("id", it.id).put("source", it.source).put("direction", it.direction)
    .put("amountPaise", it.amountPaise).put("timestamp", it.timestamp))
  }
  prefs.edit().putString(KEY, array.toString()).apply()
  return true
 }
 fun read(context: Context): List<Expense> {
  val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
  return try {
   val a = JSONArray(raw)
   (0 until a.length()).map { i ->
    val o = a.getJSONObject(i)
    Expense(o.getString("id"), o.getString("source"), o.getString("direction"), o.getLong("amountPaise"), o.getLong("timestamp"))
   }.sortedByDescending { it.timestamp }
  } catch (_: Exception) { emptyList() }
 }
 fun clear(context: Context) {
  context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
 }
}
