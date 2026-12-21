package washtrack.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/washtrack?useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Makassar&connectTimeout=3000&socketTimeout=5000";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static boolean driverTersedia = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverTersedia = true;
        } catch (ClassNotFoundException e) {
            driverTersedia = false;
            System.err.println("[WashTrack DB] Driver MySQL JDBC tidak ditemukan di classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!driverTersedia) {
            throw new SQLException("Driver MySQL JDBC (mysql-connector-j) belum dimuat.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean tesKoneksi() {
        if (!driverTersedia) {
            return false;
        }
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[WashTrack DB] Mode Offline (MySQL XAMPP tidak terhubung): " + e.getMessage());
            return false;
        }
    }
}
