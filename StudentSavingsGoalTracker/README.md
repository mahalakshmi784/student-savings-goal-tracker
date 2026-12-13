# Student Savings Goal Tracker

> A Java console-based application that helps students record short-term and long-term savings goals, log contributions, track real-time progress, and generate persistent financial reports.

---

## 1. Project Description

**Student Savings Goal Tracker** is a single-user, menu-driven Core Java (JDK 21) console application built to solve everyday student budgeting challenges—such as saving incrementally for textbooks, courses, or a laptop. Instead of relying on scattered manual notes, the application calculates cumulative savings, remaining target amounts, and completion percentages directly from contribution records while keeping all monetary values in whole rupees (`int` and `long`). All records and summary reports are persistently stored in structured UTF-8 text files so data survives application restarts.

---

## 2. Features & Modules

1. **Goal Records Module:**
    - Create `ShortTerm` or `LongTerm` savings goals with a required title and target amount (`₹1` to `₹10,00,000`).
    - Automatically prevents duplicate goal titles using case-insensitive normalization (`trim()` + `toLowerCase(Locale.ROOT)`).
    - Keeps goal titles, categories, and targets immutable after creation.
2. **Contribution Entry Module:**
    - Record positive rupee deposits against any valid existing Goal ID along with a mandatory note.
    - Blocks deposits that would exceed the remaining target amount or contributions to already completed goals.
3. **Goal Progress Module:**
    - Dynamically computes total saved amount (`long`), remaining balance (`target - saved`), and percentage completion (`saved * 100.0 / target`).
    - Automatically marks a goal as **Complete** once total saved equals the target amount.
4. **Savings Reports Module:**
    - Displays total goal count, completed goals count, combined targets, total saved, and total remaining rupees.
    - Breaks down saved totals by category (`ShortTerm` vs. `LongTerm`) using parallel arrays (`String[2]` and `long[2]`).
    - Exports formatted summary reports to `data/report.txt`.

---

## 3. Technologies & Core Java Concepts Used

| Concept / Layer | Implementation |
| :--- | :--- |
| **Language & Runtime** | Java (JDK 21), Console I/O (`Scanner` with `nextLine()`) |
| **OOP Principles** | Abstract `Goal` superclass; `ShortTermGoal` & `LongTermGoal` overriding `getGoalType()`; private encapsulated fields; composition in `SavingsService` |
| **Arrays** | `String[2]` (`{"ShortTerm", "LongTerm"}`) and `long[2]` for category-wise saved totals |
| **Collections (`java.util`)** | `ArrayList<Goal>`, `ArrayList<Contribution>`, and `HashSet<String>` for duplicate title rejection |
| **File Handling (`java.nio.file`)** | UTF-8 `BufferedReader` & `BufferedWriter` via `Files.newBufferedReader` / `Files.newBufferedWriter`, `try-with-resources`, and atomic `Files.move(..., REPLACE_EXISTING)` |

---

## 4. Application Architecture & Project Structure

The project follows a clean separation of concerns across **7 classes**:

```text
StudentSavingsGoalTracker/
├── src/
│   ├── Goal.java              # Abstract base class (id, title, targetRupees, abstract getGoalType())
│   ├── ShortTermGoal.java     # Subclass overriding getGoalType() -> "ShortTerm"
│   ├── LongTermGoal.java      # Subclass overriding getGoalType() -> "LongTerm"
│   ├── Contribution.java      # Model representing individual deposit records
│   ├── SavingsService.java    # Core business logic, validations, calculations, and collections
│   ├── FileManager.java       # UTF-8 file loading, atomic saving, and report export
│   └── Main.java              # Console menu loop and single Scanner input handling
├── data/
│   ├── goals.txt              # Pipe-delimited goal records (id|type|title|targetRupees)
│   ├── contributions.txt      # Pipe-delimited contribution records (id|goalId|amountRupees|note)
│   └── report.txt             # Generated human-readable savings report
├── .gitignore
└── README.md