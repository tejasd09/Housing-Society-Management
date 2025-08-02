package com.societyManagement.model;




import jakarta.persistence.*;
import lombok.*;
import com.societyManagement.model.UserEntity; // make sure this import is correct

    @Entity
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class Flat {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String flatNumber;

        private int floor;

        private int numberOfResidents;

        private String type; // e.g., 1BHK, 2BHK

        private boolean occupied;

        @ManyToOne
        @JoinColumn(name = "user_id")
        private UserEntity occupiedBy;
    }


