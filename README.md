# EduERP - Enterprise School & College Management Suite 🎓

EduERP is a highly polished, offline-first, production-ready enterprise-grade School & College ERP application built on modern Android architectures. Inspired by **St. Xavier's Portal**, it delivers complete control over school operations across multiple administrative roles.

The application features a modern, organic, and custom **"Natural Tones"** visual design language, ensuring high usability, contrast, and visual appeal.

---

## 🎨 Visual Identity & Styling: "Natural Tones"

EduERP implements a distinctive Material 3 visual theme designed to reduce visual fatigue during heavy administrative workloads:

- **Warm Sage & Cream Light Mode**: Consists of organic backgrounds (`#FAF9F6`), warm cream and sage border strokes, and deep forest green primary accents (`#386A20`).
- **Earthy Forest Night Dark Mode**: A premium, high-contrast dark theme using rich charcoal backgrounds (`#1A1C18`), soft mint accents, and vibrant glowing elements.
- **Organic Container Shapes**: Styled with generous paddings, expansive negative spaces, and smooth rounded corners (e.g., `28.dp` - `32.dp` cards).
- **Material Symbols**: Integrated Outlined and Filled Material Symbols for interactive buttons, category badges, and quick-scannable metrics.

---

## 🚀 Core Features

EduERP delivers a comprehensive suite of tools organized into dedicated, intuitive screens:

### 1. Unified Dashboard & Quick Actions
- **Daily Overview Metrics**: Real-time KPI summaries including student attendance rates (e.g., `94.2%`), active staff presence counts, and total collected fees.
- **Quick Actions Grid**: Fast navigation to Schedule, Exams, Payroll, Fleet, Admissions, and Stock.
- **Interactive Announcement Hero Card**: Spotlights the latest critical global notice using a high-contrast dark charcoal card with dynamic background canvas decorations.

### 2. Student Registry & Directory
- **Comprehensive Profiles**: View registered students with distinct metadata, fee balances, and academic standings.
- **Interactive Management**: Quick search filters, class-wise distribution, and inline student detail editors.
- **Secure Registration**: Register new students with customized auto-validations and detail entry inputs.

### 3. Attendance Tracking
- **Multi-Role Registers**: Manage daily attendance registers for both students and teaching/non-teaching staff.
- **Quick-Toggle UI**: Tap once to toggle between Present, Absent, or Late.
- **Historical Analysis**: Review records by date and standard class to evaluate attendance patterns over time.

### 4. Fee Portal & Financials
- **Financial Dashboard**: Track total fees collected versus pending balances at a glance.
- **Custom Payment Collection**: Accept individual student fees, log payment amounts, and update the ledger in real-time.
- **Fee Slabs & Structures**: Configure standard class-wise tuition and transport fee expectations.

### 5. Academics Control
- **Timetabling**: View and configure school timetables, class allocations, and subject schedules.
- **Examination Board**: Organize mid-term or final exams, publish exam timetables, and monitor grading schemas.

### 6. AI Co-Pilot (Gemini Powered) ⚡
- **Notice Draft Generator**: Intelligently auto-drafts polished school newsletters, announcements, or warning notices based on short user prompts.
- **Smart PDF/Text Summarizer**: Summarizes dense class timetables, exam structures, and administrative papers into direct action items.
- **Financial Forecaster**: Leverages Gemini's analysis to forecast monthly fee collections and identify trends in pending collections.
- **Automated Routing**: Auto-categorizes incoming requests or academic feedback to ensure they reach the correct department immediately.
- **Interactive Admin Chat**: A continuous, conversational chat assistant ready to provide real-time suggestions and templates.

### 7. Notice Board
- **Audience Targeting**: Broadcast announcements scoped specifically to Staff, Students, or Parents.
- **Rich Feeds**: Explore historic notices organized by publication dates, senders, and priorities.

---

## 🛠️ Architecture & Tech Stack

This applet is constructed using the absolute best practices of Android Development:

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Asynchronous Execution**: Coroutines & Kotlin Flow for smooth UI updates
- **Local Persistence**: **Room SQL Database** ensures all administrative transactions, notices, students, and schedules persist fully offline.
- **AI Core Integration**: Robust server-side **Gemini API** interactions for secure model invocations.
- **Navigation**: Compose Navigation with type-safe routing keys.

---

## 📦 Project Structure

```
/app/src/main/java/com/example/
├── data/
│   ├── AppDatabase.kt          # Room database setup
│   ├── ErpDao.kt               # SQL Queries & Transactions
│   ├── ErpEntities.kt          # Structured data classes (Student, Notice, Fee, Class)
│   ├── ErpRepository.kt        # Unified repository access point
│   └── GeminiService.kt        # Gemini API client
├── ui/
│   ├── screens/
│   │   ├── AcademicScreen.kt   # Exams, Schedules & Subjects UI
│   │   ├── AttendanceScreen.kt # Presence register marked daily
│   │   ├── DashboardScreen.kt  # Natural Tones dynamic home overview
│   │   ├── FeesScreen.kt       # Financial transactions, logs & config
│   │   ├── NoticeBoardScreen.kt# Targeted announcements builder
│   │   ├── StudentScreen.kt    # Profiles, lists & registration
│   │   └── AiFeaturesScreen.kt # Copilot analytics & chat
│   ├── theme/
│   │   ├── Theme.kt            # ColorScheme overrides (Natural Tones configuration)
│   │   ├── Color.kt            # Hex palette definitions
│   │   └── Type.kt             # Material 3 typographic styles
│   ├── ErpViewModel.kt         # Reactive state manager
│   └── ErpLocalizer.kt         # Multiple language utility
└── MainActivity.kt             # Application entry point, scaffold & tab navigation
```

---

## ⚙️ Compilation & Execution

Verify that the application builds successfully:

```bash
# Compile and package the Debug APK
gradle :app:assembleDebug
```

You can test database schemas, ViewModel state flows, or mock responses using local unit tests. Run local Robolectric JUnit tests in one command:
```bash
gradle :app:testDebugUnitTest
```
