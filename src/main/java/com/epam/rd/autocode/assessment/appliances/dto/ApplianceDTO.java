package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplianceDTO {

    private Long id;

    @NotBlank(message = "Appliance name cannot be empty")
    @Pattern(regexp = "^[A-Z][a-zA-Z0-9\\s-]*$",
            message = "Name must start with capital letter and contain only letters, numbers and spaces")
    @Size(min = 3, max = 100, message = "Name should be between 3 and 100 characters")
    private String name;

    @NotNull(message = "Category is required")
    private Long categoryId;
    private String categoryName;

    @NotBlank(message = "Model name cannot be empty")
    @Size(min = 3, max = 50, message = "Model cannot be between 3 and 100 characters")
    private String model;

    @NotNull(message = "Manufacturer is required")
    private Long manufacturerId;
    private String manufacturerName;

    @NotBlank(message = "Characteristic cannot be empty")
    @Size(min = 5, max = 255, message = "Characteristic cannot be between 5 and 255 characters")
    private String characteristic;

    @NotBlank(message = "Ukrainian characteristics are required")
    @Size(min = 5, max = 255, message = "Ukrainian characteristics must not exceed 255 characters")
    private String characteristicUa;

    @NotBlank(message = "Description cannot be empty")
    @Size(max = 1000, message = "Description cannot be longer than 1000 characters")
    private String description;

    @NotBlank(message = "Ukrainian description is required")
    @Size(max = 1000, message = "Ukrainian description must not exceed 1000 characters")
    private String descriptionUa;

    @Min(value = 1, message = "The value must be >= 1")
    @NotNull(message = "Power cannot be empty")
    private Integer power;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private BigDecimal price;

    @Min(value = 0, message = "Stock quantity must be >= 0")
    @NotNull(message = "Stock quantity is required")
    private Integer stockQuantity;
}