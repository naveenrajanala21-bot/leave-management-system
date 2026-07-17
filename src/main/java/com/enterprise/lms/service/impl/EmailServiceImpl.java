package com.enterprise.lms.service.impl;

import com.enterprise.lms.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Implementation of EmailService using Spring Mail.
 */
@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    @Async
    public void sendLeaveApprovalEmail(String to, String employeeName, String leaveType, String duration) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("Leave Approved - " + leaveType);
            msg.setText("Dear " + employeeName + ",\n\nYour " + leaveType + " for " + duration + " has been approved.\n\nRegards,\nLMS System");
            mailSender.send(msg);
            log.info("Approval email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send approval email to {}: {}", to, e.getMessage());
        }
    }

    @Override
    @Async
    public void sendLeaveRejectionEmail(String to, String employeeName, String comment) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("Leave Rejected");
            msg.setText("Dear " + employeeName + ",\n\nYour leave has been rejected.\nReason: " + comment + "\n\nRegards,\nLMS System");
            mailSender.send(msg);
            log.info("Rejection email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send rejection email to {}: {}", to, e.getMessage());
        }
    }

    @Override
    @Async
    public void sendLeaveRequestToManagerEmail(String to, String employeeName, String duration) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("New Leave Request from " + employeeName);
            msg.setText("Dear Manager,\n\n" + employeeName + " has requested leave for " + duration + ".\nPlease review.\n\nRegards,\nLMS System");
            mailSender.send(msg);
            log.info("Manager notification email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send manager email to {}: {}", to, e.getMessage());
        }
    }
}
