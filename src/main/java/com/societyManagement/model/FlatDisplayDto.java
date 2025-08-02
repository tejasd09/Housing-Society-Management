package com.societyManagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlatDisplayDto {
    private long id;
    private String flatNumber;
    private int floor;
    private int numberOfResidents;
    private String type;
    private boolean occupied;
    private UserDisplayDTO displayDTO;
}
