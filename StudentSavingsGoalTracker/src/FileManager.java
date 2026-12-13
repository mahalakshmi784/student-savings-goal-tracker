import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FileManager {
    private final Path dataDirectory = Path.of("data");
    private final Path goalsFile = dataDirectory.resolve("goals.txt");
    private final Path contributionsFile = dataDirectory.resolve("contributions.txt");
    private final Path reportFile = dataDirectory.resolve("report.txt");

    public FileManager() throws IOException {
        Files.createDirectories(dataDirectory);
    }

    public List<Goal> loadGoals() throws IOException {
        List<Goal> goals = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        Set<String> titleKeys = new HashSet<>();

        if (!Files.exists(goalsFile)) {
            return goals;
        }

        try (BufferedReader reader = Files.newBufferedReader(goalsFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = line.split("\\|", -1);

                try {
                    if (fields.length != 4) {
                        throw new IllegalArgumentException("Expected 4 fields");
                    }

                    int id = Integer.parseInt(fields[0]);
                    String type = fields[1];
                    String title = fields[2];
                    int target = Integer.parseInt(fields[3]);

                    if (id <= 0) throw new IllegalArgumentException("ID must be positive");
                    if (!ids.add(id)) throw new IllegalArgumentException("Duplicate goal ID");
                    if (!type.equals("ShortTerm") && !type.equals("LongTerm"))
                        throw new IllegalArgumentException("Unknown goal type");
                    validateText(title, "Title");
                    if (target < 1 || target > 1_000_000)
                        throw new IllegalArgumentException("Target must be from 1 to 1000000");

                    String key = title.trim().toLowerCase(java.util.Locale.ROOT);
                    if (!titleKeys.add(key))
                        throw new IllegalArgumentException("Duplicate goal title");

                    if (type.equals("ShortTerm")) {
                        goals.add(new ShortTermGoal(id, title, target));
                    } else {
                        goals.add(new LongTermGoal(id, title, target));
                    }
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid " + goalsFile + " at line " + lineNumber
                            + ": " + ex.getMessage(), ex);
                }
            }
        }

        return goals;
    }

    public List<Contribution> loadContributions() throws IOException {
        List<Contribution> contributions = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();

        if (!Files.exists(contributionsFile)) {
            return contributions;
        }

        try (BufferedReader reader = Files.newBufferedReader(contributionsFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = line.split("\\|", -1);

                try {
                    if (fields.length != 4) {
                        throw new IllegalArgumentException("Expected 4 fields");
                    }

                    int id = Integer.parseInt(fields[0]);
                    int goalId = Integer.parseInt(fields[1]);
                    int amount = Integer.parseInt(fields[2]);
                    String note = fields[3];

                    if (id <= 0) throw new IllegalArgumentException("ID must be positive");
                    if (!ids.add(id)) throw new IllegalArgumentException("Duplicate contribution ID");
                    if (goalId <= 0) throw new IllegalArgumentException("Goal ID must be positive");
                    if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
                    validateText(note, "Note");

                    contributions.add(new Contribution(id, goalId, amount, note));
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid " + contributionsFile + " at line " + lineNumber
                            + ": " + ex.getMessage(), ex);
                }
            }
        }

        return contributions;
    }

    public void saveGoals(List<Goal> goals) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Goal goal : goals) {
            lines.add(goal.getId() + "|" + goal.getGoalType() + "|" + goal.getTitle()
                    + "|" + goal.getTargetRupees());
        }
        atomicWrite(goalsFile, lines);
    }

    public void saveContributions(List<Contribution> contributions) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Contribution c : contributions) {
            lines.add(c.getId() + "|" + c.getGoalId() + "|" + c.getAmountRupees()
                    + "|" + c.getNote());
        }
        atomicWrite(contributionsFile, lines);
    }

    public void saveReport(String report) throws IOException {
        List<String> lines = List.of(report.split("\\R", -1));
        atomicWrite(reportFile, lines);
    }

    private void atomicWrite(Path destination, List<String> lines) throws IOException {
        Path temp = destination.resolveSibling(destination.getFileName() + ".tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temp, StandardCharsets.UTF_8)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }

            try {
                Files.move(temp, destination,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static void validateText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(fieldName + " cannot contain | or line breaks");
        }
    }
}
