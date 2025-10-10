package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.Category;
import com.epam.rd.autocode.assessment.appliances.entity.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.CategoryService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/appliances")
public class ApplianceController {

   final private ApplianceService applianceService;
    private final ManufacturerService manufacturerService;
    private final CategoryService categoryService;
    private final ApplianceMapper applianceMapper;


    public ApplianceController(ApplianceService applianceService, ManufacturerService manufacturerService, CategoryService categoryService, ApplianceMapper applianceMapper) {
        this.applianceService = applianceService;
        this.manufacturerService = manufacturerService;
        this.categoryService = categoryService;
        this.applianceMapper = applianceMapper;
    }


    @GetMapping
    public String listAppliances(
            @RequestParam(required = false) List<Long> manufacturerId,
            @RequestParam(required = false) List<Long> categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Model model) {

        List<Manufacturer> manufacturers = manufacturerService.findAll();
        List<Category> categories = categoryService.findAll();
        Page<Appliance> appliancePage = applianceService.findAllWithFiltersAndSort(
                manufacturerId, categoryId, minPrice, maxPrice, search, sortBy, page, size
        );

        List<ApplianceDTO> applianceDTOs = appliancePage.getContent().stream()
                .map(applianceMapper::toDTO)
                .toList();


        model.addAttribute("appliances", applianceDTOs);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", appliancePage.getTotalPages());
        model.addAttribute("totalItems", appliancePage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("manufacturers", manufacturers);
        model.addAttribute("categories", categories);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("search", search);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("selectedCategoryId", categoryId != null ? categoryId : Collections.emptyList());
        model.addAttribute("selectedManufacturerId", manufacturerId != null ? manufacturerId : Collections.emptyList());

        return "appliance/appliances";
    }


}

