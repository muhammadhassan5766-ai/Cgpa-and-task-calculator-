package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val creditHours: Int,
    val grade: String,     // E.g., "A", "A-", "B+", etc.
    val marks: Int,        // 0 to 100
    val semesterId: Int = 1
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val subject: String,
    val dueDate: Long,              // Timestamp
    val priority: String,           // "High", "Medium", "Low"
    val isCompleted: Boolean = false,
    val type: String = "Assignment" // "Assignment" or "Quiz"
)

enum class BahriaGrade(val label: String, val minMarks: Int, val maxMarks: Int, val gp: Double) {
    A("A", 85, 100, 4.00),
    A_MINUS("A-", 80, 84, 3.67),
    B_PLUS("B+", 75, 79, 3.33),
    B("B", 71, 74, 3.00),
    B_MINUS("B-", 68, 70, 2.67),
    C_PLUS("C+", 64, 67, 2.33),
    C("C", 60, 63, 2.00),
    C_MINUS("C-", 57, 59, 1.67),
    D_PLUS("D+", 53, 56, 1.33),
    D("D", 50, 52, 1.00),
    F("F", 0, 49, 0.00);

    companion object {
        fun fromMarks(marks: Int): BahriaGrade {
            return values().firstOrNull { marks in it.minMarks..it.maxMarks } ?: F
        }

        fun fromGradeString(grade: String): BahriaGrade {
            return values().firstOrNull { it.label.equals(grade, ignoreCase = true) } ?: F
        }
    }
}
