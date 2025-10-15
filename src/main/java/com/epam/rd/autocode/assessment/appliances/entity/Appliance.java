package com.epam.rd.autocode.assessment.appliances.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.util.Locale;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Appliance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public String model;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "manufacturer_id")
    public Manufacturer manufacturer;

    public String characteristic;

    public String description;

    @Column(name = "characteristic_ua")
    public String characteristicUa;

    @Column(name = "description_ua")
    public String descriptionUa;

    public Integer power;

    public BigDecimal price;

    @Column(name = "stockQuantity", nullable = false)
    private Integer stockQuantity;
    
    public String getDescription(Locale locale) {
        return "uk".equals(locale.getLanguage()) && descriptionUa != null ?
                descriptionUa : description;
    }

    public String getCharacteristic(Locale locale) {
        return "uk".equals(locale.getLanguage()) && characteristicUa != null ?
                characteristicUa : characteristic;
    }
}
