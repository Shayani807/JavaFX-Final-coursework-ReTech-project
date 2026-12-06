package com.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private int paymentId;
    private int invoiceId;

    private BigDecimal amountPaid;
    private String paymentMethod;
    private BigDecimal changeAmount;

    private LocalDateTime paymentDate;

    // Default Constructor
    public Payment() {
    }

    // Parameterized Constructor
    public Payment(int paymentId, int invoiceId,
                   BigDecimal amountPaid,
                   String paymentMethod,
                   BigDecimal changeAmount,
                   LocalDateTime paymentDate) {

        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.changeAmount = changeAmount;
        this.paymentDate = paymentDate;
    }

    // Getters and Setters

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    // Calculate Cash Change
    public void calculateChange(BigDecimal grandTotal) {

        if (amountPaid == null || grandTotal == null) {
            changeAmount = BigDecimal.ZERO;
            return;
        }

        if ("Cash".equalsIgnoreCase(paymentMethod)) {
            changeAmount = amountPaid.subtract(grandTotal);
        } else {
            changeAmount = BigDecimal.ZERO;
        }
    }

    // Check Full Payment
    public boolean isFullPayment(BigDecimal grandTotal) {

        if (amountPaid == null || grandTotal == null) {
            return false;
        }

        return amountPaid.compareTo(grandTotal) >= 0;
    }
}