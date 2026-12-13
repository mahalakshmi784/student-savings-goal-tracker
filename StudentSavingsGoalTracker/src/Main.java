import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            FileManager fileManager = new FileManager();
            SavingsService service = new SavingsService(fileManager);

            System.out.println("Welcome to Student Savings Goal Tracker!");

            boolean running = true;
            while (running) {
                showMenu();
                int choice = readInt("Choose an option: ");

                try {
                    switch (choice) {
                        case 1 -> addGoal(service, "ShortTerm");
                        case 2 -> addGoal(service, "LongTerm");
                        case 3 -> service.showProgress();
                        case 4 -> addContribution(service);
                        case 5 -> service.showContributionHistory();
                        case 6 -> viewReports(service);
                        case 0 -> {
                            running = false;
                            System.out.println("Thank you. Goodbye!");
                        }
                        default -> System.out.println("Invalid menu choice. Try again.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                } catch (IOException ex) {
                    System.out.println("File saving failed: " + ex.getMessage());
                    System.out.println("The change was not kept in memory.");
                }
            }
        } catch (IOException ex) {
            System.out.println("Project could not start: " + ex.getMessage());
            System.out.println("Please correct the data file and restart.");
        }
    }

    private static void showMenu() {
        System.out.println("\n========== SAVINGS GOAL MENU ==========");
        System.out.println("1. Add short-term goal");
        System.out.println("2. Add long-term goal");
        System.out.println("3. View goals and progress");
        System.out.println("4. Add contribution");
        System.out.println("5. View contribution history");
        System.out.println("6. View reports");
        System.out.println("0. Exit");
        System.out.println("=======================================");
    }

    private static void addGoal(SavingsService service, String type) throws IOException {
        System.out.println("\nAdd " + type + " goal");
        String title = readRequiredText("Title: ");
        int target = readInt("Target in whole rupees (1-1000000): ");

        service.addGoal(type, title, target);
        System.out.println("Goal saved successfully.");
    }

    private static void addContribution(SavingsService service) throws IOException {
        System.out.println("\nAdd contribution");
        int goalId = readInt("Goal ID: ");
        int amount = readInt("Amount in whole rupees: ");
        String note = readRequiredText("Note: ");

        service.addContribution(goalId, amount, note);
        System.out.println("Contribution saved successfully.");
    }

    private static void viewReports(SavingsService service) throws IOException {
        service.showReport();
        String answer = readLine("Save report to data/report.txt? (y/n): ");

        if (answer.equalsIgnoreCase("y")) {
            service.saveReport();
            System.out.println("Report saved successfully.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            if (value.isEmpty()) {
                System.out.println("This field is required.");
            } else if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
                System.out.println("Do not use | or line breaks.");
            } else {
                return value;
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
