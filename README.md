# Student-Savings-Goal-Tracker

Core Java (JDK 21) console-based Student Savings Goal Tracker using Object-Oriented Programming, Collections, Parallel Arrays, and UTF-8 File Handling.

### Project Overview

The Student Savings Goal Tracker is a single-user, menu-driven Java console application built to help students plan, manage, and monitor their short-term and long-term savings goals in whole rupees.

Students often rely on informal notes to track personal savings targets such as books, courses, or electronics, which leads to manual calculation errors and zero validation against duplicate goals or over-contributions. This application solves that problem by offering an interactive console workflow with strict input validation, real-time progress calculation, category-wise reporting, and crash-resistant UTF-8 text file persistence across application restarts.

### Key Features

### Goal Records Module
- Create Short-Term and Long-Term savings goals with a required title and whole-rupee target amount ranging from Rs. 1 to Rs. 10,00,000.
- Automatically assign unique, sequential Goal IDs starting from 1.
- Prevent duplicate goal titles regardless of letter case using normalized string keys (`trim()` and `toLowerCase(Locale.ROOT)`).
- Keep goal titles, categories, and target amounts immutable once saved.

### Contribution Entry Module
- Record positive whole-rupee deposits against valid existing Goal IDs along with a mandatory descriptive note.
- Reject deposits that exceed a goal's remaining target balance.
- Lock completed goals automatically so no further contributions can be added once 100% progress is reached.

### Goal Progress Module
- Dynamically calculate total saved rupees (`long`) by summing recorded contributions per goal without storing duplicate progress counters.
- Compute remaining target balance (`Target - Saved`) and completion percentage (`Saved * 100.0 / Target`).
- Automatically classify a goal as Complete when the saved amount equals the target amount.

### Savings Reports Module
- Display overall portfolio metrics: total goals count, completed goals count, combined target amount, total saved amount, and total remaining balance.
- Aggregate saved totals separately for Short-Term and Long-Term categories using parallel arrays.
- Export formatted summary reports to `data/report.txt` on user demand.

### Tech Stack & Core Java Architecture

- **Programming Language:** Java (JDK 21)
- **Console Input/Output:** `java.util.Scanner` (single `Scanner` instance reading via `nextLine()`)
- **Object-Oriented Programming (OOP):**
  - **Encapsulation:** Private fields (`id`, `title`, `targetRupees`, `goalId`, `amountRupees`, `note`) with read-only getters.
  - **Abstraction:** Abstract `Goal` base class declaring `abstract String getGoalType()`.
  - **Inheritance:** `ShortTermGoal` and `LongTermGoal` extend `Goal` to share common fields and constructors.
  - **Polymorphism:** Runtime method overriding (`@Override getGoalType()`) across polymorphic `ArrayList<Goal>` collections.
  - **Composition:** `SavingsService` coordinates goal records, contribution logs, and duplicate key tracking.
- **Data Structures:**
  - **Parallel Arrays:** `String[2]` for category labels and `long[2]` for overflow-safe category savings totals.
  - **Collections:** `ArrayList<Goal>`, `ArrayList<Contribution>`, and `HashSet<String>` for constant-time duplicate title checks.
- **File Handling:** `java.nio.file` (`Files`, `Path`, `BufferedReader`, `BufferedWriter`) with UTF-8 encoding, `try-with-resources`, and atomic replacement via `Files.move`.

### Environment Variables
This application is a standalone Core Java console program that uses local UTF-8 file persistence. It does not require any .env files, external API keys, or environment variables to build or execute.

### API and Database Notes
External APIs: None. All business logic, input validation, and reporting execute locally within the Java Virtual Machine.

Database / Storage Architecture: Instead of an external relational database, the project uses structured, pipe-delimited UTF-8 flat files stored inside the data/ directory (created automatically on first launch):

data/goals.txt stores goal records in the format: id|type|title|targetRupees

data/contributions.txt stores deposit records in the format: id|goalId|amountRupees|note

data/report.txt stores the exported human-readable savings summary.

### Data Integrity & Crash Safety:

Startup loading parses lines using split("\\|", -1) into temporary collections and validates field counts, positive/unique IDs, valid Goal ID references, and saved <= target constraints before loading into memory.

All write operations serialize to a temporary file first and replace the target file atomically using Files.move(..., StandardCopyOption.REPLACE_EXISTING) to prevent partial-write corruption.

### Team Member Contributions
This project was designed, implemented, and tested individually as a solo project submission:

Chadalawada Mahalakshmi (mahalakshmi784):

Designed the 7-class layered OOP architecture separating console UI, business rules, domain entities, and persistence.

Implemented the Goal inheritance hierarchy (ShortTermGoal, LongTermGoal) and Contribution domain models.

Built SavingsService with ArrayList record management, HashSet case-insensitive duplicate prevention, long[2] category aggregation, and dynamic progress calculations.

Developed FileManager with UTF-8 NIO streams, strict startup file validation, atomic file replacement, and report export.

Built the defensive single-Scanner console menu in Main and verified all functional, boundary, and restart persistence test cases.

### Project Structure

```text
StudentSavingsGoalTracker/
├── src/
│   ├── Goal.java              # Abstract base class for savings goals
│   ├── ShortTermGoal.java     # Subclass representing short-term goals
│   ├── LongTermGoal.java      # Subclass representing long-term goals
│   ├── Contribution.java      # Model representing an individual rupee deposit
│   ├── SavingsService.java    # Core business logic, validations, progress math, and reports
│   ├── FileManager.java       # UTF-8 file loading, startup validation, atomic saving, and report export
│   └── Main.java              # Console menu loop and single-Scanner user input handling
├── data/
│   ├── goals.txt              # Pipe-delimited goal records
│   ├── contributions.txt      # Pipe-delimited contribution records
│   └── report.txt             # Generated summary report output
├── .gitignore
└── README.md
