import java.sql.*;

public class DbChecker {
    public static void main(String[] args) {
        String url = "jdbc:mysql://mysql-327842e6-akhilkanaboina.c.aivencloud.com:18923/defaultdb?ssl-mode=REQUIRED";
        String user = "avnadmin";
        String password = "AVNS_bYbLzqSlF-W66NdU2U6";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connected successfully!");

            // 1. Check theaters table structure and count
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM theaters")) {
                if (rs.next()) {
                    System.out.println("Total theaters count in 'theaters' table: " + rs.getInt(1));
                }
            }

            // 2. Dump all theaters
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, name, email, location FROM theaters")) {
                System.out.println("------ Theaters Dump ------");
                while (rs.next()) {
                    System.out.printf("ID: %d | Name: %s | Email: %s | Location: %s%n",
                            rs.getLong("id"), rs.getString("name"), rs.getString("email"), rs.getString("location"));
                }
                System.out.println("---------------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
