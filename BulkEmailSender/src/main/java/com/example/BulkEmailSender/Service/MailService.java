package com.example.BulkEmailSender.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.nio.file.Path;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String configuredFrom;

    /**
     * Send email with optional attachment (attachmentPath may be null)
     * This method now expects a **single recipient** per call.
     */
    public void sendEmailWithAttachment(
            String from,
            String to,
            String subject,
            String text,
            Path attachmentPath
    ) throws Exception {

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        // pick sender
        String fromAddress = (from == null || from.isBlank()) ? configuredFrom : from;
        helper.setFrom(fromAddress);

        // ✅ just use the single recipient
        helper.setTo(to.trim());

        helper.setSubject(subject);
        helper.setText(text, false);

        if (attachmentPath != null) {
            FileSystemResource resource = new FileSystemResource(attachmentPath.toFile());
            helper.addAttachment(resource.getFilename(), resource);
        }

        mailSender.send(mimeMessage);
    }
}
