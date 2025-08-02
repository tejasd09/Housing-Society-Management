package com.societyManagement.controller;

import com.societyManagement.model.EmailRequestDTO;
import com.societyManagement.service.EmailService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/emails")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/to-admin")
    public ResponseEntity<String> emailAdmin(@RequestBody EmailRequestDTO dto) {
        emailService.sendEmailToAdmin(dto.getFromEmail(), dto.getSubject(), dto.getBody());
        return ResponseEntity.ok("Email sent to admin");
    }

    @PostMapping("/broadcast")
    public ResponseEntity<String> broadcast(@RequestBody EmailRequestDTO dto) {
        emailService.broadcastToAllResidents(dto.getSubject(), dto.getBody());
        return ResponseEntity.ok("Broadcast sent");
    }

    @PostMapping("/monthly-reminder")
    public ResponseEntity<?> custom() {
        emailService.sendMonthlyEmail();
        return ResponseEntity.ok("Monthly email sent..!!");
    }
}

