package com.example.habittracker.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.domain.HabitUnit

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdDate: String,
    @ColumnInfo(defaultValue = "BLUE") val color: HabitColor = HabitColor.BLUE,
    @ColumnInfo(defaultValue = "BOOK") val icon: HabitIcon = HabitIcon.BOOK,
    /** Күндік мақсат: 2000 мл, 30 минут немесе жай ғана 1 рет. */
    @ColumnInfo(defaultValue = "1") val goal: Int = 1,
    @ColumnInfo(defaultValue = "TIMES") val unit: HabitUnit = HabitUnit.TIMES,
    /** «+» бір басылғанда қосылатын мөлшер. */
    @ColumnInfo(defaultValue = "1") val step: Int = 1,
    /** «20:30» түрінде, null = еске салу жоқ. */
    val reminderTime: String? = null
)
