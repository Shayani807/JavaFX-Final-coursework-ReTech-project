package com.retech.service;

import com.retech.dao.CustomerDAO;
import com.retech.model.Customer;
import com.retech.util.ValidationUtil;

import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        customerDAO = new CustomerDAO();
    }

    // Add customer
    public boolean addCustomer(Customer customer) {

        if (customer == null) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(customer.getCustomerRef())
                || !ValidationUtil.isNotEmpty(customer.getFullName())
                || !ValidationUtil.isNotEmpty(customer.getPhone())) {
            return false;
        }

        if (!ValidationUtil.isValidPhone(customer.getPhone())) {
            return false;
        }

        if (ValidationUtil.isNotEmpty(customer.getEmail())
                && !ValidationUtil.isValidEmail(customer.getEmail())) {
            return false;
        }

        if (customer.getCustomerRef().length() > 20
                || customer.getFullName().length() > 100
                || customer.getPhone().length() > 20) {
            return false;
        }

        return customerDAO.addCustomer(customer);
    }

    // Update customer
    public boolean updateCustomer(Customer customer) {

        if (customer == null || customer.getCustomerId() <= 0) {
            return false;
        }

        if (!ValidationUtil.isNotEmpty(customer.getFullName())
                || !ValidationUtil.isNotEmpty(customer.getPhone())) {
            return false;
        }

        if (!ValidationUtil.isValidPhone(customer.getPhone())) {
            return false;
        }

        if (ValidationUtil.isNotEmpty(customer.getEmail())
                && !ValidationUtil.isValidEmail(customer.getEmail())) {
            return false;
        }

        if (customer.getFullName().length() > 100
                || customer.getPhone().length() > 20) {
            return false;
        }

        return customerDAO.updateCustomer(customer);
    }

    // Delete customer
    public boolean deleteCustomer(int customerId) {

        if (customerId <= 0) {
            return false;
        }

        // Database foreign key prevents deleting
        // customers linked to repair records.
        return customerDAO.deleteCustomer(customerId);
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    // Search customers
    public List<Customer> searchCustomers(String keyword) {

        if (!ValidationUtil.isNotEmpty(keyword)) {
            return getAllCustomers();
        }

        return customerDAO.searchCustomers(keyword.trim());
    }
}