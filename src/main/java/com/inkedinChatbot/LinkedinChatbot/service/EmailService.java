package com.inkedinChatbot.LinkedinChatbot.service;

import com.inkedinChatbot.LinkedinChatbot.entity.EmailLog;
import com.inkedinChatbot.LinkedinChatbot.repository.EmailLogRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;

    private static final String RESUME_PATH = "D:/DailyEmailsSender/IMMEDIATE_JOINER_Java_Ex-Prod-Based_3_YOE_Shailesh_Resume.pdf";

    // === Public Method to Send Email (Assumes Duplication Is Already Checked) ===
    public void sendEmailWithResume(String to) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject("Java Developer | Application");
            helper.setText("Hi, I came across your post on LinkedIn regarding hiring. Please find my resume attached.", false);
            helper.addAttachment("Resume.pdf", new File(RESUME_PATH));
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
            markAsSent(to); // Log to DB after successful send
        } catch (Exception e) {
            log.error("FAILED to send email to {}: {}", to, e.getMessage());
            e.printStackTrace();
        }
    }

    // === Check if email is already logged ===
    public boolean isAlreadySent(String email) {
        return email.toLowerCase().endsWith("@gmail.com") ||
                emailLogRepository.existsByEmailIgnoreCase(email);
    }

    // === Save email log to DB ===
    public void markAsSent(String email) {
        emailLogRepository.save(new EmailLog(null, email, LocalDateTime.now()));
    }
}
