package com.retech.dao;

import com.retech.database.DBConnection;
import com.retech.model.Payment;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    // 1. ADD PAYMENT AND MARK INVOICE AS PAID
    // Both operations happen in one database transaction.
    public boolean addPaymentAndMarkInvoicePaid(Payment payment) {

        String checkSql =
                "SELECT grand_total, status FROM invoices " +
                        "WHERE invoice_id = ? FOR UPDATE";

        String insertSql =
                "INSERT INTO payments " +
                        "(invoice_id, amount_paid, payment_method, change_amount) " +
                        "VALUES (?, ?, ?, ?)";

        String updateSql =
                "UPDATE invoices SET status = 'Paid' " +
                        "WHERE invoice_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BigDecimal grandTotal;

                // Check invoice and lock its row
                try (PreparedStatement ps =
                             connection.prepareStatement(checkSql)) {

                    ps.setInt(1, payment.getInvoiceId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Invoice not found.");
                        }

                        if (!"Unpaid".equalsIgnoreCase(
                                rs.getString("status"))) {

                            throw new SQLException("Invoice already paid.");
                        }

                        grandTotal = rs.getBigDecimal("grand_total");
                    }
                }

                if (grandTotal == null) {
                    throw new SQLException("Invalid invoice total.");
                }

                // Validate payment method and amount
                if (payment.getAmountPaid() == null ||
                        payment.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {

                    throw new SQLException("Invalid payment amount.");
                }

                if ("Cash".equalsIgnoreCase(payment.getPaymentMethod())) {

                    if (payment.getAmountPaid().compareTo(grandTotal) < 0) {
                        throw new SQLException("Insufficient cash payment.");
                    }

                    payment.setChangeAmount(
                            payment.getAmountPaid().subtract(grandTotal)
                    );

                } else if ("Card".equalsIgnoreCase(payment.getPaymentMethod())) {

                    if (payment.getAmountPaid().compareTo(grandTotal) != 0) {
                        throw new SQLException(
                                "Card payment must be the exact invoice amount."
                        );
                    }

                    payment.setChangeAmount(BigDecimal.ZERO);

                } else {
                    throw new SQLException("Invalid payment method.");
                }

                // Insert payment
                try (PreparedStatement ps =
                             connection.prepareStatement(
                                     insertSql,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, payment.getInvoiceId());
                    ps.setBigDecimal(2, payment.getAmountPaid());
                    ps.setString(3, payment.getPaymentMethod());
                    ps.setBigDecimal(4, payment.getChangeAmount());

                    int affectedRows = ps.executeUpdate();

                    if (affectedRows != 1) {
                        throw new SQLException("Payment insertion failed.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            payment.setPaymentId(keys.getInt(1));
                        }
                    }
                }

                // Update invoice status
                try (PreparedStatement ps =
                             connection.prepareStatement(updateSql)) {

                    ps.setInt(1, payment.getInvoiceId());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Invoice update failed.");
                    }
                }

                // Save both operations
                connection.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();

                System.out.println(
                        "Payment transaction failed: " + e.getMessage()
                );

                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Payment database error: " + e.getMessage()
            );

            return false;
        }
    }

    // 2. GET ALL PAYMENTS
    public List<Payment> getAllPayments() {

        String sql = "SELECT * FROM payments ORDER BY payment_id DESC";

        return executeListQuery(sql, null);
    }

    // 3. GET PAYMENT BY ID
    public Payment getPaymentById(int paymentId) {

        String sql =
                "SELECT * FROM payments WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, paymentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Get payment error: " + e.getMessage()
            );
        }

        return null;
    }

    // 4. GET PAYMENT BY INVOICE ID
    public Payment getPaymentByInvoiceId(int invoiceId) {

        String sql =
                "SELECT * FROM payments WHERE invoice_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Get payment by invoice error: " + e.getMessage()
            );
        }

        return null;
    }

    // 5. SEARCH PAYMENTS
    public List<Payment> searchPayments(String keyword) {

        String sql =
                "SELECT p.* FROM payments p " +
                        "INNER JOIN invoices i ON p.invoice_id = i.invoice_id " +
                        "WHERE CAST(p.payment_id AS CHAR) LIKE ? " +
                        "OR CAST(p.invoice_id AS CHAR) LIKE ? " +
                        "OR p.payment_method LIKE ? " +
                        "OR i.invoice_number LIKE ? " +
                        "ORDER BY p.payment_id DESC";

        String searchValue = "%" + keyword + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);
            ps.setString(4, searchValue);

            try (ResultSet rs = ps.executeQuery()) {

                List<Payment> paymentList = new ArrayList<>();

                while (rs.next()) {
                    paymentList.add(mapResultSetToPayment(rs));
                }

                return paymentList;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Search payments error: " + e.getMessage()
            );
        }

        return new ArrayList<>();
    }

    // 6. COMMON LIST QUERY
    private List<Payment> executeListQuery(
            String sql, String parameter) {

        List<Payment> paymentList = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            if (parameter != null) {
                ps.setString(1, parameter);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    paymentList.add(mapResultSetToPayment(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Payment list error: " + e.getMessage()
            );
        }

        return paymentList;
    }

    // 7. MAP RESULT SET TO PAYMENT OBJECT
    private Payment mapResultSetToPayment(ResultSet rs)
            throws SQLException {

        Payment payment = new Payment();

        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setInvoiceId(rs.getInt("invoice_id"));
        payment.setAmountPaid(rs.getBigDecimal("amount_paid"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setChangeAmount(rs.getBigDecimal("change_amount"));

        Timestamp timestamp = rs.getTimestamp("payment_date");

        if (timestamp != null) {
            payment.setPaymentDate(timestamp.toLocalDateTime());
        }

        return payment;
    }
}