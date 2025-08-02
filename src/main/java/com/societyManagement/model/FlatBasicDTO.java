package com.societyManagement.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlatBasicDTO {
    private Long id;

    private String flatNumber;

    private int floor;

    private String type;
}
