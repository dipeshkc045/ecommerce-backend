package com.codesphere.user_service.application.service.email;


import com.codesphere.user_service.infrastructure.config.email.BrevoConfig;
import com.codesphere.user_service.shared.exception.EmailServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import sendinblue.ApiException;
import sibApi.TransactionalEmailsApi;
import sibModel.*;

import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class BrevoEmailService {

    private final BrevoConfig brevoConfig;

    /**
     * Send a plain text email using Brevo API
     */
    public void sendEmail(String to, String subject, String body) {
        try {
            TransactionalEmailsApi apiInstance = new TransactionalEmailsApi();
            apiInstance.setApiClient(brevoConfig.getApiClient());

            // Create sender
            SendSmtpEmailSender sender = new SendSmtpEmailSender();
            sender.setEmail(brevoConfig.getSenderEmail());
            sender.setName(brevoConfig.getSenderName());

            // Create recipient
            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
            recipient.setEmail(to);

            // Create email
            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
            sendSmtpEmail.setSender(sender);
            sendSmtpEmail.setTo(Collections.singletonList(recipient));
            sendSmtpEmail.setSubject(subject);
            sendSmtpEmail.setTextContent(body);

            // Send email
            CreateSmtpEmail response = apiInstance.sendTransacEmail(sendSmtpEmail);
            log.info("Email sent successfully to {}. Message ID: {}", to, response.getMessageId());

        } catch (ApiException e) {
            log.error("Failed to send email to {}. Status code: {}, Response: {}", 
                      to, e.getCode(), e.getResponseBody());
            
            // Provide more helpful error messages
            if (e.getCode() == 401) {
                log.error("Brevo API authentication failed. Please check your API key in application.yaml");
                throw new EmailServiceException(
                    "Brevo API authentication failed. Please verify your API key is correct and has proper permissions.",
                    HttpStatus.UNAUTHORIZED
                );
            } else if (e.getCode() == 400) {
                log.error("Invalid request to Brevo API. Check email format and content.");
                throw new EmailServiceException(
                    "Invalid email request: " + e.getMessage(),
                    HttpStatus.BAD_REQUEST
                );
            } else if (e.getCode() >= 500) {
                throw new EmailServiceException(
                    "Brevo email service is temporarily unavailable. Please try again later.",
                    HttpStatus.SERVICE_UNAVAILABLE,
                    e
                );
            }
            
            throw new EmailServiceException("Failed to send email: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            log.error("Unexpected error sending email to {}. Error: {}", to, e.getMessage());
            throw new EmailServiceException("Failed to send email: " + e.getMessage(), e);
        }
    }

    /**
     * Send an HTML email using Brevo API
     */
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            TransactionalEmailsApi apiInstance = new TransactionalEmailsApi();
            apiInstance.setApiClient(brevoConfig.getApiClient());

            // Create sender
            SendSmtpEmailSender sender = new SendSmtpEmailSender();
            sender.setEmail(brevoConfig.getSenderEmail());
            sender.setName(brevoConfig.getSenderName());

            // Create recipient
            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
            recipient.setEmail(to);

            // Create email
            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
            sendSmtpEmail.setSender(sender);
            sendSmtpEmail.setTo(Collections.singletonList(recipient));
            sendSmtpEmail.setSubject(subject);
            sendSmtpEmail.setHtmlContent(htmlContent);

            // Send email
            CreateSmtpEmail response = apiInstance.sendTransacEmail(sendSmtpEmail);
            log.info("HTML email sent successfully to {}. Message ID: {}", to, response.getMessageId());

        } catch (ApiException e) {
            log.error("Failed to send HTML email to {}. Status code: {}, Response: {}", 
                      to, e.getCode(), e.getResponseBody());
            
            // Provide more helpful error messages
            if (e.getCode() == 401) {
                log.error("Brevo API authentication failed. Please check your API key in application.yaml");
                throw new EmailServiceException(
                    "Brevo API authentication failed. Please verify your API key is correct and has proper permissions.",
                    HttpStatus.UNAUTHORIZED
                );
            } else if (e.getCode() == 400) {
                log.error("Invalid request to Brevo API. Check email format and content.");
                throw new EmailServiceException(
                    "Invalid email request: " + e.getMessage(),
                    HttpStatus.BAD_REQUEST
                );
            } else if (e.getCode() >= 500) {
                throw new EmailServiceException(
                    "Brevo email service is temporarily unavailable. Please try again later.",
                    HttpStatus.SERVICE_UNAVAILABLE,
                    e
                );
            }
            
            throw new EmailServiceException("Failed to send email: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            log.error("Unexpected error sending HTML email to {}. Error: {}", to, e.getMessage());
            throw new EmailServiceException("Failed to send email: " + e.getMessage(), e);
        }
    }

    /**
     * Send email with both HTML and plain text fallback
     */
    public void sendEmailWithFallback(String to, String subject, String htmlContent, String textContent) {
        try {
            TransactionalEmailsApi apiInstance = new TransactionalEmailsApi();
            apiInstance.setApiClient(brevoConfig.getApiClient());

            // Create sender
            SendSmtpEmailSender sender = new SendSmtpEmailSender();
            sender.setEmail(brevoConfig.getSenderEmail());
            sender.setName(brevoConfig.getSenderName());

            // Create recipient
            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
            recipient.setEmail(to);

            // Create email
            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
            sendSmtpEmail.setSender(sender);
            sendSmtpEmail.setTo(Collections.singletonList(recipient));
            sendSmtpEmail.setSubject(subject);
            sendSmtpEmail.setHtmlContent(htmlContent);
            sendSmtpEmail.setTextContent(textContent);

            // Send email
            CreateSmtpEmail response = apiInstance.sendTransacEmail(sendSmtpEmail);
            log.info("Email with fallback sent successfully to {}. Message ID: {}", to, response.getMessageId());

        } catch (ApiException e) {
            log.error("Failed to send email with fallback to {}. Status code: {}, Response: {}", 
                      to, e.getCode(), e.getResponseBody());
            
            // Provide more helpful error messages
            if (e.getCode() == 401) {
                log.error("Brevo API authentication failed. Please check your API key in application.yaml");
                throw new EmailServiceException(
                    "Brevo API authentication failed. Please verify your API key is correct and has proper permissions.",
                    HttpStatus.UNAUTHORIZED
                );
            } else if (e.getCode() == 400) {
                log.error("Invalid request to Brevo API. Check email format and content.");
                throw new EmailServiceException(
                    "Invalid email request: " + e.getMessage(),
                    HttpStatus.BAD_REQUEST
                );
            } else if (e.getCode() >= 500) {
                throw new EmailServiceException(
                    "Brevo email service is temporarily unavailable. Please try again later.",
                    HttpStatus.SERVICE_UNAVAILABLE,
                    e
                );
            }
            
            throw new EmailServiceException("Failed to send email: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            log.error("Unexpected error sending email with fallback to {}. Error: {}", to, e.getMessage());
            throw new EmailServiceException("Failed to send email: " + e.getMessage(), e);
        }
    }
}