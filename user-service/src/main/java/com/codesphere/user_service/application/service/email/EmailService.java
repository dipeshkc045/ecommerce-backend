package com.codesphere.user_service.application.service.email;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
// Disabled by default since we're using Brevo API directly
// Only enable if you need Spring Mail functionality by setting app.mail.use-spring-mail=true
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "app.mail.use-spring-mail",
    havingValue = "true",
    matchIfMissing = false
)
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            log.info("Email sent successfully to {}", to);

        } catch (RuntimeException e) {
            log.error("Failed to send email to {}. Error: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send email");
        }
    }
}
