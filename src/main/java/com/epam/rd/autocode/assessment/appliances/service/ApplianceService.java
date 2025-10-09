package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface ApplianceService {
    public List<Appliance> findAll();

    public List<Appliance> getAllAppliancesSorted(String sortBy);

    Page<Appliance> findAllWithFiltersAndSort(List<Long> manufacturerId,
                                              List<Long> categoryId,
                                              Double minPrice,
                                              Double maxPrice,
                                              String searchName,
                                              String sortBy,
                                              int page,
                                              int size);
    public Appliance save(Appliance appliance);

    public Optional<Appliance> findById(Long id);
}
