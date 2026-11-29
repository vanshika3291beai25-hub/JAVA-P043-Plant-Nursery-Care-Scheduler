package db;

import model.Plant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/nursery_db";
    private static final String USER = "root";
    private static final String PASS = "Vanshika@9277"; // Update with your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // CREATE
    public void addPlant(Plant p) throws SQLException {
        String sql = "INSERT INTO plants (species, category, quantity, purchase_cost, selling_price, " +
                     "watering_interval_days, fertilizing_interval_days, inspection_interval_days, days_since_last_care) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getSpecies());
            ps.setString(2, p.getCategory());
            ps.setInt(3, p.getQuantity());
            ps.setDouble(4, p.getPurchaseCost());
            ps.setDouble(5, p.getSellingPrice());
            ps.setInt(6, p.getWateringInterval());
            ps.setInt(7, p.getFertilizingInterval());
            ps.setInt(8, p.getInspectionInterval());
            ps.setInt(9, p.getDaysSinceLastCare());
            ps.executeUpdate();
        }
    }

    // READ (ResultSet cursor iteration & Java-object mapping)
    public List<Plant> getAllPlants() throws SQLException {
        List<Plant> list = new ArrayList<>();
        String sql = "SELECT * FROM plants";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Plant(
                    rs.getInt("plant_id"),
                    rs.getString("species"),
                    rs.getString("category"),
                    rs.getInt("quantity"),
                    rs.getDouble("purchase_cost"),
                    rs.getDouble("selling_price"),
                    rs.getInt("watering_interval_days"),
                    rs.getInt("fertilizing_interval_days"),
                    rs.getInt("inspection_interval_days"),
                    rs.getInt("days_since_last_care"),
                    rs.getInt("damaged_count")
                ));
            }
        }
        return list;
    }

    // UPDATE (Care completed / Stock adjustment)
    public void recordCareCompleted(int plantId) throws SQLException {
        String updateSql = "UPDATE plants SET days_since_last_care = 0 WHERE plant_id = ?";
        String logSql = "INSERT INTO transactions (plant_id, tx_type, quantity_changed, amount) VALUES (?, 'CARE_DONE', 0, 0)";
        try (Connection conn = getConnection();
             PreparedStatement ps1 = conn.prepareStatement(updateSql);
             PreparedStatement ps2 = conn.prepareStatement(logSql)) {
            ps1.setInt(1, plantId);
            ps1.executeUpdate();
            ps2.setInt(1, plantId);
            ps2.executeUpdate();
        }
    }

    // UPDATE + INSERT Transaction (Sales or Damage)
    public void recordStockChange(int plantId, String type, int qty, double unitPrice) throws SQLException {
        String updateSql = type.equals("DAMAGE")
            ? "UPDATE plants SET quantity = quantity - ?, damaged_count = damaged_count + ? WHERE plant_id = ? AND quantity >= ?"
            : "UPDATE plants SET quantity = quantity - ? WHERE plant_id = ? AND quantity >= ?";
        String logSql = "INSERT INTO transactions (plant_id, tx_type, quantity_changed, amount) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false); // Transaction safety
            try (PreparedStatement ps1 = conn.prepareStatement(updateSql);
                 PreparedStatement ps2 = conn.prepareStatement(logSql)) {

                if (type.equals("DAMAGE")) {
                    ps1.setInt(1, qty);
                    ps1.setInt(2, qty);
                    ps1.setInt(3, plantId);
                    ps1.setInt(4, qty);
                } else {
                    ps1.setInt(1, qty);
                    ps1.setInt(2, plantId);
                    ps1.setInt(3, qty);
                }

                int rows = ps1.executeUpdate();
                if (rows == 0) throw new SQLException("Insufficient stock or invalid Plant ID.");

                ps2.setInt(1, plantId);
                ps2.setString(2, type);
                ps2.setInt(3, qty);
                ps2.setDouble(4, type.equals("SALE") ? qty * unitPrice : 0.0);
                ps2.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public double getTotalSalesRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions WHERE tx_type = 'SALE'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getDouble("total") : 0.0;
        }
    }
}