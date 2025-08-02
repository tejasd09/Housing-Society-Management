package com.societyManagement.controller;

import com.societyManagement.model.Flat;
import com.societyManagement.model.FlatDto;
import com.societyManagement.service.FlatService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/flats")
@SecurityRequirement(name = "bearerAuth")
public class FlatController {

    @Autowired FlatService flatService;

    @PostMapping("/create")
    public ResponseEntity<?> createFlat(@RequestBody FlatDto flat) {
        return flatService.createFlat(flat);
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateFlat(@PathVariable Long id, @RequestBody FlatDto flat) {
        return ResponseEntity.ok(flatService.updateFlat(id, flat));
    }

    @GetMapping("/getFlatById/{id}")
    public ResponseEntity<?> getFlatById(@PathVariable Long id) {
        return ResponseEntity.ok(flatService.getFlatById(id));
    }

    @GetMapping("/getAllFlats")
    public ResponseEntity<?> getAllFlats() {
        return ResponseEntity.ok(flatService.getAllFlats());
    }

    @GetMapping("/getAllEmptyFlats")
    public ResponseEntity<?> getEmptyFlats()
    {
        return new ResponseEntity<>(flatService.getEmptyFlats(),HttpStatus.OK);
    }

    @DeleteMapping("/deleteFlat/{id}")
    public ResponseEntity<String> deleteFlat(@PathVariable Long id) {
        flatService.deleteFlat(id);
        return ResponseEntity.ok("Flat deleted successfully");
    }


    @PutMapping("/{flatId}/assign/{userId}")
    public ResponseEntity<String> assignFlatToUser(@PathVariable Long flatId, @PathVariable Long userId) {
        flatService.assignFlatToUser(flatId, userId);
        return ResponseEntity.ok("Flat assigned to user successfully.");
    }

    @PutMapping("/{flatId}/vacate")
    public ResponseEntity<String> vacateFlat(@PathVariable Long flatId) {
        flatService.vacateFlat(flatId);
        return ResponseEntity.ok("Flat vacated successfully.");
    }
}

