package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;

import java.util.List;
import java.util.Optional;

public interface ApplianceService {
    public List<Appliance> findAll();

    public List<Appliance> getAllAppliancesSorted(String sortBy);
    List<Appliance> findAllWithFiltersAndSort(List<Long> manufacturerId,
                                              List<Long> categoryId,
                                              Double minPrice,
                                              Double maxPrice,
                                              String searchName,
                                              String sortBy);

    public Appliance save(Appliance appliance);

    public Optional<Appliance> findById(Long id);
}
