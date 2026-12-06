package com.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RepairPart {

    private int repairPartId;
    private int repairId;
    private int partId;

    private int quantity;

    private BigDecimal unitPrice;
    private BigDecimal lineTotal;

    private LocalDateTime allocatedAt;

    // Default Constructor
    public RepairPart() {
    }

    // Parameterized Constructor
    public RepairPart(int repairPartId, int repairId,
                      int partId, int quantity,
                      BigDecimal unitPrice,
                      BigDecimal lineTotal,
                      LocalDateTime allocatedAt) {

        this.repairPartId = repairPartId;
        this.repairId = repairId;
        this.partId = partId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
        this.allocatedAt = allocatedAt;
    }

    // Getters and Setters

    public int getRepairPartId() {
        return repairPartId;
    }

    public void setRepairPartId(int repairPartId) {
        this.repairPartId = repairPartId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public int getPartId() {
        return partId;
    }

    public void setPartId(int partId) {
        this.partId = partId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    public LocalDateTime getAllocatedAt() {
        return allocatedAt;
    }

    public void setAllocatedAt(LocalDateTime allocatedAt) {
        this.allocatedAt = allocatedAt;
    }

    // Calculate Line Total
    public void calculateLineTotal() {

        if (unitPrice != null && quantity > 0) {
            lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );
        } else {
            lineTotal = BigDecimal.ZERO;
        }
    }
}