package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.Category;
import com.epam.rd.autocode.assessment.appliances.entity.Manufacturer;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class ApplianceMapper {

    public ApplianceDTO toDTO(Appliance appliance, Locale locale) {
        if (appliance == null) {
            return null;
        }

        return ApplianceDTO.builder()
                .id(appliance.getId())
                .name(appliance.getName())
                .categoryId(appliance.getCategory().getId())
                .categoryName(appliance.getCategory().getName(locale))
                .model(appliance.getModel())
                .manufacturerId(appliance.getManufacturer().getId())
                .manufacturerName(appliance.getManufacturer().getName())
                .characteristic(appliance.getCharacteristic(locale))
                .description(appliance.getDescription(locale))
                .power(appliance.getPower())
                .price(appliance.getPrice())
                .stockQuantity(appliance.getStockQuantity())
                .build();
    }



    public ApplianceDTO toDTOEdit(Appliance appliance, Locale locale) {
        if (appliance == null) {
            return null;
        }

        return ApplianceDTO.builder()
                .id(appliance.getId())
                .name(appliance.getName())
                .categoryId(appliance.getCategory().getId())
                .categoryName(appliance.getCategory().getName(locale))
                .model(appliance.getModel())
                .manufacturerId(appliance.getManufacturer().getId())
                .manufacturerName(appliance.getManufacturer().getName())
                .characteristic(appliance.getCharacteristic())
                .characteristicUa(appliance.getCharacteristicUa())
                .description(appliance.getDescription())
                .descriptionUa(appliance.getDescriptionUa())
                .power(appliance.getPower())
                .price(appliance.getPrice())
                .stockQuantity(appliance.getStockQuantity())
                .build();
    }


    public Appliance toEntity(ApplianceDTO dto, Category category, Manufacturer manufacturer) {
        Appliance appliance = new Appliance();
        appliance.setId(dto.getId());
        appliance.setName(dto.getName());
        appliance.setCategory(category);
        appliance.setModel(dto.getModel());
        appliance.setManufacturer(manufacturer);
        appliance.setCharacteristic(dto.getCharacteristic());
        appliance.setCharacteristicUa(dto.getCharacteristicUa());
        appliance.setDescription(dto.getDescription());
        appliance.setDescriptionUa(dto.getDescriptionUa());
        appliance.setPower(dto.getPower());
        appliance.setPrice(dto.getPrice());
        appliance.setStockQuantity(dto.getStockQuantity());

        return appliance;
    }
}
