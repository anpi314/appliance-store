package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import java.math.BigDecimal;

@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Appliance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Appliance name cannot be empty")
    @Pattern(regexp =  "^[A-Z][a-zA-Z0-9\\\\s-]*$", message = "Name must start with capital letter and contain only letters, numbers and spaces")
    @Size(min = 3, max = 100, message = "Name should be between 3 and 100 characters")
    private String name;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "Model name cannot be empty")
    @Size(min = 3, max = 50, message = "Model cannot be between 3 and 100 characters")
    private String model;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "manufacturer_id")
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @NotNull(message = "Manufacturer is required")
    private Manufacturer manufacturer;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Power type is required")
    private PowerType powerType;

    @NotBlank(message = "Characteristic cannot be empty")
    @Size(min = 5, max = 255, message = "Characteristic cannot be between 5 and 255 characters")
    private String characteristic;

    @NotBlank(message = "Description cannot be empty")
    @Size(max = 1000, message = "Description cannot be longer than 1000 characters")
    private String description;

    @Min(value = 1, message = "The value must be >= 1")
    @NotNull(message = "Power cannot be empty")
    private Integer power;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private BigDecimal price;

}
