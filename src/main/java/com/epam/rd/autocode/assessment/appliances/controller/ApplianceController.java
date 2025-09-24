package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import java.util.List;

@Controller
@RequestMapping("/appliances")
public class ApplianceController {
    @Autowired
    private ApplianceService applianceService;

    @Autowired
    public ApplianceController(ApplianceService applianceService) {
        this.applianceService = applianceService;
    }
    @GetMapping
    public String listAppliances(Model model) {
        List<Appliance> appliances = applianceService.findAll();
        model.addAttribute("appliances", appliances);
        return "appliance/appliances";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("appliance", new Appliance());
        return "appliances/add";
    }
}

