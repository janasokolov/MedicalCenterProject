//package com.example.medicalcenterproject.domain.services;
//
//import lombok.Value;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//import java.net.URLEncoder;
//import java.nio.charset.StandardCharsets;
//
//@Service
//public class MailService {
//    private final JavaMailSender mailSender;
//
//    public MailService(JavaMailSender mailSender) {
//        this.mailSender = mailSender;
//    }
//
//    public void sendResetLink(String toEmail, String token) {
//        String link = "http://localhost:8080/auth/reset-password?token=" + token;
//
//        SimpleMailMessage msg = new SimpleMailMessage();
//        msg.setTo(toEmail);
//        msg.setSubject("Password reset");
//        msg.setText("""
//                Click the link to set a new password:
//                %s
//
//                This link expires in 30 minutes.
//                """.formatted(link));
//
//        mailSender.send(msg);
//    }
//}

package com.example.medicalcenterproject.domain.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.mail.from:noreply@medical-center.test}")
    private String from;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendResetLink(String toEmail, String token) {
        try {
            String url = baseUrl + "/auth/reset-password?token=" +
                    URLEncoder.encode(token, StandardCharsets.UTF_8);

            MimeMessage mime = mailSender.createMimeMessage();
            // true = multipart, UTF-8 encoding
            MimeMessageHelper helper =
                    new MimeMessageHelper(mime, true, StandardCharsets.UTF_8.name());

            helper.setFrom(from);
            helper.setTo(toEmail);
            helper.setSubject("Password reset");
            helper.setText(
                    "<p>Password reset:</p>" +
                            "<p><a href=\"" + url + "\" style=\"display:inline-block;background:#3bc1a8;color:#fff;" +
                            "padding:10px 16px;border-radius:6px;text-decoration:none;\">Reset password</a></p>" +
                            "<p>This link expires in 30 minutes.</p>",
                    true // HTML
            );

            mailSender.send(mime);
        } catch (Exception e) {
            throw new IllegalStateException("Email send failed: " + e.getMessage(), e);
        }
    }
}
