package com.enterprise.lms.service;

/**
 * Service orchestrating asynchronous email broadcasts to employees and reviewers.
 */
public interface EmailService {

    void sendLeaveApprovalEmail(String recipientEmail, String employeeName, String leaveType, String duration);

    void sendLeaveRejectionEmail(String recipientEmail, String employeeName, String comment);

    void sendLeaveRequestToManagerEmail(String recipientEmail, String employeeName, String duration);
}
