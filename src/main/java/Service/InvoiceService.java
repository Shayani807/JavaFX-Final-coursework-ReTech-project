package com.retech.service;

import com.retech.dao.InvoiceDAO;
import com.retech.dao.RepairDAO;
import com.retech.dao.RepairPartDAO;

import com.retech.model.Invoice;
import com.retech.model.Repair;
import com.retech.model.RepairPart;

import com.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.util.List;

public class InvoiceService {

    private final InvoiceDAO invoiceDAO;
    private final RepairDAO repairDAO;
    private final RepairPartDAO repairPartDAO;

    public InvoiceService() {
        invoiceDAO = new InvoiceDAO();
        repairDAO = new RepairDAO();
        repairPartDAO = new RepairPartDAO();
    }

    // 1. CREATE INVOICE
    public Invoice createInvoice(int repairId) {

        if (repairId <= 0) {
            return null;
        }

        // Check whether repair exists
        Repair repair = repairDAO.getRepairById(repairId);

        if (repair == null) {
            return null;
        }

        // Cancelled repairs cannot be invoiced
        if ("Cancelled".equalsIgnoreCase(repair.getStatus())) {
            return null;
        }

        // Check whether invoice already exists
        Invoice existingInvoice =
                invoiceDAO.getInvoiceByRepairId(repairId);

        if (existingInvoice != null) {
            return null;
        }

        // Get allocated spare parts
        List<RepairPart> repairParts =
                repairPartDAO.getRepairPartsByRepairId(repairId);

        // Calculate parts total
        BigDecimal partsTotal = BigDecimal.ZERO;

        for (RepairPart part : repairParts) {

            if (part.getLineTotal() == null) {
                return null;
            }

            if (part.getLineTotal().compareTo(
                    BigDecimal.ZERO) < 0) {
                return null;
            }

            partsTotal = partsTotal.add(part.getLineTotal());
        }

        // Get service charge from repair
        BigDecimal serviceCharge = repair.getServiceCharge();

        if (!ValidationUtil.isValidAmount(serviceCharge)) {
            return null;
        }

        // Create invoice object
        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(
                "INV-" + System.currentTimeMillis()
        );

        invoice.setRepairId(repair.getRepairId());
        invoice.setCustomerId(repair.getCustomerId());

        invoice.setPartsTotal(partsTotal);
        invoice.setServiceCharge(serviceCharge);

        // Calculate grand total
        invoice.calculateGrandTotal();

        if (!ValidationUtil.isValidAmount(
                invoice.getGrandTotal())) {
            return null;
        }

        invoice.setStatus("Unpaid");

        // Save invoice
        boolean saved = invoiceDAO.addInvoice(invoice);

        if (saved) {
            return invoice;
        }

        return null;
    }


    // 2. GET ALL INVOICES
    public List<Invoice> getAllInvoices() {

        return invoiceDAO.getAllInvoices();
    }


    // 3. GET INVOICE BY ID
    public Invoice getInvoiceById(int invoiceId) {

        if (invoiceId <= 0) {
            return null;
        }

        return invoiceDAO.getInvoiceById(invoiceId);
    }


    // 4. GET INVOICE BY REPAIR ID
    public Invoice getInvoiceByRepairId(int repairId) {

        if (repairId <= 0) {
            return null;
        }

        return invoiceDAO.getInvoiceByRepairId(repairId);
    }


    // 5. SEARCH INVOICES
    public List<Invoice> searchInvoices(String keyword) {

        if (keyword == null) {
            keyword = "";
        }

        return invoiceDAO.searchInvoices(keyword.trim());
    }

}