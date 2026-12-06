package com.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SparePart {

    private int partId;
    private String partCode;
    private String partName;
    private String category;
    private String compatibleDevice;

    private BigDecimal unitPrice;

    private int quantity;
    private int reorderLevel;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default Constructor
    public SparePart() {
    }

    // Parameterized Constructor
    public SparePart(int partId, String partCode,
                     String partName, String category,
                     String compatibleDevice,
                     BigDecimal unitPrice, int quantity,
                     int reorderLevel,
                     LocalDateTime createdAt,
                     LocalDateTime updatedAt) {

        this.partId = partId;
        this.partCode = partCode;
        this.partName = partName;
        this.category = category;
        this.compatibleDevice = compatibleDevice;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public int getPartId() {
        return partId;
    }

    public void setPartId(int partId) {
        this.partId = partId;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCompatibleDevice() {
        return compatibleDevice;
    }

    public void setCompatibleDevice(String compatibleDevice) {
        this.compatibleDevice = compatibleDevice;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Low Stock Check
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }
}