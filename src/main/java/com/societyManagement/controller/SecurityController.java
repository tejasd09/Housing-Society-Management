package com.societyManagement.controller;

import com.societyManagement.model.SecurityLogDto;
import com.societyManagement.model.VisitDto;
import com.societyManagement.service.SecurityLogService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/security")
@SecurityRequirement(name = "bearerAuth")
public class SecurityController {

    @Autowired
    private SecurityLogService securityLogService;

    @PostMapping("/log")
    public ResponseEntity<?> logVisit(@RequestBody VisitDto dto) {
        securityLogService.logVisit(dto);
        return ResponseEntity.ok("Visit logged successfully");
    }

    @GetMapping("/getAllLogs")
    public List<SecurityLogDto> getAllLogs() {
        return securityLogService.getAllLogs();
    }

    @GetMapping("/logs/{flatId}")
    public List<SecurityLogDto> getLogsByFlat(@PathVariable Long flatId) {
        return securityLogService.getLogsByFlat(flatId);
    }
}
