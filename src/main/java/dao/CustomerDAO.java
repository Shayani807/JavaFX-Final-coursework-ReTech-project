package com.retech.dao;

import com.retech.database.DBConnection;
import com.retech.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // 1. ADD CUSTOMER
    public boolean addCustomer(Customer customer) {

        String sql = "INSERT INTO customers " +
                "(customer_ref, full_name, email, phone, address) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerRef());
            statement.setString(2, customer.getFullName());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getPhone());
            statement.setString(5, customer.getAddress());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add customer failed: " + e.getMessage());
            return false;
        }
    }

    // 2. UPDATE CUSTOMER
    public boolean updateCustomer(Customer customer) {

        String sql = "UPDATE customers SET " +
                "full_name = ?, email = ?, phone = ?, address = ? " +
                "WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getAddress());
            statement.setInt(5, customer.getCustomerId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update customer failed: " + e.getMessage());
            return false;
        }
    }

    // 3. DELETE CUSTOMER
    public boolean deleteCustomer(int customerId) {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete customer failed: " + e.getMessage());
            return false;
        }
    }

    // 4. GET ALL CUSTOMERS
    public List<Customer> getAllCustomers() {

        List<Customer> customerList = new ArrayList<>();

        String sql = "SELECT * FROM customers ORDER BY customer_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                customerList.add(mapResultSetToCustomer(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Get customers failed: " + e.getMessage());
        }

        return customerList;
    }

    // 5. SEARCH BY CUSTOMER ID, REFERENCE, NAME, EMAIL OR PHONE
    public List<Customer> searchCustomers(String keyword) {

        List<Customer> customerList = new ArrayList<>();

        String sql = "SELECT * FROM customers " +
                "WHERE CAST(customer_id AS CHAR) LIKE ? " +
                "OR customer_ref LIKE ? " +
                "OR full_name LIKE ? " +
                "OR email LIKE ? " +
                "OR phone LIKE ? " +
                "ORDER BY customer_id DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String searchValue = "%" + keyword.trim() + "%";

            for (int i = 1; i <= 5; i++) {
                statement.setString(i, searchValue);
            }

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    customerList.add(mapResultSetToCustomer(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Search customers failed: " + e.getMessage());
        }

        return customerList;
    }

    // 6. CHECK CUSTOMER REFERENCE
    public boolean customerReferenceExists(String customerRef) {

        String sql = "SELECT customer_id FROM customers " +
                "WHERE customer_ref = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customerRef);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            System.out.println("Check customer reference failed: " + e.getMessage());
            return false;
        }
    }

    // 7. GET CUSTOMER BY ID
    public Customer getCustomerById(int customerId) {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToCustomer(resultSet);
                }
            }

        } catch (SQLException e) {
            System.out.println("Get customer failed: " + e.getMessage());
        }

        return null;
    }

    // 8. MAP RESULT SET
    private Customer mapResultSetToCustomer(ResultSet resultSet)
            throws SQLException {

        Customer customer = new Customer();

        customer.setCustomerId(resultSet.getInt("customer_id"));
        customer.setCustomerRef(resultSet.getString("customer_ref"));
        customer.setFullName(resultSet.getString("full_name"));
        customer.setEmail(resultSet.getString("email"));
        customer.setPhone(resultSet.getString("phone"));
        customer.setAddress(resultSet.getString("address"));

        Timestamp created = resultSet.getTimestamp("created_at");

        if (created != null) {
            customer.setCreatedAt(created.toLocalDateTime());
        }

        Timestamp updated = resultSet.getTimestamp("updated_at");

        if (updated != null) {
            customer.setUpdatedAt(updated.toLocalDateTime());
        }

        return customer;
    }
}