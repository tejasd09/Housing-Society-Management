package com.societyManagement.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String purpose;

    private LocalDateTime timestamp;

    @ManyToOne
    private UserEntity user; // The visitor or resident

    @ManyToOne
    private Flat flat; // The flat being visited
}

