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

## 🔒 Authentication, Authorization & Role Security (RBAC)

To support seamless evaluations, demonstrations, and dual-mode testing, EduERP handles role permissions using a dynamic architecture. Here is a comparison of how roles are configured for testing versus how they operate in a live production environment.

### 1. Prototype Implementation (Active in this App)
For demonstration purposes, roles are exposed using an interactive **Role Switcher** on the Home screen dashboard:
- **Dynamic Session Switching**: Testers can switch between `ADMIN`, `TEACHER`, `STUDENT`, `PARENT`, and `ACCOUNTANT` instantaneously.
- **Client-Side Authorization Enforcement**: Jetpack Compose and `ViewModel` state flows observe the active role (`currentRole`) dynamically and restrict elements:
  - **Accountant / Admin**: Granted exclusive access to record fee collections and edit ledgers.
  - **Teacher / Admin**: Granted access to register student attendance and assign exam grades.
  - **Student / Parent**: Excluded from administrative write actions; limited strictly to schedules, notice feeds, and personal academic records.

### 2. Production Architecture (Enterprise Standard)
In a real-world deployed environment, **role-switching is removed** from the user's dashboard. Permissions are secured via strict Administrator-managed flows:

- **Admin-First Provisioning (Administrator Authority)**:
  - Accounts cannot be self-registered or arbitrary. The **Administrator** is the unique authority responsible for creating and provisioning employee records (Teachers, Accountants) and student files.
  - Admin tools generate secure login credentials (usernames/emails + generated hashes) and bind them to specific access flags (e.g., `role: "TEACHER"`) inside a secure cloud backend (such as Firebase Auth or a custom database like Google Cloud SQL).

- **Secure Login Flow (Authentication)**:
  - The entry point of the app becomes a dedicated **Login Screen** instead of a role selector.
  - Users enter their authorized credentials which are validated server-side.
  - The server issues a secure token (e.g., JWT) containing signed role scopes.

- **Persistent Client-Side Guarding**:
  - The Android client receives the token, decodes the verified user role, and stores the user state securely in **Encrypted SharedPreferences** or Jetpack **DataStore**.
  - The root Navigation Host automatically checks the user's session role on boot and routes them *only* to their authorized portal interface, completely isolating administrative views (like Payroll, Stock, Fees) from unauthorized users.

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

## 📱 How to Test & Run

EduERP can be tested in two environments: **In-Browser (via Google AI Studio's Streaming Emulator)** or **Locally (via Android Studio)**.

### 1. In-Browser Web Stream Testing (Recommended)
You can experience and interact with the application directly from your browser without installing any tools:
* **Real-time Stream**: The application is compiled into a native Android APK and loaded onto a **Streaming Android Emulator** nested inside your Google AI Studio browser interface.
* **Interact**: Simply click or drag using your cursor to simulate touch taps and swipe gestures. You can use your keyboard to type into search bars, profile inputs, and Gemini prompt boxes.
* **API Key Integration**: To unlock the server-side Gemini features, make sure to add your **Gemini API Key** into the **Secrets panel** in the AI Studio sidebar. The app will automatically inject this as a secure runtime build variable (`BuildConfig`).

### 2. Local Machine Development & Testing
To run the app locally on a physical Android device or your own local computer emulator, follow these steps:

#### Step A: Export the Codebase
1. Click the **Export as ZIP** button or select **Push to GitHub** from the settings menu of AI Studio.
2. Extract the ZIP file into your local working directory.

#### Step B: Open in Android Studio
1. Download and install [Android Studio (Ladybug or newer)](https://developer.android.com/studio).
2. Launch Android Studio and click **Open**. Select the root folder of the extracted project.
3. Allow Android Studio to sync the Gradle build files automatically (this fetches Jetpack Compose and Room dependencies).

#### Step C: Configure the Gemini API Key
To utilize the AI Co-Pilot features locally:
1. Create a `.env` file in the root directory of your project (or copy `.env.example`).
2. Add your Gemini API key to the file:
   ```env
   GEMINI_API_KEY=your_actual_api_key_here
   ```
3. The custom `Secrets Gradle Plugin` configured in `app/build.gradle.kts` will read this key at build-time and inject it into `BuildConfig.GEMINI_API_KEY` securely.

#### Step D: Run & Debug
1. Start an Android Virtual Device (AVD Emulator) from the Device Manager or connect a physical Android device with **USB Debugging** enabled.
2. Click the green **Run (Play)** button in the top toolbar or press `Shift + F10` on your keyboard.
3. Android Studio will compile, install, and open the app on your screen.

---

## ⚙️ Compilation & Execution (Command Line)

You can also run standard Gradle CLI commands inside the directory:

```bash
# Compile and package the Debug APK
gradle :app:assembleDebug
```

You can test database schemas, ViewModel state flows, or mock responses using local unit tests. Run local Robolectric JUnit tests in one command:
```bash
gradle :app:testDebugUnitTest
```
