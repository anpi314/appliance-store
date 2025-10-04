package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.specification.ApplianceSpecification;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ApplianceServiceImpl implements ApplianceService {


    private final ApplianceRepository applianceRepository;

    @Autowired
    public ApplianceServiceImpl(ApplianceRepository applianceRepository) {
        this.applianceRepository = applianceRepository;
    }

    @Override
    public List<Appliance> findAll() {
        return applianceRepository.findAll();
    }

    public List<Appliance> findAllWithFiltersAndSort(List<Long> manufacturerId,
                                                     List<Long> categoryId,
                                                     Double minPrice,
                                                     Double maxPrice,
                                                     String searchName,
                                                     String sortBy) {

        Specification<Appliance> spec = Specification.where(null);

        if (manufacturerId != null) {
            spec = spec.and(ApplianceSpecification.hasManufacturer(manufacturerId));
        }
        if (categoryId != null && !categoryId.isEmpty()) {
            spec = spec.and(ApplianceSpecification.hasCategory(categoryId));
        }

        if (minPrice != null || maxPrice != null) {
            spec = spec.and(ApplianceSpecification.hasPriceRange(minPrice, maxPrice));
        }

        if (searchName != null && !searchName.isEmpty()) {
            spec = spec.and(ApplianceSpecification.hasNameContaining(searchName));
        }


        Sort sort = parseSortParameter(sortBy);

        return applianceRepository.findAll(spec, sort);
    }


    private Sort parseSortParameter(String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            return Sort.unsorted();
        }

        switch (sortBy) {
            case "name_asc":
                return Sort.by(Sort.Direction.ASC, "name");
            case "name_desc":
                return Sort.by(Sort.Direction.DESC, "name");
            case "price_asc":
                return Sort.by(Sort.Direction.ASC, "price");
            case "price_desc":
                return Sort.by(Sort.Direction.DESC, "price");
            case "stock_asc":
                return Sort.by(Sort.Direction.ASC, "stockQuantity");
            case "stock_desc":
                return Sort.by(Sort.Direction.DESC, "stockQuantity");
            default:
                return Sort.unsorted();
        }
    }

    public List<Appliance> getAllAppliancesSorted(String sortBy) {
        switch (sortBy) {
            case "name_asc":
                return applianceRepository.findAllByOrderByNameAsc();
            case "name_desc":
                return applianceRepository.findAllByOrderByNameDesc();
            case "price_asc":
                return applianceRepository.findAllByOrderByPriceAsc();
            case "price_desc":
                return applianceRepository.findAllByOrderByPriceDesc();
            case "stock_asc":
                return applianceRepository.findAllByOrderByStockQuantityAsc();
            case "stock_desc":
                return applianceRepository.findAllByOrderByStockQuantityDesc();
            default:
                return applianceRepository.findAll();
        }
    }

    @Override
    public Appliance save(Appliance appliance) {
        return applianceRepository.save(appliance);
    }

    @Override
    public Optional<Appliance> findById(Long id) {
        return applianceRepository.findById(id);
    }
}

