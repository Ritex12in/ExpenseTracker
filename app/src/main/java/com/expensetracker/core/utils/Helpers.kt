package com.expensetracker.core.utils

import androidx.compose.ui.graphics.Color
import com.expensetracker.R

fun Color.toHex(): String {
    val r = (red * 255).toInt()
    val g = (green * 255).toInt()
    val b = (blue * 255).toInt()
    return "#%02X%02X%02X".format(r, g, b)
}

fun String.toColor(): Color = try {
    val clean = this.removePrefix("#")
    val value = clean.toLong(16) or 0xFF000000
    Color(value.toInt())
} catch (_: Exception) {
    Color(0xFF00C896.toInt())
}

private val iconNameToRes: Map<String, Int> = mapOf(
    "ic_default" to R.drawable.ic_default,
    "ic_freelance" to R.drawable.ic_freelance,
    "ic_transport" to R.drawable.ic_transport,
    "ic_shield" to R.drawable.ic_shield,
    "ic_camera" to R.drawable.ic_camera,
    "ic_home" to R.drawable.ic_home,
)

fun iconResFromName(name: String): Int = iconNameToRes[name] ?: R.drawable.ic_default
fun iconResName(resId: Int): String =
    iconNameToRes.entries.firstOrNull { it.value == resId }?.key ?: "ic_default"