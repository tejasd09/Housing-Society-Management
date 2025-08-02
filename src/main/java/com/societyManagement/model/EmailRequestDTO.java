package com.societyManagement.model;

import lombok.Data;

@Data //Here no entity class required cause we dont want to store email in db
public class EmailRequestDTO {
    private String fromEmail;
    private String subject;
    private String body;
}

