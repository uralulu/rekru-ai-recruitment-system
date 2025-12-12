package com.demo.webtuyendung.service;

import org.springframework.web.multipart.MultipartFile;

public interface EmailSenderService {
    void sendEmail(String to, String subject, String message);

    void sendHtmlEmail(String to, String subject, String message);

    void sendHtmlEmailWithAttachments(String to, String subject, String htmlContent, MultipartFile[] files);

}
