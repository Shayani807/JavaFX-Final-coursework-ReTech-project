package com.retech.controller;

import com.retech.dao.CustomerDAO;
import com.retech.dao.RepairDAO;
import com.retech.model.Customer;
import com.retech.model.Repair;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardController {



    @FXML
    private Label totalCustomersLabel;

    @FXML
    private Label totalRepairsLabel;

    @FXML
    private Label pendingRepairsLabel;

    @FXML
    private Label completedRepairsLabel;




    @FXML
    private PieChart repairStatusChart;




    @FXML
    private TableView<RepairRow> recentRepairsTable;

    @FXML
    private TableColumn<RepairRow, String> repairRefColumn;

    @FXML
    private TableColumn<RepairRow, String> customerColumn;

    @FXML
    private TableColumn<RepairRow, String> deviceColumn;

    @FXML
    private TableColumn<RepairRow, String> brandColumn;

    @FXML
    private TableColumn<RepairRow, String> statusColumn;

    @FXML
    private TableColumn<RepairRow, String> dateColumn;




    private final CustomerDAO customerDAO = new CustomerDAO();

    private final RepairDAO repairDAO = new RepairDAO();




    @FXML
    public void initialize() {

        setupRecentRepairsTable();

        loadDashboardData();
    }




    private void loadDashboardData() {

        try {

            List<Customer> customers =
                    customerDAO.getAllCustomers();

            List<Repair> repairs =
                    repairDAO.getAllRepairs();

            if (customers == null) {
                customers = List.of();
            }

            if (repairs == null) {
                repairs = List.of();
            }

            totalCustomersLabel.setText(
                    String.valueOf(customers.size())
            );

            totalRepairsLabel.setText(
                    String.valueOf(repairs.size())
            );

            long pendingCount = repairs.stream()
                    .filter(r -> !isCompleted(r.getStatus()))
                    .filter(r -> !"Cancelled".equalsIgnoreCase(r.getStatus()))
                    .count();

            long completedCount = repairs.stream()
                    .filter(r -> isCompleted(r.getStatus()))
                    .count();

            pendingRepairsLabel.setText(
                    String.valueOf(pendingCount)
            );

            completedRepairsLabel.setText(
                    String.valueOf(completedCount)
            );

            loadRepairStatusChart(repairs);

            loadRecentRepairs(repairs, customers);

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Dashboard Error",
                    "Unable to load dashboard data:\n"
                            + e.getMessage()
            );
        }
    }




    private boolean isCompleted(String status) {

        return "Ready for Collection".equalsIgnoreCase(status)
                || "Collected".equalsIgnoreCase(status);
    }




    private void setupRecentRepairsTable() {

        repairRefColumn.setCellValueFactory(
                new PropertyValueFactory<>("repairRef")
        );

        customerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customer")
        );

        deviceColumn.setCellValueFactory(
                new PropertyValueFactory<>("device")
        );

        brandColumn.setCellValueFactory(
                new PropertyValueFactory<>("brand")
        );

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );

        statusColumn.setCellFactory(
                col -> new TableCell<RepairRow, String>() {

                    private final Label pill = new Label();

                    @Override
                    protected void updateItem(
                            String status,
                            boolean empty) {

                        super.updateItem(status, empty);

                        if (empty || status == null) {

                            setGraphic(null);

                            return;
                        }

                        pill.setText(status);

                        pill.getStyleClass().clear();

                        pill.getStyleClass().add("status-pill");

                        String s = status.toLowerCase();

                        if (s.contains("received")) {

                            pill.getStyleClass().add("status-received");

                        } else if (s.contains("diagnos")) {

                            pill.getStyleClass().add("status-diagnosing");

                        } else if (s.contains("progress")) {

                            pill.getStyleClass().add("status-inprogress");

                        } else if (s.contains("ready")) {

                            pill.getStyleClass().add("status-ready");

                        } else if (s.contains("collect")
                                || s.contains("complet")) {

                            pill.getStyleClass().add("status-completed");

                        } else {

                            pill.getStyleClass().add("status-diagnosing");
                        }

                        setGraphic(pill);

                        setAlignment(Pos.CENTER_LEFT);
                    }
                }
        );
    }




    private void loadRepairStatusChart(List<Repair> repairs) {

        repairStatusChart.getData().clear();

        Map<String, Integer> statusCounts = new LinkedHashMap<>();

        statusCounts.put("Received", 0);
        statusCounts.put("Diagnosing", 0);
        statusCounts.put("In Progress", 0);
        statusCounts.put("Ready for Collection", 0);
        statusCounts.put("Collected", 0);
        statusCounts.put("Cancelled", 0);

        for (Repair repair : repairs) {

            String status = repair.getStatus();

            if (status != null) {

                for (String key : statusCounts.keySet()) {

                    if (key.equalsIgnoreCase(status)) {

                        statusCounts.put(
                                key,
                                statusCounts.get(key) + 1
                        );

                        break;
                    }
                }
            }
        }

        Map<String, String> statusColors = new HashMap<>();

        statusColors.put("Received", "#3498DB");
        statusColors.put("Diagnosing", "#F39C12");
        statusColors.put("In Progress", "#9B59B6");
        statusColors.put("Ready for Collection", "#2ECC71");
        statusColors.put("Collected", "#16A085");
        statusColors.put("Cancelled", "#E74C3C");

        ObservableList<PieChart.Data> pieData =
                FXCollections.observableArrayList();

        for (Map.Entry<String, Integer> entry :
                statusCounts.entrySet()) {

            if (entry.getValue() > 0) {

                PieChart.Data data = new PieChart.Data(
                        entry.getKey() + " (" + entry.getValue() + ")",
                        entry.getValue()
                );

                String color = statusColors.get(entry.getKey());

                data.nodeProperty().addListener(
                        (observable, oldNode, newNode) -> {

                            if (newNode != null) {

                                newNode.setStyle(
                                        "-fx-pie-color: " + color + ";"
                                );
                            }
                        }
                );

                pieData.add(data);
            }
        }

        repairStatusChart.setData(pieData);

        repairStatusChart.setTitle(null);

        repairStatusChart.setLegendVisible(true);

        repairStatusChart.setLabelsVisible(false);

        repairStatusChart.setAnimated(true);

        repairStatusChart.setStartAngle(90);

        repairStatusChart.setClockwise(true);
    }




    private void loadRecentRepairs(
            List<Repair> repairs,
            List<Customer> customers) {

        ObservableList<RepairRow> tableData =
                FXCollections.observableArrayList();

        Map<Integer, String> customerNames = new HashMap<>();

        for (Customer customer : customers) {

            customerNames.put(
                    customer.getCustomerId(),
                    customer.getFullName()
            );
        }

        repairs.stream()
                .sorted((a, b) -> {

                    if (a.getReceivedDate() == null) {
                        return 1;
                    }

                    if (b.getReceivedDate() == null) {
                        return -1;
                    }

                    return b.getReceivedDate()
                            .compareTo(a.getReceivedDate());
                })
                .limit(10)
                .forEach(repair -> {

                    String customerName =
                            customerNames.getOrDefault(
                                    repair.getCustomerId(),
                                    "Unknown Customer"
                            );

                    String date =
                            repair.getReceivedDate() == null
                                    ? "-"
                                    : repair.getReceivedDate().toString();

                    tableData.add(
                            new RepairRow(
                                    repair.getRepairRef(),
                                    customerName,
                                    repair.getDeviceType(),
                                    repair.getBrand(),
                                    repair.getStatus(),
                                    date
                            )
                    );
                });

        recentRepairsTable.setItems(tableData);
    }




    @FXML
    private void handleRefresh() {

        loadDashboardData();
    }




    @FXML
    private void handleDashboard() {

        loadDashboardData();
    }




    @FXML
    private void handleCustomers() {

        openScreen(
                "/fxml/Customer.fxml",
                "ReTech - Customer Management"
        );
    }




    @FXML
    private void handleDeviceIntake() {

        openScreen(
                "/fxml/DeviceIntake.fxml",
                "ReTech - Device Intake"
        );
    }




    @FXML
    private void handleRepairManagement() {

        openScreen(
                "/fxml/RepairManagement.fxml",
                "ReTech - Repair Management"
        );
    }




    @FXML
    private void handleSpareParts() {

        openScreen(
                "/fxml/SpareParts.fxml",
                "ReTech - Spare Parts Management"
        );
    }




    @FXML
    private void handlePartsAllocation() {

        openScreen(
                "/fxml/RepairPartsAllocation.fxml",
                "ReTech - Repair Parts Allocation"
        );
    }



    @FXML
    private void handleInvoicePayment() {

        openScreen(
                "/fxml/InvoicePayment.fxml",
                "ReTech - Invoice & Payment"
        );
    }



    @FXML
    private void handleRepairHistory() {

        openScreen(
                "/fxml/RepairHistory.fxml",
                "ReTech - Repair History"
        );
    }



    @FXML
    private void handleReports() {

        openScreen(
                "/fxml/Reports.fxml",
                "ReTech - Reports"
        );
    }



    @FXML
    private void handleAddCustomer() {

        handleCustomers();
    }

    @FXML
    private void handleNewRepair() {

        handleDeviceIntake();
    }

    @FXML
    private void handleManageParts() {

        handleSpareParts();
    }

    @FXML
    private void handleCreateInvoice() {

        handleInvoicePayment();
    }




    private void openScreen(String path, String title) {

        try {

            var resource = getClass().getResource(path);

            if (resource == null) {

                throw new IOException(
                        "FXML file not found: " + path
                );
            }

            FXMLLoader loader = new FXMLLoader(resource);

            Parent root = loader.load();

            Stage stage = (Stage) totalCustomersLabel
                    .getScene()
                    .getWindow();

            Scene scene = new Scene(root, 1200, 750);

            stage.setScene(scene);

            stage.setTitle(title);

            stage.setWidth(1200);

            stage.setHeight(750);

            stage.centerOnScreen();

            stage.show();

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Navigation Error",
                    "Page open karanna බැහැ: "
                            + path
                            + "\n"
                            + e.getMessage()
            );
        }
    }



    @FXML
    private void handleLogout() {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Logout");

        alert.setHeaderText(
                "Are you sure you want to logout?"
        );

        alert.setContentText(
                "Do you want to return to the login page?"
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                openScreen(
                        "/fxml/Login.fxml",
                        "ReTech - Login"
                );
            }
        });
    }



    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }



    public static class RepairRow {

        private final SimpleStringProperty repairRef;
        private final SimpleStringProperty customer;
        private final SimpleStringProperty device;
        private final SimpleStringProperty brand;
        private final SimpleStringProperty status;
        private final SimpleStringProperty date;

        public RepairRow(
                String repairRef,
                String customer,
                String device,
                String brand,
                String status,
                String date) {

            this.repairRef =
                    new SimpleStringProperty(repairRef);

            this.customer =
                    new SimpleStringProperty(customer);

            this.device =
                    new SimpleStringProperty(device);

            this.brand =
                    new SimpleStringProperty(brand);

            this.status =
                    new SimpleStringProperty(status);

            this.date =
                    new SimpleStringProperty(date);
        }

        public String getRepairRef() {
            return repairRef.get();
        }

        public String getCustomer() {
            return customer.get();
        }

        public String getDevice() {
            return device.get();
        }

        public String getBrand() {
            return brand.get();
        }

        public String getStatus() {
            return status.get();
        }

        public String getDate() {
            return date.get();
        }
    }
}