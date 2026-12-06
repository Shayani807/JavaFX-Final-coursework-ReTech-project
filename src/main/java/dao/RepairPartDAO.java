package com.retech.dao;

import com.retech.database.DBConnection;
import com.retech.model.RepairPart;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RepairPartDAO {

    // Allocate spare parts to a repair
    public boolean addRepairPart(RepairPart repairPart) {

        String stockSql =
                "SELECT quantity, unit_price FROM spare_parts " +
                        "WHERE part_id = ? FOR UPDATE";

        String insertSql =
                "INSERT INTO repair_parts " +
                        "(repair_id, part_id, quantity, unit_price, line_total) " +
                        "VALUES (?, ?, ?, ?, ?)";

        String updateStockSql =
                "UPDATE spare_parts SET quantity = quantity - ? " +
                        "WHERE part_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                if (repairPart.getQuantity() <= 0) {
                    throw new SQLException("Quantity must be greater than zero.");
                }

                // Check whether invoice already exists
                String invoiceCheck =
                        "SELECT invoice_id FROM invoices WHERE repair_id = ?";

                try (PreparedStatement ps =
                             connection.prepareStatement(invoiceCheck)) {

                    ps.setInt(1, repairPart.getRepairId());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException(
                                    "Cannot allocate parts after invoice creation."
                            );
                        }
                    }
                }

                // Lock and check stock
                BigDecimal unitPrice;

                try (PreparedStatement ps =
                             connection.prepareStatement(stockSql)) {

                    ps.setInt(1, repairPart.getPartId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Spare part not found.");
                        }

                        int availableQuantity = rs.getInt("quantity");

                        if (availableQuantity < repairPart.getQuantity()) {
                            throw new SQLException("Insufficient stock.");
                        }

                        unitPrice = rs.getBigDecimal("unit_price");
                    }
                }

                BigDecimal lineTotal = unitPrice.multiply(
                        BigDecimal.valueOf(repairPart.getQuantity())
                );

                // Insert allocation
                try (PreparedStatement ps =
                             connection.prepareStatement(insertSql)) {

                    ps.setInt(1, repairPart.getRepairId());
                    ps.setInt(2, repairPart.getPartId());
                    ps.setInt(3, repairPart.getQuantity());
                    ps.setBigDecimal(4, unitPrice);
                    ps.setBigDecimal(5, lineTotal);

                    ps.executeUpdate();
                }

                // Reduce stock
                try (PreparedStatement ps =
                             connection.prepareStatement(updateStockSql)) {

                    ps.setInt(1, repairPart.getQuantity());
                    ps.setInt(2, repairPart.getPartId());

                    ps.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Allocation failed: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get allocated parts for a repair
    public List<RepairPart> getRepairPartsByRepairId(int repairId) {

        List<RepairPart> repairParts = new ArrayList<>();

        String sql =
                "SELECT * FROM repair_parts WHERE repair_id = ? " +
                        "ORDER BY allocated_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, repairId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    RepairPart repairPart = new RepairPart();

                    repairPart.setRepairPartId(
                            rs.getInt("repair_part_id")
                    );

                    repairPart.setRepairId(
                            rs.getInt("repair_id")
                    );

                    repairPart.setPartId(
                            rs.getInt("part_id")
                    );

                    repairPart.setQuantity(
                            rs.getInt("quantity")
                    );

                    repairPart.setUnitPrice(
                            rs.getBigDecimal("unit_price")
                    );

                    repairPart.setLineTotal(
                            rs.getBigDecimal("line_total")
                    );

                    Timestamp timestamp =
                            rs.getTimestamp("allocated_at");

                    if (timestamp != null) {
                        repairPart.setAllocatedAt(
                                timestamp.toLocalDateTime()
                        );
                    }

                    repairParts.add(repairPart);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return repairParts;
    }

    // Remove allocation and restore stock
    public boolean removeRepairPart(int repairPartId) {

        String allocationSql =
                "SELECT repair_id, part_id, quantity " +
                        "FROM repair_parts WHERE repair_part_id = ? FOR UPDATE";

        String invoiceCheck =
                "SELECT invoice_id FROM invoices WHERE repair_id = ?";

        String deleteSql =
                "DELETE FROM repair_parts WHERE repair_part_id = ?";

        String restoreStockSql =
                "UPDATE spare_parts SET quantity = quantity + ? " +
                        "WHERE part_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int repairId;
                int partId;
                int quantity;

                try (PreparedStatement ps =
                             connection.prepareStatement(allocationSql)) {

                    ps.setInt(1, repairPartId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Allocation not found.");
                        }

                        repairId = rs.getInt("repair_id");
                        partId = rs.getInt("part_id");
                        quantity = rs.getInt("quantity");
                    }
                }

                // Do not remove after invoice creation
                try (PreparedStatement ps =
                             connection.prepareStatement(invoiceCheck)) {

                    ps.setInt(1, repairId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            throw new SQLException(
                                    "Cannot remove allocation after invoicing."
                            );
                        }
                    }
                }

                // Delete allocation
                try (PreparedStatement ps =
                             connection.prepareStatement(deleteSql)) {

                    ps.setInt(1, repairPartId);
                    ps.executeUpdate();
                }

                // Restore stock
                try (PreparedStatement ps =
                             connection.prepareStatement(restoreStockSql)) {

                    ps.setInt(1, quantity);
                    ps.setInt(2, partId);
                    ps.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Remove allocation failed: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}