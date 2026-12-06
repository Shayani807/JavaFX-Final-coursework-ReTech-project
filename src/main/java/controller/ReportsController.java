package com.retech.controller;

import com.retech.database.DBConnection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReportsController {

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private Label totalRepairsLabel;

    @FXML
    private Label completedRepairsLabel;

    @FXML
    private Label totalRevenueLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private PieChart repairStatusChart;

    @FXML
    private TableView<LowStockRow> lowStockTable;

    @FXML
    private TableColumn<LowStockRow, String> partCodeColumn;

    @FXML
    private TableColumn<LowStockRow, String> partNameColumn;

    @FXML
    private TableColumn<LowStockRow, Integer> quantityColumn;

    @FXML
    private TableColumn<LowStockRow, Integer> reorderLevelColumn;

    @FXML
    private Label messageLabel;

    @FXML
    public void initialize() {

        setupLowStockTable();

        loadReports();
    }

    // LOW STOCK TABLE
    private void setupLowStockTable() {

        partCodeColumn.setCellValueFactory(
                new PropertyValueFactory<>("partCode")
        );

        partNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("partName")
        );

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        reorderLevelColumn.setCellValueFactory(
                new PropertyValueFactory<>("reorderLevel")
        );
    }

    // LOAD ALL REPORT DATA
    private void loadReports() {

        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {

            showMessage("From Date cannot be after To Date.");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            loadRepairSummary(connection, fromDate, toDate);

            loadRevenue(connection, fromDate, toDate);

            loadRepairStatusChart(connection, fromDate, toDate);

            loadLowStockParts(connection);

            messageLabel.setText("Reports loaded successfully.");

        } catch (SQLException e) {

            showMessage("Database Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // TOTAL AND COMPLETED REPAIRS
    private void loadRepairSummary(
            Connection connection,
            LocalDate fromDate,
            LocalDate toDate
    ) throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS total_repairs, " +
                        "SUM(CASE WHEN status IN " +
                        "('Ready for Collection', 'Collected') " +
                        "THEN 1 ELSE 0 END) AS completed_repairs " +
                        "FROM repairs WHERE 1=1"
        );

        addDateConditions(sql, "received_date", fromDate, toDate);

        try (PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            setDateParameters(statement, fromDate, toDate);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    totalRepairsLabel.setText(
                            String.valueOf(result.getInt("total_repairs"))
                    );

                    completedRepairsLabel.setText(
                            String.valueOf(
                                    result.getInt("completed_repairs")
                            )
                    );
                }
            }
        }
    }

    // TOTAL REVENUE
    private void loadRevenue(
            Connection connection,
            LocalDate fromDate,
            LocalDate toDate
    ) throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(amount_paid), 0) AS total_revenue " +
                        "FROM payments WHERE 1=1"
        );

        addDateConditions(sql, "payment_date", fromDate, toDate);

        try (PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            setDateParameters(statement, fromDate, toDate);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    BigDecimal revenue =
                            result.getBigDecimal("total_revenue");

                    totalRevenueLabel.setText(
                            "Rs. " + String.format("%,.2f", revenue)
                    );
                }
            }
        }
    }

    // REPAIR STATUS PIE CHART - BIG & BEAUTIFUL
    private void loadRepairStatusChart(
            Connection connection,
            LocalDate fromDate,
            LocalDate toDate
    ) throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT status, COUNT(*) AS repair_count " +
                        "FROM repairs WHERE 1=1"
        );

        addDateConditions(sql, "received_date", fromDate, toDate);

        sql.append(" GROUP BY status");

        ObservableList<PieChart.Data> chartData =
                FXCollections.observableArrayList();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            setDateParameters(statement, fromDate, toDate);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String status = result.getString("status");

                    int count = result.getInt("repair_count");

                    chartData.add(
                            new PieChart.Data(status + " (" + count + ")", count)
                    );
                }
            }
        }

        repairStatusChart.setData(chartData);
        repairStatusChart.setLabelsVisible(true);
        repairStatusChart.setLegendVisible(true);
    }

    // LOW STOCK SPARE PARTS
    private void loadLowStockParts(
            Connection connection
    ) throws SQLException {

        String sql =
                "SELECT part_code, part_name, quantity, reorder_level " +
                        "FROM spare_parts " +
                        "WHERE quantity <= reorder_level " +
                        "ORDER BY quantity ASC";

        ObservableList<LowStockRow> parts =
                FXCollections.observableArrayList();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                parts.add(new LowStockRow(
                        result.getString("part_code"),
                        result.getString("part_name"),
                        result.getInt("quantity"),
                        result.getInt("reorder_level")
                ));
            }
        }

        lowStockTable.setItems(parts);

        lowStockLabel.setText(String.valueOf(parts.size()));
    }

    // ADD DATE CONDITIONS TO SQL
    private void addDateConditions(
            StringBuilder sql,
            String column,
            LocalDate fromDate,
            LocalDate toDate
    ) {

        if (fromDate != null) {
            sql.append(" AND DATE(")
                    .append(column)
                    .append(") >= ?");
        }

        if (toDate != null) {
            sql.append(" AND DATE(")
                    .append(column)
                    .append(") <= ?");
        }
    }

    // SET DATE PARAMETERS
    private void setDateParameters(
            PreparedStatement statement,
            LocalDate fromDate,
            LocalDate toDate
    ) throws SQLException {

        int index = 1;

        if (fromDate != null) {
            statement.setDate(index++, Date.valueOf(fromDate));
        }

        if (toDate != null) {
            statement.setDate(index, Date.valueOf(toDate));
        }
    }

    // APPLY DATE FILTER
    @FXML
    private void handleApplyFilter() {

        loadReports();
    }

    // RESET DATE FILTER
    @FXML
    private void handleResetFilter() {

        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);

        loadReports();
    }

    // REFRESH REPORTS
    @FXML
    private void handleRefresh() {

        loadReports();
    }

    // NAVIGATION
    @FXML
    private void handleDashboard() {
        openScreen("/fxml/Dashboard.fxml", "ReTech Dashboard");
    }

    @FXML
    private void handleCustomers() {
        openScreen("/fxml/Customer.fxml", "Customer Management");
    }

    @FXML
    private void handleDeviceIntake() {
        openScreen("/fxml/DeviceIntake.fxml", "Device Intake");
    }

    @FXML
    private void handleRepairManagement() {
        openScreen("/fxml/RepairManagement.fxml", "Repair Management");
    }

    @FXML
    private void handleSpareParts() {
        openScreen("/fxml/SpareParts.fxml", "Spare Parts");
    }

    @FXML
    private void handlePartsAllocation() {
        openScreen("/fxml/RepairPartsAllocation.fxml", "Parts Allocation");
    }

    @FXML
    private void handleInvoicePayment() {
        openScreen("/fxml/InvoicePayment.fxml", "Invoice & Payment");
    }

    @FXML
    private void handleRepairHistory() {
        openScreen("/fxml/RepairHistory.fxml", "Repair History");
    }

    @FXML
    private void handleReports() {
        loadReports();
    }

    @FXML
    private void handleLogout() {
        openScreen("/fxml/Login.fxml", "ReTech Login");
    }

    // OPEN OTHER SCREENS
    private void openScreen(String path, String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent root = loader.load();

            Stage stage = (Stage) totalRepairsLabel
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root, 1200, 750));

            stage.setTitle(title);

            stage.show();

        } catch (IOException | NullPointerException e) {

            showAlert("Navigation Error", e.getMessage());
            e.printStackTrace();
        }
    }

    private void showMessage(String message) {

        messageLabel.setText(message);
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // LOW STOCK TABLE MODEL
    public static class LowStockRow {

        private final String partCode;
        private final String partName;
        private final int quantity;
        private final int reorderLevel;

        public LowStockRow(
                String partCode,
                String partName,
                int quantity,
                int reorderLevel
        ) {

            this.partCode = partCode;
            this.partName = partName;
            this.quantity = quantity;
            this.reorderLevel = reorderLevel;
        }

        public String getPartCode() {
            return partCode;
        }

        public String getPartName() {
            return partName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public Integer getReorderLevel() {
            return reorderLevel;
        }
    }
}