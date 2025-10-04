package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.CategoryService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/appliances")
public class ApplianceController {

    private ApplianceService applianceService;


    private ManufacturerService manufacturerService;

    private CategoryService categoryService;

    @Autowired
    public ApplianceController(ApplianceService applianceService, ManufacturerService manufacturerService, CategoryService categoryService) {
        this.applianceService = applianceService;
        this.manufacturerService = manufacturerService;
        this.categoryService = categoryService;
    }


    @GetMapping
    public String listAppliances(
            @RequestParam(required = false) List<Long> manufacturerId,
            @RequestParam(required = false) List<Long> categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            Model model) {

        List<Appliance> appliances = applianceService.findAllWithFiltersAndSort(
                manufacturerId,categoryId, minPrice, maxPrice, search, sortBy
        );
        List<Manufacturer> manufacturers = manufacturerService.findAll();
        List<Category> categories = categoryService.findAll();

        model.addAttribute("selectedCategoryId", categoryId != null ? categoryId : new ArrayList<>());
        model.addAttribute("selectedManufacturerId", manufacturerId != null ? manufacturerId : new ArrayList<>());
        model.addAttribute("appliances", appliances);
        model.addAttribute("manufacturers", manufacturers);
        model.addAttribute("categories",categories);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("search", search);
        model.addAttribute("sortBy", sortBy);



        return "appliance/appliances";
    }


}

