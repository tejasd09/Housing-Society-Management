package com.societyManagement.service;

import com.societyManagement.exception.RoleLimitExceededException;
import com.societyManagement.model.*;
import com.societyManagement.repository.FlatRepository;
import com.societyManagement.repository.UserRepository;
import lombok.Builder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service

public class UserService implements UserDetailsService {
    @Autowired
    private JWTService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Lazy// Tells spring to use authentication manager only when needed , avoid circular dependency
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    FlatRepository flatRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserEntity registerUser(String userName, String password, String name, String email, String phone, String role) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUserName(userName);
        userEntity.setPassword(passwordEncoder.encode(password));
        userEntity.setName(name);
        userEntity.setEmail(email);
        userEntity.setPhone(phone);

        if (role.equalsIgnoreCase("role_admin")) {
            long adminCount = userRepository.countByRole("role_admin");
            if (adminCount >= 1) {
                throw new RoleLimitExceededException("Only one admin allowed.");
            }
        }
        if (role.equalsIgnoreCase("role_security")) {
            long secCount = userRepository.countByRole("role_security");
            if (secCount >= 1) {
                throw new RoleLimitExceededException("Only one security member allowed.");
            }
        }
        userEntity.setRole(role);

        return userRepository.save(userEntity);
    }


    public String verify(String userName, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userName, password)
            );

            if (authentication.isAuthenticated()) {
                // ✅ Fetch user from DB and extract role
                Optional<UserEntity> user = userRepository.findByUserName(userName);

                String role = user.get().getRole();  // example: "ADMIN"

                return jwtService.generateToken(userName, role);
            }
        } catch (AuthenticationException e) {
            return "INVALID CREDENTIALS..!!";
        }
        return "fail";
    }

    private List<FlatBasicDTO> mapToFlatSummary(List<Flat> flats) {
        return flats.stream()
                .map(flat -> FlatBasicDTO.builder()
                        .id(flat.getId())
                        .flatNumber(flat.getFlatNumber())
                        .floor(flat.getFloor())
                        .type(flat.getType())
                        .build())
                .toList();
    }

    private UserFlatDisplayDTO mapToUserDto(UserEntity user) {
        List<Flat> flats=flatRepository.findByOccupiedBy_Id(user.getId());
        return UserFlatDisplayDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .flatBasicDTO(mapToFlatSummary(flats))
                .build();
    }

    public List<UserFlatDisplayDTO> getAllResidentsWithFlats() {
        List<UserEntity> residents = userRepository.findByRole("ROLE_RESIDENT");
        return residents.stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
    }






    @Override
        public UserDetails loadUserByUsername (String username) throws UsernameNotFoundException {
        Optional<UserEntity> user = userRepository.findByUserName(username);
        if (!user.isPresent()) {
                throw new UsernameNotFoundException("User not found");
            }
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            return new org.springframework.security.core.userdetails.User(
                    user.get().getUserName(),
                    user.get().getPassword(),
                    Collections.singleton(new SimpleGrantedAuthority(user.get().getRole()))
            );
        }


    public UserFlatDisplayDTO getUserProfile(Long userId) {
        UserEntity user=userRepository.findById(userId)
                .orElseThrow(()->new UsernameNotFoundException("User not found with id "+ userId));
        return mapToUserDto(user);
    }

    public List<String> getAllResidentEmails() {

        List<UserEntity> userEntities=userRepository.findByRole("ROLE_RESIDENT");
        System.out.println(userEntities);
        List<String> emails=new ArrayList<>();
        if(userEntities==null)
        {
            return null;
        }
        for(UserEntity entity : userEntities)
        {
            emails.add(entity.getEmail());
        }
        return emails;
    }


}

