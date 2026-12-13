# Student Savings Goal Tracker

> A Java console-based personal finance application built for students to create short-term and long-term savings goals, record deposits, monitor real-time progress, and generate persistent financial reports.

---

## 📌 Project Overview

**Student Savings Goal Tracker** is a single-user, menu-driven **Core Java (JDK 21)** console application designed to help students manage everyday financial targets—such as saving up for books, courses, or a laptop. 

Instead of relying on manual notes or duplicate progress counters, the application dynamically calculates total saved amounts, remaining balances, and completion percentages directly from recorded contributions. All amounts are handled in whole rupees (`int` and `long`), and all data is persistently stored in UTF-8 text files so records remain safe across application restarts.

---

## ✨ Key Features & Modules

### 1. Goal Records Management
- Create **Short-Term** or **Long-Term** savings goals with a required title and target amount (`₹1` to `₹10,00,000`).
- **Duplicate Prevention:** Automatically normalizes goal titles (`trim()` + `toLowerCase(Locale.ROOT)`) to reject duplicate entries such as `"Laptop"` and `"laptop"`.
- **Immutability:** Goal titles, categories, and target amounts remain unchanged once created.

### 2. Contribution Entry & Validation
- Record positive whole-rupee deposits against any valid Goal ID along with a mandatory descriptive note.
- **Over-Contribution Protection:** Automatically blocks deposits that exceed a goal's remaining target balance.
- **Completion Lock:** Prevents adding further contributions to goals that have already reached 100% completion.

### 3. Real-Time Goal Progress Tracking
- Dynamically calculates cumulative savings (`long`), remaining target amount (`Target - Saved`), and completion percentage (`Saved * 100.0 / Target`).
- Automatically marks a goal as **Complete** when `Saved == Target`.

### 4. Savings Reports & File Export
- Displays overall statistics: total goals, completed goals count, combined targets, total saved, and total remaining balance.
- Breaks down total savings by category (**ShortTerm** vs. **LongTerm**).
- Exports human-readable summary reports to `data/report.txt` on demand.

---

## 🛠️ Technologies & Core Java Concepts Used

| Category | Technology / Concept | How It Is Used in This Project |
| :--- | :--- | :--- |
| **Language & Runtime** | Java (JDK 21) | Core application logic and console execution |
| **Console I/O** | `java.util.Scanner` | Single `Scanner` instance reading via `nextLine()` with strict input validation |
| **OOP: Abstraction & Inheritance** | `abstract class Goal`, `ShortTermGoal`, `LongTermGoal` | `Goal` defines common fields and abstract `getGoalType()`; subclasses extend `Goal` |
| **OOP: Polymorphism** | Method Overriding (`@Override`) | `goal.getGoalType()` dynamically resolves `"ShortTerm"` or `"LongTerm"` at runtime |
| **OOP: Encapsulation & Composition** | Private fields & `SavingsService` | Data fields are private and validated; `SavingsService` coordinates record collections |
| **Arrays** | `String[2]` & `long[2]` | Parallel arrays store category labels and aggregate saved totals by goal type |
| **Collections** | `ArrayList` & `HashSet` | `ArrayList<Goal>` and `ArrayList<Contribution>` store records; `HashSet<String>` blocks duplicate titles |
| **File Handling** | `java.nio.file` (`BufferedReader` / `BufferedWriter`) | UTF-8 file persistence with `try-with-resources` and atomic `Files.move(..., REPLACE_EXISTING)` |

---

## 🏗️ System Architecture (7-Class Design)

The codebase follows a clean separation of concerns between user interaction, business rules, data models, and file persistence:

```text
StudentSavingsGoalTracker/
├── src/
│   ├── Goal.java              # Abstract base class (id, title, targetRupees, abstract getGoalType())
│   ├── ShortTermGoal.java     # Subclass representing short-term goals ("ShortTerm")
│   ├── LongTermGoal.java      # Subclass representing long-term goals ("LongTerm")
│   ├── Contribution.java      # Model representing an individual deposit (id, goalId, amountRupees, note)
│   ├── SavingsService.java    # Core business logic, validations, progress math, and reports
│   ├── FileManager.java       # UTF-8 file loading, startup validation, atomic saving, and report export
│   └── Main.java              # Console menu loop and single-Scanner input handling
├── data/
│   ├── goals.txt              # Pipe-delimited goals (id|type|title|targetRupees)
│   ├── contributions.txt      # Pipe-delimited deposits (id|goalId|amountRupees|note)
│   └── report.txt             # Generated summary report
├── .gitignore
└── README.md
