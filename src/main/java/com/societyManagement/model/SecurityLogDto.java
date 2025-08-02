package com.societyManagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SecurityLogDto {
    private Long id;
    private String userName;
    private String flatNumber;
    private String purpose;
    private LocalDateTime timestamp;
}

