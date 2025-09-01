package pos.dao;

import pos.model.Sale;
import pos.dao.DatabaseHelper;
import pos.session.Session;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    public int addSale(Sale sale) {
        String sql = "INSERT INTO sales(user_id, date, customer_id, total_amount, paid_amount, balance, payment_method,tax,total_discount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            pstmt.setTimestamp(2, Timestamp.valueOf(sale.getDate()));
            pstmt.setInt(3, sale.getCustomerId());
            pstmt.setDouble(4, sale.getTotalAmount());
            pstmt.setDouble(5, sale.getPaidAmount());
            pstmt.setDouble(6, sale.getBalance());
            pstmt.setString(7, sale.getPaymentMethod());
            pstmt.setDouble(8,sale.getTaxRate());
            pstmt.setDouble(9,sale.getDiscount());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) return -1;

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    sale.setId(id);
                    return id;
                } else {
                    return -1;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<Sale> getAllSales() {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE user_id = ? ORDER BY date DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Sale sale = new Sale();
                sale.setId(rs.getInt("id"));
                sale.setDate(rs.getTimestamp("date").toLocalDateTime());
                sale.setCustomerId(rs.getInt("customer_id"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setPaidAmount(rs.getDouble("paid_amount"));
                sale.setBalance(rs.getDouble("balance"));
                sale.setPaymentMethod(rs.getString("payment_method"));
                sale.setTaxRate(rs.getDouble("tax"));
                sale.setDiscount(rs.getDouble("total_discount"));
                sale.setBill(rs.getString("bill"));
                list.add(sale);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateSalePayment(Sale sale) {
        String sql = "UPDATE sales SET paid_amount = ?, balance = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            stmt.setDouble(1, sale.getPaidAmount());
            stmt.setDouble(2, sale.getBalance());
            stmt.setInt(3, sale.getId());
            stmt.setInt(4, userId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Sale> getSalesByCustomerId(int customerId) {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE user_id = ? AND customer_id = ? ORDER BY date DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            pstmt.setInt(2, customerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Sale sale = new Sale();
                sale.setId(rs.getInt("id"));
                sale.setDate(rs.getTimestamp("date").toLocalDateTime());
                sale.setCustomerId(rs.getInt("customer_id"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setPaidAmount(rs.getDouble("paid_amount"));
                sale.setBalance(rs.getDouble("balance"));
                sale.setPaymentMethod(rs.getString("payment_method"));
                sale.setTaxRate(rs.getDouble("tax"));
                sale.setDiscount(rs.getDouble("total_discount"));
                sale.setBill(rs.getString("bill"));
                list.add(sale);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void updateInvoicePath(Sale sale) {
        String sql = "UPDATE sales SET bill = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sale.getBill());
            stmt.setInt(2, sale.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
