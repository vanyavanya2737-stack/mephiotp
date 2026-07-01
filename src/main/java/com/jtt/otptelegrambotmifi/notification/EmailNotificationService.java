package com.jtt.otptelegrambotmifi.notification;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
@Slf4j
public class EmailNotificationService implements NotificationService {

    private final Session session;
    private final String fromEmail;

    public EmailNotificationService(
            @Value("${email.username}") String username,
            @Value("${email.password}") String password,
            @Value("${email.from}") String fromEmail,
            @Value("${mail.smtp.host}") String smtpHost,
            @Value("${mail.smtp.port}") String smtpPort,
            @Value("${mail.smtp.auth}") String smtpAuth,
            @Value("${mail.smtp.starttls.enable}") String starttls) {

        this.fromEmail = fromEmail;

        Properties props = new Properties();
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);
        props.put("mail.smtp.auth", smtpAuth);
        props.put("mail.smtp.starttls.enable", starttls);

        boolean authEnabled = Boolean.parseBoolean(smtpAuth);
        this.session = Session.getInstance(props, authEnabled ? new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        } : null);
    }

    @Override
    public void sendCode(String toEmail, String code) {
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
            message.setSubject("Your OTP Code");
            message.setText("Your verification code is: " + code);
            Transport.send(message);
            log.info("Email OTP sent to {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
