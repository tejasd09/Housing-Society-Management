package com.societyManagement.service;

import com.societyManagement.config.EmailProperties;
import com.societyManagement.model.FlatBasicDTO;
import com.societyManagement.model.UserEntity;
import com.societyManagement.model.UserFlatDisplayDTO;
import com.societyManagement.repository.UserRepository;
import jakarta.mail.internet.InternetAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EmailService {

    @Autowired
    private EmailProperties emailProperties;

    @Autowired
    private UserService userService;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserRepository userRepository;

    public void sendEmailToAdmin(String fromEmail, String subject, String body) {
        if (!isValidEmail(fromEmail)) {
            throw new IllegalArgumentException("Invalid sender email format.");
        }
        SimpleMailMessage mail=new SimpleMailMessage();
        mail.setTo(emailProperties.getUsername());//here username is admin's email
        mail.setSubject(subject);
        mail.setText("Email from : " + fromEmail + "\n\n" + body);
        mailSender.send(mail);
    }
    public boolean isValidEmail(String email) {
        try {
            InternetAddress internetAddress = new InternetAddress(email);
            internetAddress.validate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void broadcastToAllResidents(String subject, String body) {
        List<String> residentEmails = userService.getAllResidentEmails();
        for (String email : residentEmails) {
           sendMail(email,subject,body);
        }
    }

    public void sendMail(String email,String subject,String body)
    {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email); //to email
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    // Runs on the 1st of every month at 9:00 AM
    @Scheduled(cron = "0 0 9 1 * ?")
    public void sendMonthlyEmail() {
        String subject = "Monthly Rent Reminder";
        String message2BHK = "Hello 2BHK Resident,\nThis is your monthly update...,\nPay your rent of Rs.13,000";
        String message3BHK = "Hello 3BHK Resident,\nThis is your monthly update...\nPay your rent of Rs.20,000";

        List<UserFlatDisplayDTO> allResidentsWithFlats = userService.getAllResidentsWithFlats();

        for (UserFlatDisplayDTO user : allResidentsWithFlats) {
            boolean has2BHK = false;
            boolean has3BHK = false;

            for (FlatBasicDTO flat : user.getFlatBasicDTO()) {
                if ("2BHK".equalsIgnoreCase(flat.getType())) {
                    has2BHK = true;
                } else if ("3BHK".equalsIgnoreCase(flat.getType())) {
                    has3BHK = true;
                }
            }

            if (has2BHK) {
                sendMail(user.getEmail(), subject, message2BHK);
            }

            if (has3BHK) {
                sendMail(user.getEmail(), subject, message3BHK);
            }
        }
    }
}
