package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ErpRole {
    ADMIN, TEACHER, STUDENT, PARENT, ACCOUNTANT
}

enum class ErpLanguage(val label: String) {
    ENGLISH("English"),
    HINDI("हिन्दी (Hindi)"),
    KANNADA("ಕನ್ನಡ (Kannada)"),
    TELUGU("తెలుగు (Telugu)"),
    TAMIL("தமிழ் (Tamil)"),
    MARATHI("मराठी (Marathi)")
}

class ErpViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ErpRepository(database.erpDao())

    // UI Configuration State
    private val _currentRole = MutableStateFlow(ErpRole.ADMIN)
    val currentRole: StateFlow<ErpRole> = _currentRole.asStateFlow()

    private val _currentLanguage = MutableStateFlow(ErpLanguage.ENGLISH)
    val currentLanguage: StateFlow<ErpLanguage> = _currentLanguage.asStateFlow()

    // Database Flows
    val students: StateFlow<List<Student>> = repository.allStudents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val teachers: StateFlow<List<Teacher>> = repository.allTeachers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val fees: StateFlow<List<FeeRecord>> = repository.allFees.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val attendance: StateFlow<List<AttendanceRecord>> = repository.allAttendance.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val homeworkList: StateFlow<List<Homework>> = repository.allHomework.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val examResults: StateFlow<List<ExamResult>> = repository.allExamResults.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val timetableItems: StateFlow<List<TimetableItem>> = repository.allTimetableItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notices: StateFlow<List<Notice>> = repository.allNotices.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Interactive Demo / UI State
    val selectedStudentId = MutableStateFlow<Int?>(1) // Default to first student Aarav Sharma
    
    // Active student flow
    val selectedStudent: StateFlow<Student?> = combine(students, selectedStudentId) { studentList, id ->
        studentList.find { it.id == id } ?: studentList.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Chat / AI Assistance State
    private val _chatHistory = MutableStateFlow<List<Pair<String, String>>>(
        listOf(
            "System" to "Welcome to the EduERP AI Smart Assistant! You can ask me to analyze attendance trends, predict student performance, or draft academic notices."
        )
    )
    val chatHistory: StateFlow<List<Pair<String, String>>> = _chatHistory.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // AI generated dynamic content
    private val _aiAttendanceInsight = MutableStateFlow("")
    val aiAttendanceInsight: StateFlow<String> = _aiAttendanceInsight.asStateFlow()

    private val _aiPerformancePrediction = MutableStateFlow("")
    val aiPerformancePrediction: StateFlow<String> = _aiPerformancePrediction.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    fun setRole(role: ErpRole) {
        _currentRole.value = role
    }

    fun setLanguage(language: ErpLanguage) {
        _currentLanguage.value = language
    }

    fun selectStudent(studentId: Int) {
        selectedStudentId.value = studentId
    }

    // Database Actions
    fun registerStudent(
        name: String,
        className: String,
        rollNo: String,
        parentName: String,
        parentPhone: String,
        email: String
    ) {
        viewModelScope.launch {
            val admNo = "ADM2026" + String.format("%03d", (students.value.size + 1))
            val newStudent = Student(
                name = name,
                admissionNo = admNo,
                rollNo = rollNo,
                className = className,
                section = "A",
                parentName = parentName,
                parentPhone = parentPhone,
                email = email,
                qrCodeText = "STU_${admNo}_${name.uppercase().replace(" ", "")}"
            )
            repository.insertStudent(newStudent)

            // Auto-create a pending tuition fee record for the new student
            val fee = FeeRecord(
                studentId = newStudent.id,
                studentName = newStudent.name,
                title = "Tuition Fee (Term 1)",
                amount = 25000.0,
                paidAmount = 0.0,
                dueDate = "2026-08-15",
                isPaid = false
            )
            repository.insertFeeRecord(fee)
        }
    }

    fun markAttendance(targetId: Int, type: String, status: String, method: String) {
        viewModelScope.launch {
            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val record = AttendanceRecord(
                targetId = targetId,
                targetType = type,
                date = currentDate,
                status = status,
                attendanceMethod = method
            )
            repository.insertAttendance(record)
        }
    }

    fun payFee(feeRecordId: Int, paymentAmount: Double) {
        viewModelScope.launch {
            val currentFeesList = fees.value
            val record = currentFeesList.find { it.id == feeRecordId }
            if (record != null) {
                val newPaidAmount = record.paidAmount + paymentAmount
                val isFullyPaid = newPaidAmount >= record.amount
                val updatedRecord = record.copy(
                    paidAmount = newPaidAmount,
                    isPaid = isFullyPaid,
                    receiptNo = if (isFullyPaid) "REC-2026-" + (1000 + (Math.random() * 9000).toInt()) else record.receiptNo,
                    paymentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                )
                repository.updateFeeRecord(updatedRecord)
            }
        }
    }

    fun uploadHomework(title: String, description: String, subject: String, className: String, dueDate: String, maxMarks: Int) {
        viewModelScope.launch {
            val newHomework = Homework(
                title = title,
                description = description,
                subject = subject,
                className = className,
                dueDate = dueDate,
                maxMarks = maxMarks
            )
            repository.insertHomework(newHomework)
        }
    }

    fun addNotice(title: String, content: String, audience: String) {
        viewModelScope.launch {
            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val notice = Notice(
                title = title,
                content = content,
                date = currentDate,
                sender = "Admin Office",
                targetAudience = audience
            )
            repository.insertNotice(notice)
        }
    }

    fun addExamResult(studentId: Int, subject: String, examType: String, marks: Double, max: Double) {
        viewModelScope.launch {
            val studentName = students.value.find { it.id == studentId }?.name ?: "Unknown Student"
            val pct = (marks / max) * 100
            val grade = when {
                pct >= 90 -> "O"
                pct >= 80 -> "A+"
                pct >= 70 -> "A"
                pct >= 60 -> "B+"
                pct >= 50 -> "B"
                else -> "C"
            }
            val result = ExamResult(
                studentId = studentId,
                studentName = studentName,
                subject = subject,
                examType = examType,
                marksObtained = marks,
                maxMarks = max,
                grade = grade
            )
            repository.insertExamResult(result)
        }
    }

    // AI Actions (Gemini Integration)
    fun askAiAssistant(userMessage: String) {
        viewModelScope.launch {
            if (userMessage.isBlank()) return@launch
            _chatHistory.value = _chatHistory.value + ("User" to userMessage)
            _isAiLoading.value = true

            // Gather context about our ERP to make Gemini highly relevant
            val studentCount = students.value.size
            val teacherCount = teachers.value.size
            val totalFeesToCollect = fees.value.sumOf { it.amount }
            val totalFeesCollected = fees.value.sumOf { it.paidAmount }
            val activeNotices = notices.value.joinToString("; ") { it.title }

            val erpContext = """
                You are the AI Assistant for EduERP, a comprehensive College & School ERP.
                Here is the current real-time state of the database:
                - Registered Students: $studentCount
                - Active Faculty Members: $teacherCount
                - Total Fees Configured: ₹$totalFeesToCollect, Paid/Collected: ₹$totalFeesCollected, Pending: ₹${totalFeesToCollect - totalFeesCollected}
                - Recent Notice Announcements: $activeNotices
                
                Respond in a helpful, concise manner. Refer to the database stats if the user asks. Keep responses professional, clear, and relevant to educational institutes in India.
            """.trimIndent()

            val prompt = "$erpContext\nUser says: $userMessage"
            val aiResponse = GeminiClient.getAiResponse(prompt)

            _isAiLoading.value = false
            _chatHistory.value = _chatHistory.value + ("AI" to aiResponse)
        }
    }

    fun generateAttendanceInsights() {
        viewModelScope.launch {
            _aiAttendanceInsight.value = "Generating insights..."
            _isAiLoading.value = true

            val attendanceList = attendance.value
            val totalLogs = attendanceList.size
            val presents = attendanceList.count { it.status == "PRESENT" }
            val absents = attendanceList.count { it.status == "ABSENT" }
            val qrCount = attendanceList.count { it.attendanceMethod == "QR" }
            val gpsCount = attendanceList.count { it.attendanceMethod == "GPS" }

            val prompt = """
                As an expert educational analyst, examine this attendance raw log analysis:
                - Total attendance logs evaluated: $totalLogs
                - Student Present instances: $presents (${if (totalLogs > 0) (presents * 100 / totalLogs) else 0}%)
                - Student Absent instances: $absents (${if (totalLogs > 0) (absents * 100 / totalLogs) else 0}%)
                - Methods used: QR Code scanning ($qrCount logs), GPS-location tracking ($gpsCount logs)
                
                Provide a short 3-paragraph diagnostic summary:
                1. Assessment of the overall attendance rate (e.g. is it healthy?).
                2. Evaluation of QR vs GPS methods in terms of efficiency, fraud prevention, and operational speed.
                3. Propose two concrete actionable intervention policies for improving student punctuality and automating alerts.
            """.trimIndent()

            val aiResponse = GeminiClient.getAiResponse(prompt)
            _isAiLoading.value = true // ensure loader stays smooth
            _aiAttendanceInsight.value = aiResponse
            _isAiLoading.value = false
        }
    }

    fun generatePerformancePrediction(studentId: Int) {
        viewModelScope.launch {
            _aiPerformancePrediction.value = "Predicting performance..."
            _isAiLoading.value = true

            val studentObj = students.value.find { it.id == studentId }
            if (studentObj == null) {
                _aiPerformancePrediction.value = "Student not found."
                _isAiLoading.value = false
                return@launch
            }

            val studentResults = examResults.value.filter { it.studentId == studentId }
            val studentAttendance = attendance.value.filter { it.targetId == studentId && it.targetType == "STUDENT" }
            
            val marksSummary = studentResults.joinToString("; ") { "${it.subject} (${it.examType}): ${it.marksObtained}/${it.maxMarks} (Grade ${it.grade})" }
            val presentCount = studentAttendance.count { it.status == "PRESENT" }
            val totalAttDays = studentAttendance.size
            val attPct = if (totalAttDays > 0) (presentCount * 100 / totalAttDays) else 100

            val prompt = """
                Analyze the academic performance of this student:
                Name: ${studentObj.name}
                Class: ${studentObj.className}
                Attendance Rate: $attPct% ($presentCount present out of $totalAttDays days logged)
                Academic Scores: $marksSummary
                Additional Counselor Notes: ${studentObj.performanceNotes}
                
                Provide a brief structured predictive assessment of:
                1. **Predicted Semester GPA/Outcome** based on current trajectory and attendance trends.
                2. **Risk Assessment**: Identify low, medium, or high academic risk areas.
                3. **Custom Learning Pathway**: Two tailored study suggestions, and recommended supplementary topics.
                
                Please keep it concise, highly positive, and constructive.
            """.trimIndent()

            val aiResponse = GeminiClient.getAiResponse(prompt)
            _aiPerformancePrediction.value = aiResponse
            _isAiLoading.value = false
        }
    }
}

class ErpViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ErpViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ErpViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
