package com.retech.dao;

import com.retech.database.DBConnection;
import com.retech.model.Invoice;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    // Create invoice
    public boolean addInvoice(Invoice invoice) {

        String sql =
                "INSERT INTO invoices " +
                        "(invoice_number, repair_id, customer_id, " +
                        "parts_total, service_charge, grand_total, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, invoice.getInvoiceNumber());
            ps.setInt(2, invoice.getRepairId());
            ps.setInt(3, invoice.getCustomerId());
            ps.setBigDecimal(4, invoice.getPartsTotal());
            ps.setBigDecimal(5, invoice.getServiceCharge());
            ps.setBigDecimal(6, invoice.getGrandTotal());
            ps.setString(7, "Unpaid");

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        invoice.setInvoiceId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Invoice creation failed: " + e.getMessage());
        }

        return false;
    }

    // Get all invoices
    public List<Invoice> getAllInvoices() {

        List<Invoice> invoices = new ArrayList<>();

        String sql = "SELECT * FROM invoices ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                invoices.add(mapResultSetToInvoice(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return invoices;
    }

    // Get invoice by ID
    public Invoice getInvoiceById(int invoiceId) {

        String sql = "SELECT * FROM invoices WHERE invoice_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get invoice by repair ID
    public Invoice getInvoiceByRepairId(int repairId) {

        String sql = "SELECT * FROM invoices WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, repairId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Search invoices
    public List<Invoice> searchInvoices(String keyword) {

        List<Invoice> invoices = new ArrayList<>();

        String sql =
                "SELECT * FROM invoices " +
                        "WHERE invoice_number LIKE ? OR status LIKE ? " +
                        "ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    invoices.add(mapResultSetToInvoice(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return invoices;
    }

    // Map database row to Invoice object
    private Invoice mapResultSetToInvoice(ResultSet rs)
            throws SQLException {

        Invoice invoice = new Invoice();

        invoice.setInvoiceId(rs.getInt("invoice_id"));
        invoice.setInvoiceNumber(rs.getString("invoice_number"));
        invoice.setRepairId(rs.getInt("repair_id"));
        invoice.setCustomerId(rs.getInt("customer_id"));

        invoice.setPartsTotal(rs.getBigDecimal("parts_total"));
        invoice.setServiceCharge(rs.getBigDecimal("service_charge"));
        invoice.setGrandTotal(rs.getBigDecimal("grand_total"));

        invoice.setStatus(rs.getString("status"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            invoice.setCreatedAt(timestamp.toLocalDateTime());
        }

        return invoice;
    }
}