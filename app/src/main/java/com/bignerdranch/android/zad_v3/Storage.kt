package com.bignerdranch.android.zad_v3

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object Storage {
    private const val PREFS = "recipes"
    private const val KEY_HISTORY = "history"
    private const val KEY_LAST = "last"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun saveLast(context: Context, recipe: Recipe) {
        prefs(context).edit().putString(KEY_LAST, Gson().toJson(recipe)).apply()
        addToHistory(context, recipe)
    }

    fun getLast(context: Context): Recipe? {
        val json = prefs(context).getString(KEY_LAST, null)
        return if (json != null) Gson().fromJson(json, Recipe::class.java) else null
    }

    private fun addToHistory(context: Context, recipe: Recipe) {
        val history = getHistory(context)
        history.add(recipe)
        prefs(context).edit().putString(KEY_HISTORY, Gson().toJson(history)).apply()
    }

    fun getHistory(context: Context): MutableList<Recipe> {
        val json = prefs(context).getString(KEY_HISTORY, "[]")
        return Gson().fromJson(json, object : TypeToken<MutableList<Recipe>>() {}.type)
    }

    fun clearHistory(context: Context) {
        prefs(context).edit().clear().apply()
    }
}