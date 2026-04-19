import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlserver://192.168.224.1:1433;databaseName=BookManagementDB;encrypt=true;trustServerCertificate=true;";
    //private static final String USER = "bookuser"; // or your SQL login
    //private static final String PASSWORD = "BookPass123";
    private static final String USER = "javauser";
    private static final String PASSWORD = "JavaPass123";
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL,USER, PASSWORD);
    }
    
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
