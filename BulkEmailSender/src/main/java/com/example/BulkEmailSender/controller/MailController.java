package com.example.BulkEmailSender.controller;

import com.example.BulkEmailSender.Service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Controller
public class MailController {

    @Autowired
    private MailService mailService;

    @GetMapping("/")
    public String showForm() {
        // simply returns the Thymeleaf template email_form.html
        return "email_form";
    }

    @PostMapping("/send")
    public String sendMail(
            @RequestParam(required = false) String from,
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) MultipartFile file,
            RedirectAttributes redirectAttrs   // <-- for flash messages
    ) {
        Path tempPath = null;
        int sentCount = 0;

        try {
            if (to == null || to.isBlank()) {
                redirectAttrs.addFlashAttribute("error", "Recipient (To) is required.");
                return "redirect:/";
            }

            // save uploaded file once and reuse for all recipients
            if (file != null && !file.isEmpty()) {
                String original = StringUtils.cleanPath(file.getOriginalFilename());
                String ext = "";
                int idx = original.lastIndexOf('.');
                if (idx >= 0) ext = original.substring(idx);
                tempPath = Files.createTempFile("attach-", ext.isEmpty() ? ".tmp" : ext);
                File tempFile = tempPath.toFile();
                file.transferTo(tempFile);
            }

            // split recipients by comma or newline and send individually
            String[] recipients = to.split("[,\\n]");
            for (String recipient : recipients) {
                String trimmed = recipient.trim();
                if (trimmed.isEmpty()) continue;

                mailService.sendEmailWithAttachment(
                        from,
                        trimmed,
                        subject,
                        message,
                        tempPath
                );
                sentCount++;
            }

            redirectAttrs.addFlashAttribute(
                    "success",
                    "Email sent successfully to " + sentCount + " recipient(s)!"
            );

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttrs.addFlashAttribute(
                    "error",
                    "Failed to send email: " + e.getMessage()
            );
        } finally {
            try {
                if (tempPath != null) Files.deleteIfExists(tempPath);
            } catch (Exception ignored) {}
        }

        // ✅ Redirect to break the POST chain (prevents re-sending on refresh)
        return "redirect:/";
    }
}
