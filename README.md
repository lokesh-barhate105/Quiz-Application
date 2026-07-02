# QuizPlatform

A full-stack web-based Quiz Platform built with **Java Servlets + JSP + MySQL + Apache Tomcat**.

---

## Tech Stack

| Layer       | Technology                          |
|-------------|-------------------------------------|
| Frontend    | JSP, HTML5, JSTL, Bootstrap 5, Chart.js |
| Backend     | Java 17 Servlets (Jakarta EE)       |
| Database    | MySQL 8 + JDBC (PreparedStatement)  |
| Connection  | Apache Commons DBCP2 (pooling)      |
| Server      | Apache Tomcat 10.x                  |
| Build       | Maven (WAR packaging)               |
| Security    | Filters + HttpSession + SHA-256     |

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x
- Apache Tomcat 10.x

---

## Setup Instructions

### 1. Clone / open the project

```bash
# Open the project root in your IDE (IntelliJ / Eclipse)
```

### 2. Create the database

**Option A — MySQL Workbench (GUI):**
Open `src/main/resources/db/schema.sql` in MySQL Workbench and click Execute.

**Option B — Command Prompt:**
```cmd
mysql -u root -p < src\main\resources\db\schema.sql
```

**Option C — Inside MySQL CLI:**
```sql
source C:/full/path/to/src/main/resources/db/schema.sql
```

This creates the `quiz_platform` database, all tables, seed categories, badges, and a default admin account.

**Default admin credentials:**
```
Email:    admin@quiz.com
Password: Admin@123
```

### 3. Configure database credentials

Edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/quiz_platform?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

### 4. Build the WAR

```bash
mvn clean package
```

This produces `target/quiz-platform.war`.

### 5. Deploy to Tomcat

Copy the WAR to Tomcat's webapps folder:

```bash
cp target/quiz-platform.war $TOMCAT_HOME/webapps/
```

Or configure Tomcat in your IDE (IntelliJ: Run → Edit Configurations → Tomcat Server).

### 6. Start Tomcat and open the app

```
http://localhost:8080/quiz-platform/
```

---

## Project Structure

```
quiz-platform/
├── pom.xml
└── src/main/
    ├── java/com/quizplatform/
    │   ├── dao/          ← Database access (UserDAO, QuizDAO, etc.)
    │   ├── filter/       ← AuthFilter, RoleFilter, SessionTimeoutFilter
    │   ├── listener/     ← AppStartupListener (daily quiz scheduler)
    │   ├── model/        ← User, Quiz, Question (abstract + subclasses)
    │   ├── servlet/      ← All servlets (auth, quiz, admin, teacher)
    │   └── util/         ← DBConnection, PasswordUtil, BadgeService, etc.
    ├── resources/
    │   ├── db.properties          ← DB credentials
    │   ├── db/schema.sql          ← Full MySQL schema + seed data
    │   └── sample-questions.csv   ← CSV template for bulk import
    └── webapp/
        ├── WEB-INF/
        │   ├── web.xml
        │   └── views/             ← All JSP pages
        ├── assets/
        │   ├── css/style.css
        │   └── js/app.js
        └── index.jsp
```

---

## URL Map

| URL                      | Role         | Description                    |
|--------------------------|--------------|--------------------------------|
| `/`                      | Public       | Landing page                   |
| `/login`                 | Public       | Login                          |
| `/register`              | Public       | Register                       |
| `/quiz/list`             | Any user     | Browse quizzes                 |
| `/quiz/start`            | Any user     | Start a quiz (POST)            |
| `/quiz/take`             | Any user     | Take quiz (live timer)         |
| `/quiz/submit`           | Any user     | Submit quiz (POST)             |
| `/quiz/result`           | Any user     | View result                    |
| `/quiz/review`           | Any user     | Review answers + comments      |
| `/quiz/retry`            | Any user     | Retry wrong questions          |
| `/quiz/daily`            | Any user     | Daily challenge                |
| `/profile`               | Any user     | Profile + badges + history     |
| `/analytics`             | Any user     | Analytics dashboard + charts   |
| `/teacher/dashboard`     | Teacher+     | Manage quizzes + view attempts |
| `/admin/dashboard`       | Admin only   | Full admin panel               |
| `/admin/quizzes`         | Admin only   | Quiz CRUD                      |
| `/admin/questions`       | Admin only   | Question CRUD + CSV import     |
| `/admin/attempts`        | Admin only   | All attempts + export CSV      |
| `/admin/flags`           | Admin only   | Flagged questions              |
| `/admin/schedule-daily`  | Admin only   | Trigger daily quiz scheduler   |
| `/api/theme`             | Any user     | Persist dark/light mode        |

---

## CSV Import Format

Use `src/main/resources/sample-questions.csv` as a template.

Required headers:
```
quiz_id, category_id, type, text, option_a, option_b, option_c, option_d,
correct_option, difficulty, explanation
```

- `type`: `mcq` | `true_false` | `fill_blank`
- `correct_option`: `A`/`B`/`C`/`D` for MCQ, `true`/`false` for T/F, exact text for fill-blank
- `difficulty`: `1` (Easy), `2` (Medium), `3` (Hard)
- Leave `option_a`–`option_d` blank for non-MCQ types

---

## Features

- Register / Login with SHA-256 password hashing
- Role-based access: Student, Teacher, Admin
- MCQ, True/False, Fill-in-the-blank question types
- Timed quizzes with live countdown + auto-submit
- Adaptive difficulty (harder questions after streaks)
- Hint system (costs 1 mark per hint)
- Daily challenge quiz (auto-scheduled on startup)
- Badges: First Quiz, Perfect Score, Speed Demon, Streak 5, Daily Champ
- Answer review with explanations
- Flag questions / report errors
- Retry wrong questions only
- Comments/notes per question
- Analytics: score trend, topic radar, most missed, leaderboard
- Bulk CSV question import
- Export results to CSV
- Dark / Light mode toggle
