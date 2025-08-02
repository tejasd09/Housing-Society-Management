package com.societyManagement.controller;

import com.societyManagement.model.UserFlatDisplayDTO;
import com.societyManagement.model.UserLoginDTO;
import com.societyManagement.model.UserRegisterDTO;
import com.societyManagement.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("user")
@Slf4j
public class UserController {

    @Autowired
    UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<?>  register(@RequestBody UserRegisterDTO userRegisterDTO)
    {
        userService.registerUser(userRegisterDTO.getUsername() , userRegisterDTO.getPassword() ,
                userRegisterDTO.getName(), userRegisterDTO.getEmail(), userRegisterDTO.getPhone(), userRegisterDTO.getRole());
        return new ResponseEntity<>("User registered successfully..!!!", HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginDTO loginDTO)
    {
        String token=userService.verify(loginDTO.getUsername(),loginDTO.getPassword());
        return new ResponseEntity<>(token,HttpStatus.OK);
    }

    // 1. Get all residents with flat info
    @GetMapping("/residents")
    public ResponseEntity<List<UserFlatDisplayDTO>> getAllResidents() {
        log.info("Fetching all residents with their flat info");
        List<UserFlatDisplayDTO> residents = userService.getAllResidentsWithFlats();
        return ResponseEntity.ok(residents);
    }

    // 2. Get user profile by ID (e.g., for logged-in user)
    @GetMapping("/{userId}/userProfile")
    public ResponseEntity<UserFlatDisplayDTO> getUserProfile(@PathVariable Long userId) {
        log.info("Fetching profile for user with ID: {}", userId);
        UserFlatDisplayDTO profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }


}
