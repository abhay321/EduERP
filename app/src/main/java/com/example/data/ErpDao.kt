package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ErpDao {

    // Students
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY name ASC")
    fun getAllTeachers(): Flow<List<Teacher>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: Teacher)

    // Fee Records
    @Query("SELECT * FROM fee_records ORDER BY dueDate DESC")
    fun getAllFees(): Flow<List<FeeRecord>>

    @Query("SELECT * FROM fee_records WHERE studentId = :studentId ORDER BY dueDate DESC")
    fun getFeesForStudent(studentId: Int): Flow<List<FeeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeRecord(feeRecord: FeeRecord)

    @Update
    suspend fun updateFeeRecord(feeRecord: FeeRecord)

    // Attendance Records
    @Query("SELECT * FROM attendance_records ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE targetId = :targetId AND targetType = :type ORDER BY date DESC")
    fun getAttendanceForTarget(targetId: Int, type: String): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord)

    // Homework
    @Query("SELECT * FROM homework ORDER BY dueDate ASC")
    fun getAllHomework(): Flow<List<Homework>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: Homework)

    // Exam Results
    @Query("SELECT * FROM exam_results ORDER BY studentName ASC")
    fun getAllExamResults(): Flow<List<ExamResult>>

    @Query("SELECT * FROM exam_results WHERE studentId = :studentId")
    fun getExamResultsForStudent(studentId: Int): Flow<List<ExamResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamResult(result: ExamResult)

    // Timetable Items
    @Query("SELECT * FROM timetable_items ORDER BY className ASC, dayOfWeek ASC, startTime ASC")
    fun getAllTimetableItems(): Flow<List<TimetableItem>>

    @Query("SELECT * FROM timetable_items WHERE className = :className ORDER BY dayOfWeek ASC, startTime ASC")
    fun getTimetableForClass(className: String): Flow<List<TimetableItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableItem(item: TimetableItem)

    // Notices
    @Query("SELECT * FROM notices ORDER BY date DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice)
}
