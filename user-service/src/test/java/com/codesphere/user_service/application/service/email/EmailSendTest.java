package com.codesphere.user_service.application.service.email;

import com.codesphere.user_service.infrastructure.config.email.BrevoConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

/**
 * Simple test to verify Brevo email sending is working.
 * Run this as: java -jar user_service.jar --spring.main.web-application-type=none
 * Or use: ./gradlew bootRun --args='--test.email=true'
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.codesphere.user_service")
public class EmailSendTest {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(EmailSendTest.class);
        app.setWebApplicationType(org.springframework.boot.WebApplicationType.NONE);
        app.run(args);
    }

    @Component
    static class EmailTestRunner implements CommandLineRunner {

        @Autowired
        private BrevoEmailService brevoEmailService;

        @Autowired
        private BrevoConfig brevoConfig;

        @Override
        public void run(String... args) {
            System.out.println("\n=== Brevo Email Service Test ===\n");

            // Test 1: Verify configuration
            System.out.println("1. Testing Brevo Configuration...");
            if (brevoConfig == null) {
                System.err.println("   ✗ BrevoConfig is null!");
                return;
            }

            String apiKey = brevoConfig.getApiKey();
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("   ✗ API key is not configured!");
                return;
            }

            if (!apiKey.startsWith("xkeysib-")) {
                System.err.println("   ✗ API key format is incorrect! Should start with 'xkeysib-'");
                System.err.println("   Current key: " + maskKey(apiKey));
                return;
            }

            System.out.println("   ✓ API Key configured: " + maskKey(apiKey));
            System.out.println("   ✓ Sender Email: " + brevoConfig.getSenderEmail());
            System.out.println("   ✓ Sender Name: " + brevoConfig.getSenderName());

            // Test 2: Send test email
            System.out.println("\n2. Testing Email Sending...");
            if (brevoEmailService == null) {
                System.err.println("   ✗ BrevoEmailService is null!");
                return;
            }

            String testEmail = "dipeshc045@gmail.com";
            String subject = "Test Email - Brevo Integration Test - " + System.currentTimeMillis();
            String message = "Hello!\n\n" +
                    "This is a test email to verify that Brevo API integration is working correctly.\n\n" +
                    "If you receive this email, it means:\n" +
                    "✓ Brevo API key is valid\n" +
                    "✓ Email service is configured correctly\n" +
                    "✓ Email sending is working\n\n" +
                    "Timestamp: " + java.time.LocalDateTime.now() + "\n\n" +
                    "Best regards,\nCodesphere Team";

            try {
                System.out.println("   Sending test email to: " + testEmail);
                brevoEmailService.sendEmail(testEmail, subject, message);
                System.out.println("   ✓ Email sent successfully!");
                System.out.println("   ✓ Please check your inbox at: " + testEmail);
                System.out.println("\n=== Test Completed Successfully ===\n");
            } catch (Exception e) {
                System.err.println("   ✗ Failed to send email!");
                System.err.println("   Error: " + e.getMessage());
                if (e.getCause() != null) {
                    System.err.println("   Cause: " + e.getCause().getMessage());
                }
                e.printStackTrace();
                System.out.println("\n=== Test Failed ===\n");
            }
        }

        private String maskKey(String key) {
            if (key == null || key.length() < 10) return "***";
            return key.substring(0, 8) + "..." + key.substring(key.length() - 8);
        }
    }
}

