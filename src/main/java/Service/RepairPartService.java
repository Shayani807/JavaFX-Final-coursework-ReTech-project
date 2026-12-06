package com.retech.service;

import com.retech.dao.RepairPartDAO;
import com.retech.model.RepairPart;
import com.retech.util.ValidationUtil;

import java.util.List;

public class RepairPartService {

    private final RepairPartDAO repairPartDAO;

    public RepairPartService() {
        repairPartDAO = new RepairPartDAO();
    }

    // 1. ALLOCATE SPARE PART TO REPAIR
    public boolean addRepairPart(RepairPart repairPart) {

        if (repairPart == null) {
            return false;
        }

        if (repairPart.getRepairId() <= 0 ||
                repairPart.getPartId() <= 0) {
            return false;
        }

        if (!ValidationUtil.isValidQuantity(
                repairPart.getQuantity())) {
            return false;
        }

        // DAO gets the actual unit price from database
        repairPart.calculateLineTotal();

        return repairPartDAO.addRepairPart(repairPart);
    }


    // 2. GET REPAIR PARTS BY REPAIR ID
    public List<RepairPart> getRepairPartsByRepairId(
            int repairId) {

        if (repairId <= 0) {
            return List.of();
        }

        return repairPartDAO.getRepairPartsByRepairId(repairId);
    }


    // 3. REMOVE REPAIR PART ALLOCATION
    public boolean removeRepairPart(int repairPartId) {

        if (repairPartId <= 0) {
            return false;
        }

        return repairPartDAO.removeRepairPart(repairPartId);
    }
}