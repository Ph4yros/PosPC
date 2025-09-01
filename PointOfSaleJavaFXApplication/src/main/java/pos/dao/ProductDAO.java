package pos.dao;

import pos.model.Product;
import pos.session.Session;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products(user_id, barcode, name, price, stock, purchase_price, unit, vat) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            pstmt.setString(2, product.getBarcode());
            pstmt.setString(3, product.getName());
            pstmt.setDouble(4, product.getPrice());
            pstmt.setInt(5, product.getStock());
            pstmt.setDouble(6, product.getPurchasePrice());
            pstmt.setString(7, product.getUnit());
            pstmt.setDouble(8, product.getVat());
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET barcode=?, name=?, price=?, stock=?, purchase_price=?, unit=?, vat=? WHERE id=? AND user_id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setString(1, product.getBarcode());
            pstmt.setString(2, product.getName());
            pstmt.setDouble(3, product.getPrice());
            pstmt.setInt(4, product.getStock());
            pstmt.setDouble(5, product.getPurchasePrice());
            pstmt.setString(6, product.getUnit());
            pstmt.setDouble(7, product.getVat());
            pstmt.setInt(8, product.getId());
            pstmt.setInt(9, userId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id=? AND user_id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, id);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE user_id = ? ORDER BY name";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Product p = mapResultSetToProduct(rs);
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE user_id = ? AND (name ILIKE ? OR barcode ILIKE ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();
            String query = "%" + keyword + "%";

            stmt.setInt(1, userId);
            stmt.setString(2, query);
            stmt.setString(3, query);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Product product = mapResultSetToProduct(rs);
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public Product findByBarcode(String barcode) {
        String sql = "SELECT * FROM products WHERE user_id = ? AND barcode=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            pstmt.setString(2, barcode);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Product findByName(String name) {
        String sql = "SELECT * FROM products WHERE user_id = ? AND name = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int userId = Session.getInstance().getUserId();

            pstmt.setInt(1, userId);
            pstmt.setString(2, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setBarcode(rs.getString("barcode"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getDouble("price"));
        p.setStock(rs.getInt("stock"));
        p.setPurchasePrice(rs.getDouble("purchase_price"));
        p.setUnit(rs.getString("unit"));
        p.setVat(rs.getDouble("vat"));
        return p;
    }
}
