package com.societyManagement.controller;

import com.societyManagement.model.AnnouncementDto;
import com.societyManagement.service.AnnouncementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @PostMapping("/create")
    public ResponseEntity<AnnouncementDto> createAnnouncement(@RequestParam String message, Principal principal) {
        AnnouncementDto dto = announcementService.createAnnouncement(message, principal.getName());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<AnnouncementDto>> getAll() {
        return ResponseEntity.ok(announcementService.getAllAnnouncements());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Principal principal) {
        announcementService.deleteAnnouncement(id, principal.getName());
        return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
    }
}

