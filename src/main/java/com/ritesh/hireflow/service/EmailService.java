package com.ritesh.hireflow.service;

import com.ritesh.hireflow.entity.Interview;

public interface EmailService {

    void sendWelcomeEmail(String to, String fullName);

    void sendApplicationReceivedEmail(String to, String fullName, String jobTitle);

    void sendShortlistedEmail(String to, String fullName, String jobTitle);

    void sendApplicationRejectedEmail(String to, String fullName, String jobTitle);

    void sendInterviewScheduledEmail(String to, String fullName, String jobTitle, Interview interview);

    void sendInterviewCancelledEmail(String to, String fullName, String jobTitle);

    void sendSelectedEmail(String to, String fullName, String jobTitle);

    void sendInterviewRejectedEmail(String to, String fullName, String jobTitle);
}