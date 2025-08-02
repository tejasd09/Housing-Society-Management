package com.societyManagement.model;

import lombok.*;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterDTO {

        private String username;
        private String password;
        private String name;
        private String email;
        private String phone;
        private String role;
}
