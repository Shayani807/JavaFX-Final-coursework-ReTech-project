package com.retech.dao;

import com.retech.database.DBConnection;
import com.retech.model.Repair;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepairDAO {

    // 1. ADD NEW REPAIR
    public boolean addRepair(Repair repair) {

        String sql = "INSERT INTO repairs (" +
                "repair_ref, customer_id, device_type, brand, model, " +
                "serial_number, issue_description, diagnosis, " +
                "technician_notes, assigned_technician, received_date, " +
                "estimated_completion_date, service_charge, status" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, repair.getRepairRef());
            statement.setInt(2, repair.getCustomerId());
            statement.setString(3, repair.getDeviceType());
            statement.setString(4, repair.getBrand());
            statement.setString(5, repair.getModel());
            statement.setString(6, repair.getSerialNumber());
            statement.setString(7, repair.getIssueDescription());
            statement.setString(8, repair.getDiagnosis());
            statement.setString(9, repair.getTechnicianNotes());
            statement.setString(10, repair.getAssignedTechnician());

            statement.setDate(11, Date.valueOf(repair.getReceivedDate()));

            if (repair.getEstimatedCompletionDate() != null) {
                statement.setDate(12,
                        Date.valueOf(repair.getEstimatedCompletionDate()));
            } else {
                statement.setNull(12, Types.DATE);
            }

            statement.setBigDecimal(13, repair.getServiceCharge());
            statement.setString(14, "Received");

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add repair failed: " + e.getMessage());
            return false;
        }
    }

    // 2. UPDATE REPAIR DETAILS
    public boolean updateRepair(Repair repair) {

        String sql = "UPDATE repairs SET " +
                "customer_id = ?, device_type = ?, brand = ?, " +
                "model = ?, serial_number = ?, issue_description = ?, " +
                "diagnosis = ?, technician_notes = ?, " +
                "assigned_technician = ?, received_date = ?, " +
                "estimated_completion_date = ?, service_charge = ? " +
                "WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, repair.getCustomerId());
            statement.setString(2, repair.getDeviceType());
            statement.setString(3, repair.getBrand());
            statement.setString(4, repair.getModel());
            statement.setString(5, repair.getSerialNumber());
            statement.setString(6, repair.getIssueDescription());
            statement.setString(7, repair.getDiagnosis());
            statement.setString(8, repair.getTechnicianNotes());
            statement.setString(9, repair.getAssignedTechnician());

            statement.setDate(10, Date.valueOf(repair.getReceivedDate()));

            if (repair.getEstimatedCompletionDate() != null) {
                statement.setDate(11,
                        Date.valueOf(repair.getEstimatedCompletionDate()));
            } else {
                statement.setNull(11, Types.DATE);
            }

            statement.setBigDecimal(12, repair.getServiceCharge());
            statement.setInt(13, repair.getRepairId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update repair failed: " + e.getMessage());
            return false;
        }
    }

    // 3. UPDATE REPAIR STATUS
    public boolean updateRepairStatus(int repairId, String newStatus) {

        String sql = "UPDATE repairs SET status = ? WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setInt(2, repairId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update status failed: " + e.getMessage());
            return false;
        }
    }

    // 4. GET ALL REPAIRS
    public List<Repair> getAllRepairs() {

        List<Repair> repairList = new ArrayList<>();

        String sql = "SELECT * FROM repairs ORDER BY repair_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                repairList.add(mapResultSetToRepair(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Get repairs failed: " + e.getMessage());
        }

        return repairList;
    }

    // 5. GET REPAIR BY ID
    public Repair getRepairById(int repairId) {

        String sql = "SELECT * FROM repairs WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToRepair(resultSet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Get repair by ID failed: " + e.getMessage());
        }

        return null;
    }

    // 6. SEARCH REPAIRS
    public List<Repair> searchRepairs(String keyword) {

        List<Repair> repairList = new ArrayList<>();

        String sql = "SELECT * FROM repairs WHERE " +
                "repair_ref LIKE ? OR device_type LIKE ? " +
                "OR brand LIKE ? OR model LIKE ? " +
                "OR serial_number LIKE ? OR status LIKE ? " +
                "OR assigned_technician LIKE ? " +
                "ORDER BY repair_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String value = "%" + keyword + "%";

            for (int i = 1; i <= 7; i++) {
                statement.setString(i, value);
            }

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    repairList.add(mapResultSetToRepair(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Search repairs failed: " + e.getMessage());
        }

        return repairList;
    }

    // 7. GET REPAIRS BY STATUS
    public List<Repair> getRepairsByStatus(String status) {

        List<Repair> repairList = new ArrayList<>();

        String sql = "SELECT * FROM repairs " +
                "WHERE status = ? ORDER BY repair_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    repairList.add(mapResultSetToRepair(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Get repairs by status failed: " + e.getMessage());
        }

        return repairList;
    }

    // 8. MAP DATABASE RESULT
    private Repair mapResultSetToRepair(ResultSet rs) throws SQLException {

        Repair repair = new Repair();

        repair.setRepairId(rs.getInt("repair_id"));
        repair.setRepairRef(rs.getString("repair_ref"));
        repair.setCustomerId(rs.getInt("customer_id"));

        repair.setDeviceType(rs.getString("device_type"));
        repair.setBrand(rs.getString("brand"));
        repair.setModel(rs.getString("model"));
        repair.setSerialNumber(rs.getString("serial_number"));

        repair.setIssueDescription(rs.getString("issue_description"));
        repair.setDiagnosis(rs.getString("diagnosis"));
        repair.setTechnicianNotes(rs.getString("technician_notes"));
        repair.setAssignedTechnician(rs.getString("assigned_technician"));

        Date receivedDate = rs.getDate("received_date");

        if (receivedDate != null) {
            repair.setReceivedDate(receivedDate.toLocalDate());
        }

        Date completionDate = rs.getDate("estimated_completion_date");

        if (completionDate != null) {
            repair.setEstimatedCompletionDate(completionDate.toLocalDate());
        }

        repair.setServiceCharge(rs.getBigDecimal("service_charge"));
        repair.setStatus(rs.getString("status"));

        Timestamp created = rs.getTimestamp("created_at");

        if (created != null) {
            repair.setCreatedAt(created.toLocalDateTime());
        }

        Timestamp updated = rs.getTimestamp("updated_at");

        if (updated != null) {
            repair.setUpdatedAt(updated.toLocalDateTime());
        }

        return repair;
    }
}