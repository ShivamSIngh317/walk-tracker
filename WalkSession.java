public class WalkSession {
    private int userId;
    private double distance;
    private int steps;
    private int calories;
    private String time;

    // Constructor updated to include userId
    public WalkSession(int userId, double distance, int steps, int calories, String time) {
        this.userId = userId;
        this.distance = distance;
        this.steps = steps;
        this.calories = calories;
        this.time = time;
    }

    // Getters
    public int getUserId() { return userId; }
    public double getDistance() { return distance; }
    public int getSteps() { return steps; }
    public int getCalories() { return calories; }
    public String getTime() { return time; }
}