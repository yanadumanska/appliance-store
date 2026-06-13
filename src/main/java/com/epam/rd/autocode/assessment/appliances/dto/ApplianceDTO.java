package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ApplianceDTO {
    private Long id;

    @NotBlank(message = "{validation.appliance.name}")
    private String name;

    @NotNull(message = "{validation.appliance.category}")
    private String category;

    @NotNull(message = "{validation.appliance.price}")
    @DecimalMin(value = "0.0", inclusive = false, message = "{validation.appliance.price.min}")
    private BigDecimal price;

    private String model;
    private Long manufacturerId;
    private String powerType;
    private String characteristic;
    private String description;
    private Integer power;
}
