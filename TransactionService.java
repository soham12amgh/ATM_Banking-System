import java.sql.*;

public class TransactionService {
    public void showTransactionsByUser(int userId) {
        String sql = "SELECT t.timestamp, t.type, t.amount FROM transactions t " +
                     "JOIN accounts a ON t.account_id = a.account_id " +
                     "WHERE a.user_id = ? ORDER BY t.timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("---- Transactions ----");
                while (rs.next()) {
                    System.out.printf("%s | %s | %.2f%n",
                            rs.getTimestamp("timestamp"),
                            rs.getString("type"),
                            rs.getDouble("amount"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}