package com.retech.service;

import com.retech.dao.RepairDAO;
import com.retech.dao.InvoiceDAO;
import com.retech.model.Repair;
import com.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RepairService {

    private final RepairDAO repairDAO;
    private final InvoiceDAO invoiceDAO;

    public RepairService() {
        repairDAO = new RepairDAO();
        invoiceDAO = new InvoiceDAO();
    }

    // 1. Register new repair
    public boolean addRepair(Repair repair) {

        if (repair == null) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(repair.getRepairRef())
                || !ValidationUtil.isNotEmpty(repair.getDeviceType())
                || !ValidationUtil.isNotEmpty(repair.getBrand())
                || !ValidationUtil.isNotEmpty(repair.getModel())
                || !ValidationUtil.isNotEmpty(repair.getIssueDescription())) {
            return false;
        }

        if (repair.getCustomerId() <= 0) {
            return false;
        }

        if (!ValidationUtil.isValidAmount(repair.getServiceCharge())) {
            return false;
        }

        if (repair.getReceivedDate() == null) {
            return false;
        }

        if (repair.getEstimatedCompletionDate() != null
                && !ValidationUtil.isValidDateRange(
                repair.getReceivedDate(),
                repair.getEstimatedCompletionDate())) {
            return false;
        }

        if (repair.getRepairRef().length() > 20
                || repair.getDeviceType().length() > 50
                || repair.getBrand().length() > 50
                || repair.getModel().length() > 50) {
            return false;
        }

        repair.setStatus("Received");

        return repairDAO.addRepair(repair);
    }

    // 2. Update repair details
    public boolean updateRepair(Repair repair) {

        if (repair == null || repair.getRepairId() <= 0) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(repair.getDeviceType())
                || !ValidationUtil.isNotEmpty(repair.getBrand())
                || !ValidationUtil.isNotEmpty(repair.getModel())
                || !ValidationUtil.isNotEmpty(repair.getIssueDescription())) {
            return false;
        }

        if (!ValidationUtil.isValidAmount(repair.getServiceCharge())) {
            return false;
        }

        if (repair.getReceivedDate() == null) {
            return false;
        }

        if (repair.getEstimatedCompletionDate() != null
                && !ValidationUtil.isValidDateRange(
                repair.getReceivedDate(),
                repair.getEstimatedCompletionDate())) {
            return false;
        }

        Repair existingRepair = getRepairById(repair.getRepairId());

        if (existingRepair == null
                || "Collected".equals(existingRepair.getStatus())
                || "Cancelled".equals(existingRepair.getStatus())) {
            return false;
        }

        return repairDAO.updateRepair(repair);
    }

    // 3. Change repair status
    public boolean updateRepairStatus(int repairId, String newStatus) {

        if (repairId <= 0 || !ValidationUtil.isNotEmpty(newStatus)) {
            return false;
        }

        Repair repair = getRepairById(repairId);

        if (repair == null) {
            return false;
        }

        if (!ValidationUtil.isValidRepairStatusTransition(
                repair.getStatus(), newStatus)) {
            return false;
        }

        // Cancellation is not allowed after invoice creation
        if ("Cancelled".equals(newStatus)
                && invoiceDAO.getInvoiceByRepairId(repairId) != null) {
            return false;
        }

        return repairDAO.updateRepairStatus(repairId, newStatus);
    }

    // 4. Get repair by ID
    public Repair getRepairById(int repairId) {

        if (repairId <= 0) {
            return null;
        }

        List<Repair> repairs = repairDAO.getAllRepairs();

        for (Repair repair : repairs) {
            if (repair.getRepairId() == repairId) {
                return repair;
            }
        }

        return null;
    }

    // 5. Get all repairs
    public List<Repair> getAllRepairs() {
        return repairDAO.getAllRepairs();
    }

    // 6. Search repairs
    public List<Repair> searchRepairs(String keyword) {

        if (!ValidationUtil.isNotEmpty(keyword)) {
            return getAllRepairs();
        }

        return repairDAO.searchRepairs(keyword.trim());
    }

    // 7. Get repairs by status
    public List<Repair> getRepairsByStatus(String status) {

        if (!ValidationUtil.isNotEmpty(status)) {
            return getAllRepairs();
        }

        return repairDAO.getRepairsByStatus(status);
    }
}