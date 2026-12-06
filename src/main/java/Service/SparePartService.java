package com.retech.service;

import com.retech.dao.SparePartDAO;
import com.retech.model.SparePart;
import com.retech.util.ValidationUtil;

import java.util.List;

public class SparePartService {

    private final SparePartDAO sparePartDAO;

    public SparePartService() {
        this.sparePartDAO = new SparePartDAO();
    }

    // 1. ADD SPARE PART
    public boolean addSparePart(SparePart part) {

        if (part == null) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(part.getPartCode())) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(part.getPartName())) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(part.getCategory())) {
            return false;
        }

        if (!ValidationUtil.isValidAmount(part.getUnitPrice())) {
            return false;
        }

        if (part.getQuantity() < 0) {
            return false;
        }

        if (part.getReorderLevel() < 0) {
            return false;
        }

        if (part.getPartCode().length() > 30 ||
                part.getPartName().length() > 100 ||
                part.getCategory().length() > 50) {
            return false;
        }

        return sparePartDAO.addSparePart(part);
    }


    // 2. UPDATE SPARE PART
    public boolean updateSparePart(SparePart part) {

        if (part == null || part.getPartId() <= 0) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(part.getPartCode())) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(part.getPartName())) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(part.getCategory())) {
            return false;
        }

        if (!ValidationUtil.isValidAmount(part.getUnitPrice())) {
            return false;
        }

        if (part.getQuantity() < 0 ||
                part.getReorderLevel() < 0) {
            return false;
        }

        if (part.getPartCode().length() > 30 ||
                part.getPartName().length() > 100 ||
                part.getCategory().length() > 50) {
            return false;
        }

        return sparePartDAO.updateSparePart(part);
    }


    // 3. DELETE SPARE PART
    public boolean deleteSparePart(int partId) {

        if (partId <= 0) {
            return false;
        }

        // Database foreign key prevents deleting
        // a part already used in repair history.
        return sparePartDAO.deleteSparePart(partId);
    }


    // 4. RESTOCK SPARE PART
    public boolean restockPart(int partId, int quantity) {

        if (partId <= 0 || quantity <= 0) {
            return false;
        }

        return sparePartDAO.restockPart(partId, quantity);
    }


    // 5. GET ALL SPARE PARTS
    public List<SparePart> getAllSpareParts() {

        return sparePartDAO.getAllSpareParts();
    }


    // 6. SEARCH SPARE PARTS
    public List<SparePart> searchSpareParts(String keyword) {

        if (keyword == null) {
            keyword = "";
        }

        return sparePartDAO.searchSpareParts(keyword.trim());
    }


    // 7. GET LOW STOCK PARTS
    public List<SparePart> getLowStockParts() {

        return sparePartDAO.getLowStockParts();
    }


    // 8. GET AVAILABLE PARTS
    public List<SparePart> getAvailableParts() {

        return sparePartDAO.getAvailableParts();
    }
}