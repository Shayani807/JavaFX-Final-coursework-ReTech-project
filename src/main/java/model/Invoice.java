package com.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {

    private int invoiceId;
    private String invoiceNumber;

    private int repairId;
    private int customerId;

    private BigDecimal partsTotal;
    private BigDecimal serviceCharge;
    private BigDecimal grandTotal;

    private String status;

    private LocalDateTime createdAt;

    // Default Constructor
    public Invoice() {
    }

    // Parameterized Constructor
    public Invoice(int invoiceId, String invoiceNumber,
                   int repairId, int customerId,
                   BigDecimal partsTotal,
                   BigDecimal serviceCharge,
                   BigDecimal grandTotal,
                   String status,
                   LocalDateTime createdAt) {

        this.invoiceId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.repairId = repairId;
        this.customerId = customerId;
        this.partsTotal = partsTotal;
        this.serviceCharge = serviceCharge;
        this.grandTotal = grandTotal;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getPartsTotal() {
        return partsTotal;
    }

    public void setPartsTotal(BigDecimal partsTotal) {
        this.partsTotal = partsTotal;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(BigDecimal serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Calculate Grand Total
    public void calculateGrandTotal() {

        BigDecimal parts = partsTotal != null
                ? partsTotal : BigDecimal.ZERO;

        BigDecimal service = serviceCharge != null
                ? serviceCharge : BigDecimal.ZERO;

        grandTotal = parts.add(service);
    }
}