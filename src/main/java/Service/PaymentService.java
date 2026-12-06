package com.retech.service;

import com.retech.dao.PaymentDAO;
import com.retech.dao.InvoiceDAO;

import com.retech.model.Payment;
import com.retech.model.Invoice;

import com.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;

public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final InvoiceDAO invoiceDAO;

    public PaymentService() {
        paymentDAO = new PaymentDAO();
        invoiceDAO = new InvoiceDAO();
    }

    // 1. PROCESS PAYMENT
    public boolean processPayment(Payment payment) {

        if (payment == null) {
            return false;
        }

        if (payment.getInvoiceId() <= 0) {
            return false;
        }

        if (!ValidationUtil.isPositiveAmount(
                payment.getAmountPaid())) {
            return false;
        }

        if (!ValidationUtil.isValidPaymentMethod(
                payment.getPaymentMethod())) {
            return false;
        }

        // Find invoice
        Invoice invoice =
                invoiceDAO.getInvoiceById(payment.getInvoiceId());

        if (invoice == null) {
            return false;
        }

        // Check invoice status
        if (!"Unpaid".equalsIgnoreCase(invoice.getStatus())) {
            return false;
        }

        BigDecimal grandTotal = invoice.getGrandTotal();

        if (grandTotal == null ||
                grandTotal.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        // Validate full payment
        if (!ValidationUtil.isValidFullPayment(
                payment.getAmountPaid(),
                grandTotal,
                payment.getPaymentMethod())) {
            return false;
        }

        // Calculate cash change
        payment.calculateChange(grandTotal);

        // Save payment and update invoice in one transaction
        return paymentDAO.addPaymentAndMarkInvoicePaid(payment);
    }


    // 2. GET ALL PAYMENTS
    public List<Payment> getAllPayments() {

        return paymentDAO.getAllPayments();
    }


    // 3. GET PAYMENT BY ID
    public Payment getPaymentById(int paymentId) {

        if (paymentId <= 0) {
            return null;
        }

        return paymentDAO.getPaymentById(paymentId);
    }


    // 4. GET PAYMENT BY INVOICE ID
    public Payment getPaymentByInvoiceId(int invoiceId) {

        if (invoiceId <= 0) {
            return null;
        }

        return paymentDAO.getPaymentByInvoiceId(invoiceId);
    }


    // 5. SEARCH PAYMENTS
    public List<Payment> searchPayments(String keyword) {

        if (keyword == null) {
            keyword = "";
        }

        return paymentDAO.searchPayments(keyword.trim());
    }
}