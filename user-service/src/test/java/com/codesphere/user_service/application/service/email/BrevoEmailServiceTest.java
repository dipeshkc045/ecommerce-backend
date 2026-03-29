package com.codesphere.user_service.application.service.email;

import com.codesphere.user_service.infrastructure.config.email.BrevoConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for BrevoEmailService.
 * This test verifies that the Brevo API integration is working correctly.
 * 
 * Note: This test requires a valid Brevo API key in application.yaml
 * and will actually send an email, so use a test email address.
 */
@SpringBootTest
@ActiveProfiles("test")
public class BrevoEmailServiceTest {

    @Autowired(required = false)
    private BrevoEmailService brevoEmailService;

    @Autowired(required = false)
    private BrevoConfig brevoConfig;

    @Test
    public void testBrevoConfigLoaded() {
        assertNotNull(brevoConfig, "BrevoConfig should be loaded");
        assertNotNull(brevoConfig.getApiKey(), "Brevo API key should be configured");
        assertNotNull(brevoConfig.getSenderEmail(), "Brevo sender email should be configured");
        assertNotNull(brevoConfig.getSenderName(), "Brevo sender name should be configured");
        
        // Verify API key format (should start with xkeysib-)
        assertTrue(
            brevoConfig.getApiKey().startsWith("xkeysib-"),
            "API key should start with 'xkeysib-' format"
        );
        
        System.out.println("✓ Brevo configuration loaded successfully");
        System.out.println("  - API Key: " + maskApiKey(brevoConfig.getApiKey()));
        System.out.println("  - Sender Email: " + brevoConfig.getSenderEmail());
        System.out.println("  - Sender Name: " + brevoConfig.getSenderName());
    }

    @Test
    public void testBrevoEmailServiceAvailable() {
        assertNotNull(brevoEmailService, "BrevoEmailService should be available");
        System.out.println("✓ BrevoEmailService is available");
    }

    @Test
    public void testSendSimpleEmail() {
        if (brevoEmailService == null) {
            System.out.println("⚠ BrevoEmailService not available, skipping email send test");
            return;
        }

        // Use a test email - replace with your test email address
        String testEmail = "dipeshc045@gmail.com";
        String subject = "Test Email from Codesphere - " + System.currentTimeMillis();
        String message = "This is a test email to verify Brevo API integration is working correctly.\n\n" +
                        "Timestamp: " + java.time.LocalDateTime.now() + "\n" +
                        "This is an automated test from the ecommerce user service.";

        try {
            brevoEmailService.sendEmail(testEmail, subject, message);
            System.out.println("✓ Test email sent successfully to: " + testEmail);
            System.out.println("  Please check your inbox to confirm receipt.");
        } catch (Exception e) {
            System.err.println("✗ Failed to send test email: " + e.getMessage());
            e.printStackTrace();
            fail("Email sending failed: " + e.getMessage());
        }
    }

    @Test
    public void testSendHtmlEmail() {
        if (brevoEmailService == null) {
            System.out.println("⚠ BrevoEmailService not available, skipping HTML email send test");
            return;
        }

        String testEmail = "dipeshc045@gmail.com";
        String subject = "Test HTML Email from Codesphere - " + System.currentTimeMillis();
        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Test Email</title>
            </head>
            <body style="font-family: Arial, sans-serif; padding: 20px;">
                <h1 style="color: #2c3e50;">Test HTML Email</h1>
                <p>This is a test HTML email to verify Brevo API integration is working correctly.</p>
                <p><strong>Timestamp:</strong> %s</p>
                <p style="color: #7f8c8d; font-size: 12px;">This is an automated test from the ecommerce user service.</p>
            </body>
            </html>
            """.formatted(java.time.LocalDateTime.now());

        try {
            brevoEmailService.sendHtmlEmail(testEmail, subject, htmlContent);
            System.out.println("✓ Test HTML email sent successfully to: " + testEmail);
            System.out.println("  Please check your inbox to confirm receipt.");
        } catch (Exception e) {
            System.err.println("✗ Failed to send test HTML email: " + e.getMessage());
            e.printStackTrace();
            fail("HTML email sending failed: " + e.getMessage());
        }
    }

    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() < 10) {
            return "***";
        }
        return apiKey.substring(0, 4) + "..." + apiKey.substring(apiKey.length() - 4);
    }
}

