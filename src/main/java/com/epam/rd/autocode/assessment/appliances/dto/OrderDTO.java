package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class OrderDTO {
    private Long id;

    @NotNull(message = "{validation.client.required}")
    private Long clientId;

    @NotEmpty(message = "{validation.items.required}")
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "{validation.appliance.required}")
        private Long applianceId;

        @Min(value = 1, message = "{validation.quantity.min}")
        private Long quantity;
    }
}
