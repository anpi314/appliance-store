package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import java.math.BigDecimal;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Appliance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank(message = "Appliance name cannot be empty")
    @Pattern(regexp =  "^[A-Z][a-zA-Z0-9\\\\s-]*$", message = "Name must start with capital letter and contain only letters, numbers and spaces")
    @Size(min = 3, max = 100, message = "Name should be between 3 and 100 characters")
    public String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "Model name cannot be empty")
    @Size(min = 3, max = 50, message = "Model cannot be between 3 and 100 characters")
    public String model;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "manufacturer_id")
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @NotNull(message = "Manufacturer is required")
    public Manufacturer manufacturer;

    @NotBlank(message = "Characteristic cannot be empty")
    @Size(min = 5, max = 255, message = "Characteristic cannot be between 5 and 255 characters")
    public String characteristic;

    @NotBlank(message = "Description cannot be empty")
    @Size(max = 1000, message = "Description cannot be longer than 1000 characters")
    public String description;

    @Min(value = 1, message = "The value must be >= 1")
    @NotNull(message = "Power cannot be empty")
    public Integer power;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    public BigDecimal price;

    @Min(value = 0, message = "Stock quantity must be >= 0")
    @NotNull(message = "Stock quantity is required")
    @Column(name = "stockQuantity", nullable = false)
    private Integer stockQuantity;

}
