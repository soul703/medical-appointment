package org.example.medicalappointment.medical.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Sends emails with attachments via Spring's JavaMailSender.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@medical-appointment.vn}")
    private String fromAddress;

    public void sendEmailWithAttachment(String to, String subject, String body,
                                        String attachmentName, byte[] pdfBytes)
            throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromAddress);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, true);

        if (pdfBytes != null && pdfBytes.length > 0) {
            helper.addAttachment(attachmentName, new ByteArrayResource(pdfBytes),
                "application/pdf");
            log.debug("PDF attachment added: {} ({} bytes)", attachmentName, pdfBytes.length);
        }

        mailSender.send(message);
        log.info("Email sent to {} with attachment {} ({} bytes)",
            to, attachmentName, pdfBytes != null ? pdfBytes.length : 0);
    }
}
