package com.expensetracker.data.local.converter

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalDateTime

class Converters {
    @TypeConverter
    fun fromDateTime(v: LocalDateTime): String = v.toString()
    @TypeConverter
    fun toDateTime(v: String): LocalDateTime = LocalDateTime.parse(v)
    @TypeConverter
    fun fromDate(v: LocalDate): String = v.toString()
    @TypeConverter
    fun toDate(v: String): LocalDate = LocalDate.parse(v)
}