package com.retech.dao;

import com.retech.database.DBConnection;
import com.retech.model.SparePart;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SparePartDAO {

    public boolean addSparePart(SparePart part) {
        String sql = "INSERT INTO spare_parts " +
                "(part_code, part_name, category, compatible_device, " +
                "unit_price, quantity, reorder_level) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, part.getPartCode());
            statement.setString(2, part.getPartName());
            statement.setString(3, part.getCategory());
            statement.setString(4, part.getCompatibleDevice());
            statement.setBigDecimal(5, part.getUnitPrice());
            statement.setInt(6, part.getQuantity());
            statement.setInt(7, part.getReorderLevel());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateSparePart(SparePart part) {
        String sql = "UPDATE spare_parts SET " +
                "part_name=?, category=?, compatible_device=?, " +
                "unit_price=?, quantity=?, reorder_level=? " +
                "WHERE part_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, part.getPartName());
            statement.setString(2, part.getCategory());
            statement.setString(3, part.getCompatibleDevice());
            statement.setBigDecimal(4, part.getUnitPrice());
            statement.setInt(5, part.getQuantity());
            statement.setInt(6, part.getReorderLevel());
            statement.setInt(7, part.getPartId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSparePart(int partId) {
        String sql = "DELETE FROM spare_parts WHERE part_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, partId);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean restockPart(int partId, int addedQuantity) {
        if (addedQuantity <= 0 || partId <= 0) return false;

        String sql = "UPDATE spare_parts " +
                "SET quantity = quantity + ? WHERE part_id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, addedQuantity);
            statement.setInt(2, partId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SparePart> getAllSpareParts() {
        String sql = "SELECT * FROM spare_parts ORDER BY part_id DESC";
        return executeListQuery(sql, null);
    }

    public List<SparePart> searchSpareParts(String keyword) {
        String sql = "SELECT * FROM spare_parts WHERE " +
                "part_code LIKE ? OR part_name LIKE ? " +
                "OR category LIKE ? OR compatible_device LIKE ? " +
                "ORDER BY part_id DESC";

        return executeListQuery(sql, keyword);
    }

    public List<SparePart> getLowStockParts() {
        String sql = "SELECT * FROM spare_parts " +
                "WHERE quantity <= reorder_level ORDER BY quantity ASC";

        return executeListQuery(sql, null);
    }

    public List<SparePart> getAvailableParts() {
        String sql = "SELECT * FROM spare_parts " +
                "WHERE quantity > 0 ORDER BY part_name";

        return executeListQuery(sql, null);
    }

    private List<SparePart> executeListQuery(
            String sql, String keyword) {

        List<SparePart> partList = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (keyword != null) {
                String value = "%" + keyword.trim() + "%";

                for (int i = 1; i <= 4; i++) {
                    statement.setString(i, value);
                }
            }

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    partList.add(mapResultSetToSparePart(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return partList;
    }

    private SparePart mapResultSetToSparePart(ResultSet rs)
            throws SQLException {

        SparePart part = new SparePart();

        part.setPartId(rs.getInt("part_id"));
        part.setPartCode(rs.getString("part_code"));
        part.setPartName(rs.getString("part_name"));
        part.setCategory(rs.getString("category"));
        part.setCompatibleDevice(rs.getString("compatible_device"));
        part.setUnitPrice(rs.getBigDecimal("unit_price"));
        part.setQuantity(rs.getInt("quantity"));
        part.setReorderLevel(rs.getInt("reorder_level"));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            part.setCreatedAt(created.toLocalDateTime());
        }

        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            part.setUpdatedAt(updated.toLocalDateTime());
        }

        return part;
    }
}