package com.societyManagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlatDto {
    private String flatNumber;
    private int floor;
    private int numberOfResidents;
    private String type;
    private boolean occupied;
    private Long occupiedById; // Only ID of the user
    // Getters and setters
}
