package pos.dao;

import pos.model.SaleItem;
import pos.dao.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleItemDAO {



    public boolean addSaleItem(SaleItem item) {
        String sql = "INSERT INTO sale_items(sale_id, product_id, product_name, quantity, unit_price, total_price,discount,barcode) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, item.getSaleId());
            pstmt.setInt(2, item.getProductId());
            pstmt.setString(3, item.getProductName());
            pstmt.setInt(4, item.getQuantity());
            pstmt.setDouble(5, item.getUnitPrice());
            pstmt.setDouble(6, item.getTotalPrice());
            pstmt.setDouble(7,item.getDiscount());
            pstmt.setString(8,item.getBarcode());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SaleItem> getSaleItemsBySaleId(int saleId) {
        List<SaleItem> list = new ArrayList<>();
        String sql = "SELECT * FROM sale_items WHERE sale_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, saleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                SaleItem item = new SaleItem();
                item.setId(rs.getInt("id"));
                item.setSaleId(rs.getInt("sale_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setTotalPrice(rs.getDouble("total_price"));
                item.setDiscount(rs.getDouble("discount"));
                item.setBarcode(rs.getString("barcode"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
