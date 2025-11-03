import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/employee_db?autoReconnect=true&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "Gautam@13";

    // ✅ Always create a fresh connection when requested
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Database connected successfully!");
            return connection;
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
        }
        return null;
    }

    // Optional: helper to close any connection safely
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("🔒 Connection closed.");
            } catch (SQLException e) {
                System.out.println("❌ Error closing connection: " + e.getMessage());
            }
        }
    }

    // ✅ Test connection
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            if (con != null) System.out.println("🎉 Connected to employee_db!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
