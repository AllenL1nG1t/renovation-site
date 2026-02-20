package com.renovation.site.service;

import com.renovation.site.dto.ContactForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    private final JavaMailSender mailSender;

    @Value("${company.mail.to:}")
    private String companyMailTo;

    public ContactService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void send(ContactForm form) {
        if (companyMailTo == null || companyMailTo.isBlank()) {
            log.info("Contact form (mail not configured): {} / {} / {}", form.getName(), form.getPhone(), form.getMessage());
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(companyMailTo);
        message.setSubject("装修官网咨询 - " + form.getName());
        message.setText("姓名: " + form.getName() + "\n邮箱: " + form.getEmail() + "\n电话: " + form.getPhone() + "\n\n消息:\n" + form.getMessage());
        mailSender.send(message);
    }
}
