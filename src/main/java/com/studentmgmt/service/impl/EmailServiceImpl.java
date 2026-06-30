package com.studentmgmt.service.impl;

import com.studentmgmt.config.ApplicationProperties;
import com.studentmgmt.entity.User;
import com.studentmgmt.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final ApplicationProperties applicationProperties;

    @Async
    @Override
    public void sendVerificationEmail(User user, String token) {
        String verifyUrl = applicationProperties.getBackendUrl() + "/api/v1/auth/verify-email?token=" + token;
        String subject = "Verify Your Email - Student Management System";
        String body = buildEmailBody(
                "Email Verification",
                "Hi " + user.getFirstName() + ",",
                "Please click the button below to verify your email address. This link expires in 48 hours.",
                verifyUrl,
                "Verify Email"
        );
        sendHtmlEmail(user.getEmail(), subject, body);
    }

    @Async
    @Override
    public void sendPasswordResetEmail(User user, String token) {
        String resetUrl = applicationProperties.getFrontendUrl() + "/reset-password?token=" + token;
        String subject = "Reset Your Password - Student Management System";
        String body = buildEmailBody(
                "Password Reset Request",
                "Hi " + user.getFirstName() + ",",
                "You requested to reset your password. Click the button below. This link expires in 24 hours. If you didn't request this, please ignore this email.",
                resetUrl,
                "Reset Password"
        );
        sendHtmlEmail(user.getEmail(), subject, body);
    }

    @Async
    @Override
    public void sendWelcomeEmail(User user) {
        String subject = "Welcome to Student Management System";
        String body = buildEmailBody(
                "Welcome!",
                "Hi " + user.getFirstName() + ",",
                "Welcome to Student Management System. Your account has been successfully created. You can now log in and access the system.",
                applicationProperties.getFrontendUrl() + "/login",
                "Login Now"
        );
        sendHtmlEmail(user.getEmail(), subject, body);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    private String buildEmailBody(String title, String greeting, String body, String actionUrl, String actionText) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px; }
                        .container { max-width: 600px; margin: 0 auto; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
                        .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; text-align: center; }
                        .header h1 { color: white; margin: 0; font-size: 24px; }
                        .content { padding: 40px 30px; }
                        .btn { display: inline-block; background: #667eea; color: white; padding: 12px 30px; border-radius: 5px; text-decoration: none; margin: 20px 0; font-weight: bold; }
                        .footer { background: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; color: #666; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header"><h1>%s</h1></div>
                        <div class="content">
                            <p>%s</p>
                            <p>%s</p>
                            <a href="%s" class="btn">%s</a>
                            <p>If the button doesn't work, copy and paste this URL: <a href="%s">%s</a></p>
                        </div>
                        <div class="footer"><p>&copy; 2024 Student Management System. All rights reserved.</p></div>
                    </div>
                </body>
                </html>
                """.formatted(title, greeting, body, actionUrl, actionText, actionUrl, actionUrl);
    }
}
