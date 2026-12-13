import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SavingsService {
    private final List<Goal> goals = new ArrayList<>();
    private final List<Contribution> contributions = new ArrayList<>();
    private final Set<String> titleKeys = new HashSet<>();
    private final FileManager fileManager;

    private int nextGoalId = 1;
    private int nextContributionId = 1;

    public SavingsService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;

        List<Goal> loadedGoals = fileManager.loadGoals();
        List<Contribution> loadedContributions = fileManager.loadContributions();

        validateLoadedData(loadedGoals, loadedContributions);

        goals.addAll(loadedGoals);
        contributions.addAll(loadedContributions);

        for (Goal goal : goals) {
            titleKeys.add(normalizeTitle(goal.getTitle()));
            nextGoalId = Math.max(nextGoalId, goal.getId() + 1);
        }
        for (Contribution contribution : contributions) {
            nextContributionId = Math.max(nextContributionId, contribution.getId() + 1);
        }
    }

    private void validateLoadedData(List<Goal> loadedGoals,
                                    List<Contribution> loadedContributions) throws IOException {
        for (Contribution contribution : loadedContributions) {
            if (findGoalIn(loadedGoals, contribution.getGoalId()) == null) {
                throw new IOException("Invalid data/contributions.txt: contribution "
                        + contribution.getId() + " references missing goal "
                        + contribution.getGoalId());
            }
        }

        for (Goal goal : loadedGoals) {
            long saved = getSavedFrom(loadedContributions, goal.getId());
            if (saved > goal.getTargetRupees()) {
                throw new IOException("Invalid data: saved amount exceeds target for goal "
                        + goal.getId());
            }
        }
    }

    public void addGoal(String type, String title, int target) throws IOException {
        FileManager.validateText(title, "Title");
        title = title.trim();

        if (target < 1 || target > 1_000_000) {
            throw new IllegalArgumentException("Target must be from 1 to 1000000");
        }
        if (!type.equals("ShortTerm") && !type.equals("LongTerm")) {
            throw new IllegalArgumentException("Invalid goal type");
        }

        String key = normalizeTitle(title);
        if (titleKeys.contains(key)) {
            throw new IllegalArgumentException("Goal title already exists");
        }

        Goal goal = type.equals("ShortTerm")
                ? new ShortTermGoal(nextGoalId, title, target)
                : new LongTermGoal(nextGoalId, title, target);

        goals.add(goal);
        try {
            fileManager.saveGoals(goals);
            titleKeys.add(key);
            nextGoalId++;
        } catch (IOException ex) {
            goals.remove(goal);
            throw ex;
        }
    }

    public void addContribution(int goalId, int amount, String note) throws IOException {
        Goal goal = findGoal(goalId);
        if (goal == null) {
            throw new IllegalArgumentException("Goal not found");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be a positive whole number");
        }
        FileManager.validateText(note, "Note");
        note = note.trim();

        long saved = getSaved(goalId);
        long remaining = goal.getTargetRupees() - saved;

        if (remaining == 0) {
            throw new IllegalArgumentException("This goal is already complete");
        }
        if (amount > remaining) {
            throw new IllegalArgumentException("Amount exceeds the remaining target");
        }

        Contribution contribution =
                new Contribution(nextContributionId, goalId, amount, note);

        contributions.add(contribution);
        try {
            fileManager.saveContributions(contributions);
            nextContributionId++;
        } catch (IOException ex) {
            contributions.remove(contribution);
            throw ex;
        }
    }

    public long getSaved(int goalId) {
        return getSavedFrom(contributions, goalId);
    }

    private long getSavedFrom(List<Contribution> list, int goalId) {
        long total = 0;
        for (Contribution contribution : list) {
            if (contribution.getGoalId() == goalId) {
                total += contribution.getAmountRupees();
            }
        }
        return total;
    }

    public Goal findGoal(int goalId) {
        return findGoalIn(goals, goalId);
    }

    private Goal findGoalIn(List<Goal> list, int goalId) {
        for (Goal goal : list) {
            if (goal.getId() == goalId) return goal;
        }
        return null;
    }

    public void showProgress() {
        if (goals.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (Goal goal : goals) {
            long saved = getSaved(goal.getId());
            long remaining = goal.getTargetRupees() - saved;
            double percentage = saved * 100.0 / goal.getTargetRupees();

            System.out.printf(
                    "ID: %d | Type: %s | Title: %s | Target: Rs.%d | Saved: Rs.%d"
                            + " | Remaining: Rs.%d | Progress: %.2f%% | Status: %s%n",
                    goal.getId(), goal.getGoalType(), goal.getTitle(),
                    goal.getTargetRupees(), saved, remaining, percentage,
                    saved == goal.getTargetRupees() ? "Complete" : "In Progress");
        }
    }

    public void showContributionHistory() {
        if (contributions.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Contribution contribution : contributions) {
            contribution.showDetails();
        }
    }

    public String buildReport() {
        int completedGoals = 0;
        long totalTargets = 0;
        long totalSaved = 0;
        long totalRemaining = 0;

        String[] types = {"ShortTerm", "LongTerm"};
        long[] savedByType = new long[types.length];

        for (Goal goal : goals) {
            long saved = getSaved(goal.getId());
            long remaining = goal.getTargetRupees() - saved;

            totalTargets += goal.getTargetRupees();
            totalSaved += saved;
            totalRemaining += remaining;

            if (saved == goal.getTargetRupees()) completedGoals++;

            int index = goal.getGoalType().equals("ShortTerm") ? 0 : 1;
            savedByType[index] += saved;
        }

        StringBuilder report = new StringBuilder();
        report.append("STUDENT SAVINGS GOAL TRACKER REPORT\n");
        report.append("-----------------------------------\n");
        report.append("Goal count: ").append(goals.size()).append('\n');
        report.append("Completed goals: ").append(completedGoals).append('\n');
        report.append("Total targets: Rs.").append(totalTargets).append('\n');
        report.append("Total saved: Rs.").append(totalSaved).append('\n');
        report.append("Total remaining: Rs.").append(totalRemaining).append('\n');
        report.append("Saved by type:\n");
        for (int i = 0; i < types.length; i++) {
            report.append(types[i]).append(": Rs.").append(savedByType[i]).append('\n');
        }
        return report.toString();
    }

    public void showReport() {
        System.out.print(buildReport());
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(buildReport());
    }

    private String normalizeTitle(String title) {
        return title.trim().toLowerCase(Locale.ROOT);
    }
}
