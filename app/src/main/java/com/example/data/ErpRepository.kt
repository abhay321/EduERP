package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ErpRepository(private val erpDao: ErpDao) {

    // Students
    val allStudents: Flow<List<Student>> = erpDao.getAllStudents()
    suspend fun insertStudent(student: Student) = withContext(Dispatchers.IO) {
        erpDao.insertStudent(student)
    }
    suspend fun updateStudent(student: Student) = withContext(Dispatchers.IO) {
        erpDao.updateStudent(student)
    }

    // Teachers
    val allTeachers: Flow<List<Teacher>> = erpDao.getAllTeachers()
    suspend fun insertTeacher(teacher: Teacher) = withContext(Dispatchers.IO) {
        erpDao.insertTeacher(teacher)
    }

    // Fee Records
    val allFees: Flow<List<FeeRecord>> = erpDao.getAllFees()
    fun getFeesForStudent(studentId: Int): Flow<List<FeeRecord>> = erpDao.getFeesForStudent(studentId)
    suspend fun insertFeeRecord(feeRecord: FeeRecord) = withContext(Dispatchers.IO) {
        erpDao.insertFeeRecord(feeRecord)
    }
    suspend fun updateFeeRecord(feeRecord: FeeRecord) = withContext(Dispatchers.IO) {
        erpDao.updateFeeRecord(feeRecord)
    }

    // Attendance Records
    val allAttendance: Flow<List<AttendanceRecord>> = erpDao.getAllAttendance()
    fun getAttendanceForTarget(targetId: Int, type: String): Flow<List<AttendanceRecord>> =
        erpDao.getAttendanceForTarget(targetId, type)
    suspend fun insertAttendance(record: AttendanceRecord) = withContext(Dispatchers.IO) {
        erpDao.insertAttendance(record)
    }

    // Homework
    val allHomework: Flow<List<Homework>> = erpDao.getAllHomework()
    suspend fun insertHomework(homework: Homework) = withContext(Dispatchers.IO) {
        erpDao.insertHomework(homework)
    }

    // Exam Results
    val allExamResults: Flow<List<ExamResult>> = erpDao.getAllExamResults()
    fun getExamResultsForStudent(studentId: Int): Flow<List<ExamResult>> = erpDao.getExamResultsForStudent(studentId)
    suspend fun insertExamResult(result: ExamResult) = withContext(Dispatchers.IO) {
        erpDao.insertExamResult(result)
    }

    // Timetable Items
    val allTimetableItems: Flow<List<TimetableItem>> = erpDao.getAllTimetableItems()
    fun getTimetableForClass(className: String): Flow<List<TimetableItem>> = erpDao.getTimetableForClass(className)
    suspend fun insertTimetableItem(item: TimetableItem) = withContext(Dispatchers.IO) {
        erpDao.insertTimetableItem(item)
    }

    // Notices
    val allNotices: Flow<List<Notice>> = erpDao.getAllNotices()
    suspend fun insertNotice(notice: Notice) = withContext(Dispatchers.IO) {
        erpDao.insertNotice(notice)
    }

    // Database Seeding
    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val studentList = erpDao.getAllStudents().first()
        if (studentList.isEmpty()) {
            // Seed Students
            val s1 = Student(
                name = "Aarav Sharma", admissionNo = "ADM2026001", rollNo = "10",
                className = "Class 10-A", section = "A", parentName = "Rajesh Sharma",
                parentPhone = "+91 98765 43210", email = "aarav.s@college.edu.in",
                qrCodeText = "STU_ADM2026001_AARAV",
                performanceNotes = "Aarav has shown exceptional skills in math and science. Attendance is excellent. Keep it up!"
            )
            val s2 = Student(
                name = "Diya Patel", admissionNo = "ADM2026002", rollNo = "15",
                className = "Class 10-A", section = "A", parentName = "Mahendra Patel",
                parentPhone = "+91 98123 45678", email = "diya.p@college.edu.in",
                qrCodeText = "STU_ADM2026002_DIYA",
                performanceNotes = "Diya excels in humanities and extra-curricular activities. Needs slight focus on algebra."
            )
            val s3 = Student(
                name = "Arjun Nair", admissionNo = "ADM2026003", rollNo = "03",
                className = "Class 12-B", section = "B", parentName = "Suresh Nair",
                parentPhone = "+91 94470 12345", email = "arjun.n@college.edu.in",
                qrCodeText = "STU_ADM2026003_ARJUN",
                performanceNotes = "Arjun is a consistent top performer in computer science. Well behaved and very punctual."
            )
            val s4 = Student(
                name = "Ananya Rao", admissionNo = "ADM2026004", rollNo = "21",
                className = "Class 12-B", section = "B", parentName = "Prabhakar Rao",
                parentPhone = "+91 90001 23456", email = "ananya.r@college.edu.in",
                qrCodeText = "STU_ADM2026004_ANANYA",
                performanceNotes = "Ananya has high creative writing ability. Attentive and active in class discussions."
            )
            val s5 = Student(
                name = "Rohan Verma", admissionNo = "ADM2026005", rollNo = "24",
                className = "Class 11-A", section = "A", parentName = "Vinay Verma",
                parentPhone = "+91 99887 76655", email = "rohan.v@college.edu.in",
                qrCodeText = "STU_ADM2026005_ROHAN",
                performanceNotes = "Rohan shows rapid improvement in physics. Sports-oriented profile."
            )

            erpDao.insertStudent(s1)
            erpDao.insertStudent(s2)
            erpDao.insertStudent(s3)
            erpDao.insertStudent(s4)
            erpDao.insertStudent(s5)

            // Seed Teachers
            erpDao.insertTeacher(Teacher(name = "Mrs. Sunita Sharma", employeeId = "TCH001", subject = "Mathematics", phone = "+91 98888 77777", email = "sunita.sharma@edu.in", qualification = "M.Sc. B.Ed."))
            erpDao.insertTeacher(Teacher(name = "Dr. Ramesh Kumar", employeeId = "TCH002", subject = "Physics", phone = "+91 97777 66666", email = "ramesh.kumar@edu.in", qualification = "Ph.D. in Physics"))
            erpDao.insertTeacher(Teacher(name = "Mr. Venkat Rao", employeeId = "TCH003", subject = "English Literature", phone = "+91 96666 55555", email = "venkat.rao@edu.in", qualification = "M.A. English"))
            erpDao.insertTeacher(Teacher(name = "Mrs. Priya Patel", employeeId = "TCH004", subject = "Chemistry", phone = "+91 95555 44444", email = "priya.patel@edu.in", qualification = "M.Sc. B.Ed."))

            // Seed Fee Records (for student id 1, 2, 3)
            erpDao.insertFeeRecord(FeeRecord(studentId = 1, studentName = "Aarav Sharma", title = "Academic Fee (Term 1)", amount = 25000.0, paidAmount = 25000.0, dueDate = "2026-06-15", isPaid = true, receiptNo = "REC-2026-1049", paymentDate = "2026-06-10"))
            erpDao.insertFeeRecord(FeeRecord(studentId = 1, studentName = "Aarav Sharma", title = "Bus Transport Fee", amount = 6000.0, paidAmount = 0.0, dueDate = "2026-07-20", isPaid = false))
            erpDao.insertFeeRecord(FeeRecord(studentId = 2, studentName = "Diya Patel", title = "Academic Fee (Term 1)", amount = 25000.0, paidAmount = 15000.0, dueDate = "2026-06-15", isPaid = false))
            erpDao.insertFeeRecord(FeeRecord(studentId = 3, studentName = "Arjun Nair", title = "Academic Fee (Term 1)", amount = 28000.0, paidAmount = 28000.0, dueDate = "2026-06-15", isPaid = true, receiptNo = "REC-2026-1188", paymentDate = "2026-06-12"))
            erpDao.insertFeeRecord(FeeRecord(studentId = 3, studentName = "Arjun Nair", title = "Hostel & Mess Charges", amount = 15000.0, paidAmount = 15000.0, dueDate = "2026-07-05", isPaid = true, receiptNo = "REC-2026-1201", paymentDate = "2026-07-01"))
            erpDao.insertFeeRecord(FeeRecord(studentId = 4, studentName = "Ananya Rao", title = "Academic Fee (Term 1)", amount = 28000.0, paidAmount = 0.0, dueDate = "2026-06-15", isPaid = false))

            // Seed Attendance Records
            val dates = listOf("2026-07-01", "2026-07-02", "2026-07-03", "2026-07-06", "2026-07-07", "2026-07-08")
            for (date in dates) {
                erpDao.insertAttendance(AttendanceRecord(targetId = 1, targetType = "STUDENT", date = date, status = "PRESENT", attendanceMethod = "GPS"))
                erpDao.insertAttendance(AttendanceRecord(targetId = 2, targetType = "STUDENT", date = date, status = if (date == "2026-07-03") "ABSENT" else "PRESENT", attendanceMethod = "QR"))
                erpDao.insertAttendance(AttendanceRecord(targetId = 3, targetType = "STUDENT", date = date, status = "PRESENT", attendanceMethod = "QR"))
                erpDao.insertAttendance(AttendanceRecord(targetId = 4, targetType = "STUDENT", date = date, status = if (date == "2026-07-07") "ABSENT" else "PRESENT", attendanceMethod = "MANUAL"))
                erpDao.insertAttendance(AttendanceRecord(targetId = 5, targetType = "STUDENT", date = date, status = "PRESENT", attendanceMethod = "GPS"))
            }

            // Seed Homework
            erpDao.insertHomework(Homework(title = "Calculus Problem Set 3", description = "Solve questions 1-15 from Chapter 4 on Derivatives. Submit in PDF format.", subject = "Mathematics", className = "Class 12-B", dueDate = "2026-07-12", maxMarks = 50))
            erpDao.insertHomework(Homework(title = "Newton's Laws Lab Report", description = "Write detailed lab results for Newton's 2nd law experiment with error calculations.", subject = "Physics", className = "Class 11-A", dueDate = "2026-07-10", maxMarks = 30))
            erpDao.insertHomework(Homework(title = "Essay on Shakespearean Tragedy", description = "Submit a 1500-word critical review of Hamlet or Macbeth focusing on internal conflict.", subject = "English Literature", className = "Class 12-B", dueDate = "2026-07-15", maxMarks = 100))

            // Seed Exam Results
            erpDao.insertExamResult(ExamResult(studentId = 1, studentName = "Aarav Sharma", subject = "Mathematics", examType = "INTERNAL", marksObtained = 48.0, maxMarks = 50.0, grade = "A+"))
            erpDao.insertExamResult(ExamResult(studentId = 1, studentName = "Aarav Sharma", subject = "Physics", examType = "INTERNAL", marksObtained = 45.0, maxMarks = 50.0, grade = "A"))
            erpDao.insertExamResult(ExamResult(studentId = 2, studentName = "Diya Patel", subject = "Mathematics", examType = "INTERNAL", marksObtained = 35.0, maxMarks = 50.0, grade = "B"))
            erpDao.insertExamResult(ExamResult(studentId = 2, studentName = "Diya Patel", subject = "Physics", examType = "INTERNAL", marksObtained = 38.0, maxMarks = 50.0, grade = "B+"))
            erpDao.insertExamResult(ExamResult(studentId = 3, studentName = "Arjun Nair", subject = "Mathematics", examType = "SEMESTER", marksObtained = 95.0, maxMarks = 100.0, grade = "O"))
            erpDao.insertExamResult(ExamResult(studentId = 3, studentName = "Arjun Nair", subject = "Physics", examType = "SEMESTER", marksObtained = 92.0, maxMarks = 100.0, grade = "A+"))

            // Seed Timetable Items
            erpDao.insertTimetableItem(TimetableItem(className = "Class 10-A", subject = "Mathematics", teacherName = "Mrs. Sunita Sharma", dayOfWeek = "Monday", startTime = "09:00 AM", endTime = "10:00 AM", classroom = "Room 101"))
            erpDao.insertTimetableItem(TimetableItem(className = "Class 10-A", subject = "Physics", teacherName = "Dr. Ramesh Kumar", dayOfWeek = "Monday", startTime = "10:00 AM", endTime = "11:00 AM", classroom = "Physics Lab"))
            erpDao.insertTimetableItem(TimetableItem(className = "Class 10-A", subject = "English Literature", teacherName = "Mr. Venkat Rao", dayOfWeek = "Monday", startTime = "11:30 AM", endTime = "12:30 PM", classroom = "Room 101"))
            erpDao.insertTimetableItem(TimetableItem(className = "Class 12-B", subject = "Mathematics", teacherName = "Mrs. Sunita Sharma", dayOfWeek = "Tuesday", startTime = "10:00 AM", endTime = "11:00 AM", classroom = "Room 203"))
            erpDao.insertTimetableItem(TimetableItem(className = "Class 12-B", subject = "Chemistry", teacherName = "Mrs. Priya Patel", dayOfWeek = "Tuesday", startTime = "11:30 AM", endTime = "12:30 PM", classroom = "Chemistry Lab"))

            // Seed Notices
            erpDao.insertNotice(Notice(title = "Annual Science Exhibition 2026", content = "The College is hosting the Annual Science Exhibition on July 25th. All students of Class 10, 11, and 12 are encouraged to register their working models and prototypes before July 18th.", date = "2026-07-05", sender = "Principal's Office", targetAudience = "ALL"))
            erpDao.insertNotice(Notice(title = "Term 1 Tuition Fee Due Date Extended", content = "To facilitate hassle-free payments, the deadline for payment of Term 1 academic and transport fees has been extended to July 20th. Late fines will apply starting July 21st.", date = "2026-07-06", sender = "Finance Department", targetAudience = "PARENTS"))
            erpDao.insertNotice(Notice(title = "Faculty Meeting: Mid-Term Syllabus Review", content = "All Heads of Departments and Teachers are requested to attend a syllabus review meeting on Friday, July 10th, at 03:30 PM in the Main Conference Hall.", date = "2026-07-08", sender = "Vice Principal", targetAudience = "TEACHERS"))
        }
    }
}
