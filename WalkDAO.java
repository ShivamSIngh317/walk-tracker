import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class WalkDAO {
    // Replace with your actual MySQL credentials
    private static final String URL = "jdbc:mysql://localhost:3306/FitnessTracker";
    private static final String USER = "root";
    private static final String PASSWORD = "Nyla@947980"; 

    public boolean saveWalk(WalkSession walk) {
       // NEW: Added user_id to the SQL query
        String query = "INSERT INTO walk_sessions (user_id, distance_km, steps, calories, time_duration) VALUES (?, ?, ?, ?, ?)";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Could not find the JDBC driver.");
            return false;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            // NEW: Set the parameters to match the ? in the query
            pstmt.setInt(1, walk.getUserId());
            pstmt.setDouble(2, walk.getDistance());
            pstmt.setInt(3, walk.getSteps());
            pstmt.setInt(4, walk.getCalories());
            pstmt.setString(5, walk.getTime());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("Database query failed.");
            e.printStackTrace();
            return false;
        }
    }
}