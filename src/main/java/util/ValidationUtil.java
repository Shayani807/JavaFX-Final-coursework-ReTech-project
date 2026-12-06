package com.retech.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class ValidationUtil {

    private ValidationUtil() {
    }

    // Check empty or null values
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // Validate email
    public static boolean isValidEmail(String email) {

        if (!isNotEmpty(email)) {
            return false;
        }

        String emailPattern =
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        return Pattern.matches(emailPattern, email.trim());
    }

    // Validate Sri Lankan phone number
    public static boolean isValidPhone(String phone) {

        if (!isNotEmpty(phone)) {
            return false;
        }

        String phonePattern = "^(\\+94|0)?[0-9]{9}$";

        return Pattern.matches(phonePattern, phone.trim());
    }

    // Validate quantity
    public static boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }

    // Validate non-negative amount
    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null
                && amount.compareTo(BigDecimal.ZERO) >= 0;
    }

    // Validate positive amount
    public static boolean isPositiveAmount(BigDecimal amount) {
        return amount != null
                && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    // Validate date range
    public static boolean isValidDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            return false;
        }

        return !endDate.isBefore(startDate);
    }

    // Validate repair status transition
    public static boolean isValidRepairStatusTransition(
            String currentStatus,
            String newStatus) {

        if (!isNotEmpty(currentStatus) || !isNotEmpty(newStatus)) {
            return false;
        }

        switch (currentStatus) {

            case "Received":
                return newStatus.equals("Diagnosing")
                        || newStatus.equals("Cancelled");

            case "Diagnosing":
                return newStatus.equals("In Progress")
                        || newStatus.equals("Cancelled");

            case "In Progress":
                return newStatus.equals("Ready for Collection")
                        || newStatus.equals("Cancelled");

            case "Ready for Collection":
                return newStatus.equals("Collected")
                        || newStatus.equals("Cancelled");

            default:
                return false;
        }
    }

    // Validate payment method
    public static boolean isValidPaymentMethod(String method) {

        return "Cash".equalsIgnoreCase(method)
                || "Card".equalsIgnoreCase(method);
    }

    // Validate full payment
    public static boolean isValidFullPayment(
            BigDecimal amountPaid,
            BigDecimal grandTotal,
            String paymentMethod) {

        if (amountPaid == null || grandTotal == null
                || amountPaid.compareTo(BigDecimal.ZERO) < 0
                || grandTotal.compareTo(BigDecimal.ZERO) < 0
                || !isValidPaymentMethod(paymentMethod)) {
            return false;
        }

        if ("Cash".equalsIgnoreCase(paymentMethod)) {
            return amountPaid.compareTo(grandTotal) >= 0;
        }

        return amountPaid.compareTo(grandTotal) == 0;
    }
}