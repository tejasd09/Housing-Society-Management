package com.societyManagement.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackDto {
    private int id;
    private FeedbackType type;
    private String description;
    private LocalDateTime createdDate;
    private Long userId;
}