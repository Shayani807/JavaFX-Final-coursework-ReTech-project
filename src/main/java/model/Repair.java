package com.retech.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Repair {

    private int repairId;
    private String repairRef;
    private int customerId;

    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;

    private String issueDescription;
    private String diagnosis;
    private String technicianNotes;
    private String assignedTechnician;

    private LocalDate receivedDate;
    private LocalDate estimatedCompletionDate;

    private BigDecimal serviceCharge;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default Constructor
    public Repair() {
    }

    // Parameterized Constructor
    public Repair(int repairId, String repairRef, int customerId,
                  String deviceType, String brand, String model,
                  String serialNumber, String issueDescription,
                  String diagnosis, String technicianNotes,
                  String assignedTechnician, LocalDate receivedDate,
                  LocalDate estimatedCompletionDate,
                  BigDecimal serviceCharge, String status,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {

        this.repairId = repairId;
        this.repairRef = repairRef;
        this.customerId = customerId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.issueDescription = issueDescription;
        this.diagnosis = diagnosis;
        this.technicianNotes = technicianNotes;
        this.assignedTechnician = assignedTechnician;
        this.receivedDate = receivedDate;
        this.estimatedCompletionDate = estimatedCompletionDate;
        this.serviceCharge = serviceCharge;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public String getRepairRef() {
        return repairRef;
    }

    public void setRepairRef(String repairRef) {
        this.repairRef = repairRef;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTechnicianNotes() {
        return technicianNotes;
    }

    public void setTechnicianNotes(String technicianNotes) {
        this.technicianNotes = technicianNotes;
    }

    public String getAssignedTechnician() {
        return assignedTechnician;
    }

    public void setAssignedTechnician(String assignedTechnician) {
        this.assignedTechnician = assignedTechnician;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDate receivedDate) {
        this.receivedDate = receivedDate;
    }

    public LocalDate getEstimatedCompletionDate() {
        return estimatedCompletionDate;
    }

    public void setEstimatedCompletionDate(LocalDate estimatedCompletionDate) {
        this.estimatedCompletionDate = estimatedCompletionDate;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(BigDecimal serviceCharge) {
        this.serviceCharge = serviceCharge;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}