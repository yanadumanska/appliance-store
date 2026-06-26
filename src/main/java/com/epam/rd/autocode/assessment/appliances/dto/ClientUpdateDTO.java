package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClientUpdateDTO {
    @NotBlank(message = "{validation.name.required}")
    private String name;

    private String card;

    private String newPassword;
    private String confirmPassword;
}
