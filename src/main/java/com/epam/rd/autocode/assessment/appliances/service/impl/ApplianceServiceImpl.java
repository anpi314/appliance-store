package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.specification.ApplianceSpecification;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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


    public Page<Appliance> findAllWithFiltersAndSort(List<Long> manufacturerId,
                                                     List<Long> categoryId,
                                                     Double minPrice,
                                                     Double maxPrice,
                                                     String searchName,
                                                     String sortBy,
                                                     int page,
                                                     int size) {

        Specification<Appliance> spec = Specification.where(null);

        if (manufacturerId != null && !manufacturerId.isEmpty()) {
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
        Pageable pageable = PageRequest.of(page, size, sort);

        return applianceRepository.findAll(spec, pageable);
    }



    private Sort parseSortParameter(String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            return Sort.unsorted();
        }

        return switch (sortBy) {
            case "name_asc" -> Sort.by(Sort.Direction.ASC, "name");
            case "name_desc" -> Sort.by(Sort.Direction.DESC, "name");
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "stock_asc" -> Sort.by(Sort.Direction.ASC, "stockQuantity");
            case "stock_desc" -> Sort.by(Sort.Direction.DESC, "stockQuantity");
            default -> Sort.unsorted();
        };
    }


    public List<Appliance> getAllAppliancesSorted(String sortBy) {
        return switch (sortBy) {
            case "name_asc" -> applianceRepository.findAllByOrderByNameAsc();
            case "name_desc" -> applianceRepository.findAllByOrderByNameDesc();
            case "price_asc" -> applianceRepository.findAllByOrderByPriceAsc();
            case "price_desc" -> applianceRepository.findAllByOrderByPriceDesc();
            case "stock_asc" -> applianceRepository.findAllByOrderByStockQuantityAsc();
            case "stock_desc" -> applianceRepository.findAllByOrderByStockQuantityDesc();
            default -> applianceRepository.findAll();
        };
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

