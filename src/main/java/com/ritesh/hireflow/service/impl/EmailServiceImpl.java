package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.entity.Interview;
import com.ritesh.hireflow.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    public void sendWelcomeEmail(String to, String fullName) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject("Welcome to HireFlow");

        message.setText(
                "Hello " + fullName + ",\n\n" +
                        "Welcome to HireFlow.\n" +
                        "Your account has been created successfully.\n\n" +
                        "Happy Job Hunting!\n\n" +
                        "Team HireFlow"
        );

        mailSender.send(message);
    }

    @Override
    public void sendApplicationReceivedEmail(String to, String fullName, String jobTitle) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Application Submitted Successfully");

        message.setText(
                "Hello " + fullName + ",\n\n" +

                        "Your application for the position of \"" +
                        jobTitle +
                        "\" has been submitted successfully.\n\n" +

                        "Our recruitment team will review your application and update you soon.\n\n" +

                        "Thank you for choosing HireFlow.\n\n" +

                        "Team HireFlow"
        );

        mailSender.send(message);

    }

    @Override
    public void sendShortlistedEmail(String to, String fullName, String jobTitle) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Congratulations! You have been Shortlisted");
            message.setText("Hello "+fullName+ ",\n\n"+
                    "Congratulations!\n\n"+
                    "You have been shortlisted for the position of \""+
                    jobTitle+
                    "\".\n\n"+
                    "Our HR team will contact you soon regarding the next recruitment process.\n\n"+
                    "Best of luck!\n\n"+
                    "Team HireFlow"
            );
            mailSender.send(message);

    }

    @Override
    public void sendApplicationRejectedEmail(String to, String fullName, String jobTitle) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Application Update from HireFlow");

        message.setText(
                "Hello " + fullName + ",\n\n" +

                        "Thank you for applying for the position of \"" +
                        jobTitle +
                        "\".\n\n" +

                        "After careful review, we regret to inform you that you have not been selected for this opportunity.\n\n" +

                        "We truly appreciate your interest in our organization and encourage you to apply for future openings that match your skills.\n\n" +

                        "We wish you all the very best for your career.\n\n" +

                        "Regards,\n" +
                        "Team HireFlow"
        );

        mailSender.send(message);
    }
    @Override
    public void sendInterviewScheduledEmail(String to,
                                            String fullName,
                                            String jobTitle,
                                            Interview interview) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Interview Scheduled - HireFlow");

        message.setText(
                "Hello " + fullName + ",\n\n" +

                        "Congratulations!\n\n" +

                        "Your interview has been scheduled for the position of \"" +
                        jobTitle + "\".\n\n" +

                        "Interview Details:\n" +
                        "Date : " + interview.getInterviewDate() + "\n" +
                        "Time : " + interview.getInterviewTime() + "\n" +
                        "Mode : " + interview.getMode() + "\n" +
                        "Location / Meeting Link : " + interview.getLocationOrMeetingLink() + "\n\n" +

                        "Please be available on time.\n\n" +

                        "Best of Luck!\n\n" +

                        "Regards,\n" +
                        "Team HireFlow"
        );

        mailSender.send(message);
    }

    @Override
    public void sendInterviewCancelledEmail(String to,
                                            String fullName,
                                            String jobTitle) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Interview Cancelled - HireFlow");

        message.setText(
                "Hello " + fullName + ",\n\n" +

                        "We regret to inform you that your interview for the position of \"" +
                        jobTitle +
                        "\" has been cancelled.\n\n" +

                        "If the interview is rescheduled, you will receive another email with the updated details.\n\n" +

                        "Thank you for your patience.\n\n" +

                        "Regards,\n" +
                        "Team HireFlow"
        );

        mailSender.send(message);
    }
    @Override
    public void sendSelectedEmail(String to, String fullName, String jobTitle) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Congratulations! You have been selected");

        message.setText(
                "Hello " + fullName + ",\n\n" +

                        "Congratulations!\n\n" +

                        "We are pleased to inform you that you have been SELECTED for the position of \"" +
                        jobTitle + "\".\n\n" +

                        "Our HR team will contact you soon with the further joining process.\n\n" +

                        "Welcome to the team!\n\n" +

                        "Team HireFlow"
        );

        mailSender.send(message);
    }
    @Override
    public void sendInterviewRejectedEmail(String to, String fullName, String jobTitle) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Application Update");

        message.setText(
                "Hello " + fullName + ",\n\n" +

                        "Thank you for participating in the interview process for the position of \"" +
                        jobTitle + "\".\n\n" +

                        "After careful consideration, we regret to inform you that you have not been selected for this position.\n\n" +

                        "We truly appreciate your interest in our organization and wish you success in your future endeavors.\n\n" +

                        "Thank you for choosing HireFlow.\n\n" +

                        "Team HireFlow"
        );

        mailSender.send(message);
    }
}