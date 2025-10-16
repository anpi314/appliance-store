package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.EventType;
import com.epam.rd.autocode.assessment.appliances.aspect.LogEvent;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.entity.Appliance;
import com.epam.rd.autocode.assessment.appliances.entity.Category;
import com.epam.rd.autocode.assessment.appliances.entity.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.exception.InternalServerException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceAlreadyExistsException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.CategoryService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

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
            Model model, Locale locale) {

        List<Manufacturer> manufacturers = manufacturerService.findAll();
        List<Category> categories = categoryService.findAll();
        Page<Appliance> appliancePage = applianceService.findAllWithFiltersAndSort(
                manufacturerId, categoryId, minPrice, maxPrice, search, sortBy, page, size
        );

        List<ApplianceDTO> applianceDTOs = appliancePage.getContent().stream()
                .map(appliance -> applianceMapper.toDTO(appliance, locale))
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
        model.addAttribute("isEmployeeView", false);
        model.addAttribute("currentLocale", locale);
        return "appliance/appliances";
    }

    @GetMapping("/create")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showCreateForm(Model model, Locale locale) {
        List<Manufacturer> manufacturers = manufacturerService.findAll();
        List<Category> categories = categoryService.findAll();

        model.addAttribute("applianceDTO", new ApplianceDTO());
        model.addAttribute("manufacturers", manufacturers);
        model.addAttribute("categories", categories);
        model.addAttribute("isEmployeeView", true);
        model.addAttribute("currentLocale", locale);
        return "appliance/createAppliance";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @LogEvent(value = EventType.APPLIANCE_CREATED, description = "Create new appliance")
    public String createAppliance(@Valid @ModelAttribute ApplianceDTO applianceDTO,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirectAttributes,
                                  Locale locale) {

        if (result.hasErrors()) {
            List<Manufacturer> manufacturers = manufacturerService.findAll();
            List<Category> categories = categoryService.findAll();

            model.addAttribute("manufacturers", manufacturers);
            model.addAttribute("categories", categories);
            model.addAttribute("isEmployeeView", true);
            model.addAttribute("currentLocale", locale);
            return "appliance/createAppliance";
        }

        try {
            Category category = categoryService.findById(applianceDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category with ID " + applianceDTO.getCategoryId() + " not found"
                    ));
            Manufacturer manufacturer = manufacturerService.findById(applianceDTO.getManufacturerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Manufacturer with ID " + applianceDTO.getManufacturerId() + " not found"
                    ));

            Appliance appliance = applianceMapper.toEntity(applianceDTO, category, manufacturer);
            Appliance savedAppliance = applianceService.save(appliance);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Appliance '" + savedAppliance.getName() + "' created successfully!");
            return "redirect:/appliances/manage";

        } catch (Exception e) {
            List<Manufacturer> manufacturers = manufacturerService.findAll();
            List<Category> categories = categoryService.findAll();

            model.addAttribute("manufacturers", manufacturers);
            model.addAttribute("categories", categories);
            model.addAttribute("isEmployeeView", true);
            model.addAttribute("currentLocale", locale);
            model.addAttribute("errorMessage", "Failed to create appliance: " + e.getMessage());
            return "appliance/createAppliance";
        }
    }

    @GetMapping("/manage")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String manageAppliances(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, Locale locale) {

        Page<Appliance> appliancePage = applianceService.findAllWithFiltersAndSort(
                null, null, null, null, search, "name_asc", page, size
        );

        List<ApplianceDTO> applianceDTOs = appliancePage.getContent().stream()
                .map(appliance -> applianceMapper.toDTO(appliance, locale))
                .toList();

        model.addAttribute("appliances", applianceDTOs);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", appliancePage.getTotalPages());
        model.addAttribute("totalItems", appliancePage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("search", search);
        model.addAttribute("isEmployeeView", true);
        model.addAttribute("currentLocale", locale);
        return "appliance/applianceManagement";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showEditForm(@PathVariable Long id, Model model, Locale locale) {
        Optional<Appliance> applianceOpt = applianceService.findById(id);
        if (applianceOpt.isEmpty()) {
            return "redirect:/appliances/manage";
        }

        List<Manufacturer> manufacturers = manufacturerService.findAll();
        List<Category> categories = categoryService.findAll();
        ApplianceDTO applianceDTO = applianceMapper.toDTOEdit(applianceOpt.get(), locale);

        model.addAttribute("applianceDTO", applianceDTO);
        model.addAttribute("manufacturers", manufacturers);
        model.addAttribute("categories", categories);
        model.addAttribute("isEmployeeView", true);
        model.addAttribute("currentLocale", locale);
        return "appliance/editAppliance";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @LogEvent(value = EventType.APPLIANCE_UPDATED, description = "Update appliance")
    public String updateAppliance(@PathVariable Long id,
                                  @Valid @ModelAttribute ApplianceDTO applianceDTO,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirectAttributes,
                                  Locale locale) {

        if (result.hasErrors()) {
            List<Manufacturer> manufacturers = manufacturerService.findAll();
            List<Category> categories = categoryService.findAll();

            model.addAttribute("manufacturers", manufacturers);
            model.addAttribute("categories", categories);
            model.addAttribute("isEmployeeView", true);
            model.addAttribute("currentLocale", locale);
            return "appliance/editAppliance";
        }

        try {
            Category category = categoryService.findById(applianceDTO.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            Manufacturer manufacturer = manufacturerService.findById(applianceDTO.getManufacturerId())
                    .orElseThrow(() -> new RuntimeException("Manufacturer not found"));

            Appliance appliance = applianceMapper.toEntity(applianceDTO, category, manufacturer);
            appliance.setId(id); // Сохраняем ID
            Appliance updatedAppliance = applianceService.save(appliance);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Appliance '" + updatedAppliance.getName() + "' updated successfully!");
            return "redirect:/appliances/manage";

        } catch (Exception e) {
            List<Manufacturer> manufacturers = manufacturerService.findAll();
            List<Category> categories = categoryService.findAll();

            model.addAttribute("manufacturers", manufacturers);
            model.addAttribute("categories", categories);
            model.addAttribute("isEmployeeView", true);
            model.addAttribute("currentLocale", locale);
            model.addAttribute("errorMessage", "Failed to update appliance: " + e.getMessage());
            return "appliance/editAppliance";
        }
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @LogEvent(value = EventType.APPLIANCE_DELETED, description = "Delete appliance")
    public String deleteAppliance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Appliance> applianceOpt = applianceService.findById(id);
            if (applianceOpt.isPresent()) {
                applianceService.deleteById(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Appliance '" + applianceOpt.get().getName() + "' deleted successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to delete appliance: " + e.getMessage());
        }
        return "redirect:/appliances/manage";
    }
}

