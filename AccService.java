import java.sql.*;

public class AccService {

    public double getBalance(int userId) {
        String sql = "SELECT balance FROM accounts WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public boolean withdraw(int userId, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sel = "SELECT account_id, balance FROM accounts WHERE user_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sel)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { conn.rollback(); return false; }
                    int accountId = rs.getInt("account_id");
                    double balance = rs.getDouble("balance");
                    if (amount > balance) { conn.rollback(); return false; }

                    String up = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
                    try (PreparedStatement psUp = conn.prepareStatement(up)) {
                        psUp.setDouble(1, amount);
                        psUp.setInt(2, accountId);
                        psUp.executeUpdate();
                    }

                    String ins = "INSERT INTO transactions (account_id, type, amount) VALUES (?, 'WITHDRAW', ?)";
                    try (PreparedStatement psIns = conn.prepareStatement(ins)) {
                        psIns.setInt(1, accountId);
                        psIns.setDouble(2, amount);
                        psIns.executeUpdate();
                    }

                    conn.commit();
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    public boolean deposit(int userId, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sel = "SELECT account_id FROM accounts WHERE user_id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sel)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { conn.rollback(); return false; }
                    int accountId = rs.getInt("account_id");

                    String up = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
                    try (PreparedStatement psUp = conn.prepareStatement(up)) {
                        psUp.setDouble(1, amount);
                        psUp.setInt(2, accountId);
                        psUp.executeUpdate();
                    }

                    String ins = "INSERT INTO transactions (account_id, type, amount) VALUES (?, 'DEPOSIT', ?)";
                    try (PreparedStatement psIns = conn.prepareStatement(ins)) {
                        psIns.setInt(1, accountId);
                        psIns.setDouble(2, amount);
                        psIns.executeUpdate();
                    }

                    conn.commit();
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    public boolean transfer(int fromUserId, int toUserId, double amount) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sel = "SELECT account_id, user_id, balance FROM accounts WHERE user_id IN (?, ?) FOR UPDATE";
            int fromAccountId = -1, toAccountId = -1;
            double fromBalance = 0;
            try (PreparedStatement ps = conn.prepareStatement(sel)) {
                ps.setInt(1, fromUserId);
                ps.setInt(2, toUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int aid = rs.getInt("account_id");
                        int uid = rs.getInt("user_id");
                        double bal = rs.getDouble("balance");
                        if (uid == fromUserId) { fromAccountId = aid; fromBalance = bal; }
                        if (uid == toUserId) toAccountId = aid;
                    }
                }
            }
            if (fromAccountId == -1 || toAccountId == -1) { conn.rollback(); return false; }
            if (amount > fromBalance) { conn.rollback(); return false; }

            String upFrom = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
            try (PreparedStatement psUp = conn.prepareStatement(upFrom)) {
                psUp.setDouble(1, amount);
                psUp.setInt(2, fromAccountId);
                psUp.executeUpdate();
            }

            String upTo = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
            try (PreparedStatement psUp = conn.prepareStatement(upTo)) {
                psUp.setDouble(1, amount);
                psUp.setInt(2, toAccountId);
                psUp.executeUpdate();
            }

            try (PreparedStatement psIns = conn.prepareStatement("INSERT INTO transactions (account_id, type, amount) VALUES (?, 'TRANSFER_OUT', ?)")) {
                psIns.setInt(1, fromAccountId);
                psIns.setDouble(2, amount);
                psIns.executeUpdate();
            }
            try (PreparedStatement psIns2 = conn.prepareStatement("INSERT INTO transactions (account_id, type, amount) VALUES (?, 'TRANSFER_IN', ?)")) {
                psIns2.setInt(1, toAccountId);
                psIns2.setDouble(2, amount);
                psIns2.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }
}