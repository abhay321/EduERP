package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val admissionNo: String,
    val rollNo: String,
    val className: String,
    val section: String,
    val parentName: String,
    val parentPhone: String,
    val email: String,
    val qrCodeText: String,
    val performanceNotes: String = ""
)

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val employeeId: String,
    val subject: String,
    val phone: String,
    val email: String,
    val qualification: String
)

@Entity(tableName = "fee_records")
data class FeeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val title: String,
    val amount: Double,
    val paidAmount: Double,
    val dueDate: String,
    val isPaid: Boolean,
    val receiptNo: String = "",
    val paymentDate: String = ""
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetId: Int, // Student id or Teacher id
    val targetType: String, // "STUDENT" or "TEACHER"
    val date: String, // YYYY-MM-DD
    val status: String, // "PRESENT", "ABSENT", "LATE"
    val attendanceMethod: String // "QR", "GPS", "MANUAL"
)

@Entity(tableName = "homework")
data class Homework(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val subject: String,
    val className: String,
    val dueDate: String,
    val maxMarks: Int
)

@Entity(tableName = "exam_results")
data class ExamResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val subject: String,
    val examType: String, // "INTERNAL", "SEMESTER", "PRACTICAL"
    val marksObtained: Double,
    val maxMarks: Double,
    val grade: String
)

@Entity(tableName = "timetable_items")
data class TimetableItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val className: String,
    val subject: String,
    val teacherName: String,
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val startTime: String, // "09:00 AM"
    val endTime: String, // "10:00 AM"
    val classroom: String
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String,
    val sender: String,
    val targetAudience: String // "ALL", "TEACHERS", "STUDENTS", "PARENTS"
)
