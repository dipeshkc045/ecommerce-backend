package com.codesphere.notification_service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    public void sendWelcomeEmail(String email, String userId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Welcome to E-commerce Platform!");
            message.setText(String.format(
                "Welcome! Your account has been created successfully.\n\n" +
                "User ID: %s\n\n" +
                "Thank you for joining us!", userId));

            mailSender.send(message);
            log.info("Welcome email sent to: {}", email);
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", email, e);
        }
    }

    public void sendOrderConfirmationEmail(String email, String orderNumber, String totalAmount) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Order Confirmation - " + orderNumber);
            message.setText(String.format(
                "Your order has been placed successfully!\n\n" +
                "Order Number: %s\n" +
                "Total Amount: %s\n\n" +
                "Thank you for your purchase!", orderNumber, totalAmount));

            mailSender.send(message);
            log.info("Order confirmation email sent to: {} for order: {}", email, orderNumber);
        } catch (Exception e) {
            log.error("Failed to send order confirmation email to: {} for order: {}", email, orderNumber, e);
        }
    }

    public void sendLowStockAlert(String productId, int currentStock) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("admin@ecommerce.com"); // Admin email
            message.setSubject("Low Stock Alert");
            message.setText(String.format(
                "Low stock alert!\n\n" +
                "Product ID: %s\n" +
                "Current Stock: %d\n\n" +
                "Please restock soon.", productId, currentStock));

            mailSender.send(message);
            log.info("Low stock alert sent for product: {}", productId);
        } catch (Exception e) {
            log.error("Failed to send low stock alert for product: {}", productId, e);
        }
    }

    public void sendRestockNotification(String productId, int newStock) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("subscribers@ecommerce.com"); // Subscribers list
            message.setSubject("Product Restocked!");
            message.setText(String.format(
                "Good news! Product has been restocked.\n\n" +
                "Product ID: %s\n" +
                "New Stock Level: %d\n\n" +
                "Available for purchase now!", productId, newStock));

            mailSender.send(message);
            log.info("Restock notification sent for product: {}", productId);
        } catch (Exception e) {
            log.error("Failed to send restock notification for product: {}", productId, e);
        }
    }
}