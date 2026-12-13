public class Contribution {
    private final int id;
    private final int goalId;
    private final int amountRupees;
    private final String note;

    public Contribution(int id, int goalId, int amountRupees, String note) {
        this.id = id;
        this.goalId = goalId;
        this.amountRupees = amountRupees;
        this.note = note;
    }

    public int getId() {
        return id;
    }

    public int getGoalId() {
        return goalId;
    }

    public int getAmountRupees() {
        return amountRupees;
    }

    public String getNote() {
        return note;
    }

    public void showDetails() {
        System.out.printf("Contribution ID: %d | Goal ID: %d | Amount: Rs.%d | Note: %s%n",
                id, goalId, amountRupees, note);
    }
}
