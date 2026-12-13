# Student Savings Goal Tracker

A Java 21 console application for recording student savings goals and contributions.

## Features
- Add ShortTerm and LongTerm goals.
- Reject duplicate goal titles (case-insensitive).
- Record contributions against a goal.
- Prevent contributions from exceeding the goal target.
- View saved amount, remaining amount, percentage and completion status.
- View contribution history.
- Generate and save a summary report.
- Persist records in UTF-8 text files.
- Validate stored records at startup.

## Project structure
```text
StudentSavingsGoalTracker/
├── src/
│   ├── Goal.java
│   ├── ShortTermGoal.java
│   ├── LongTermGoal.java
│   ├── Contribution.java
│   ├── SavingsService.java
│   ├── FileManager.java
│   └── Main.java
└── data/
    └── (created/filled automatically)
```

## Run using Command Prompt

Open Command Prompt in the `StudentSavingsGoalTracker` folder.

Compile:
```bash
javac -d out src/*.java
```

Run:
```bash
java -cp out Main
```

Use JDK 21 (or a compatible recent JDK).

## Menu
1. Add short-term goal
2. Add long-term goal
3. View goals and progress
4. Add contribution
5. View contribution history
6. View reports
0. Exit

## Data formats
`data/goals.txt`
```text
id|type|title|targetRupees
```

`data/contributions.txt`
```text
id|goalId|amountRupees|note
```

`data/report.txt` contains a readable summary.

The `data` directory and record files are created as needed. Do not manually add header rows to the record files.

## Important rules
- Goal target must be between 1 and 1,000,000 rupees.
- Contribution amount must be positive.
- A contribution must reference an existing goal.
- Total contributions cannot exceed a goal target.
- Goal title is unique ignoring case and surrounding spaces.
- Text fields cannot contain `|` or line breaks.
- IDs are generated separately for goals and contributions.
- Progress is calculated from contribution records; it is not stored as a duplicate counter.

## Sample test
1. Add LongTerm goal: Laptop, target 15000.
2. Add contribution: goal ID 1, amount 5000, note First saving.
3. View progress: saved 5000, remaining 10000, progress 33.33%.
4. Try adding 10001 more: the application must refuse it.
5. Exit and restart: the goal and contribution should still be available.
