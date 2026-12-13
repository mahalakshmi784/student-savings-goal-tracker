# Student-Savings-Goal-Tracker

Core Java (JDK 21) console-based Student Savings Goal Tracker using Object-Oriented Programming, Collections, Parallel Arrays, and UTF-8 File Handling.

## 1. Project Overview

The Student Savings Goal Tracker is a single-user, menu-driven Java console application built to help students plan, manage, and monitor their short-term and long-term savings goals in whole rupees.

Students often rely on informal notes to track personal savings targets such as books, courses, or electronics, which leads to manual calculation errors and zero validation against duplicate goals or over-contributions. This application solves that problem by offering an interactive console workflow with strict input validation, real-time progress calculation, category-wise reporting, and crash-resistant UTF-8 text file persistence across application restarts.

## 2. Key Features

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

## 3. Tech Stack & Core Java Architecture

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
