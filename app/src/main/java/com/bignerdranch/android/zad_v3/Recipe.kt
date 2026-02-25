package com.bignerdranch.android.zad_v3


import java.text.SimpleDateFormat
import java.util.*

data class Recipe(
    val id: Int,
    var name: String,
    val imageUrl: String,
    var calories: Int = 0,
    val date: String = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
)