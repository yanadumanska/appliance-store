package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Locale;

@Controller
@RequestMapping("/appliances")
@RequiredArgsConstructor
public class ApplianceController {
    private final ApplianceService applianceService;
    private final ManufacturerService manufacturerService;
    private final MessageSource messageSource;

    @GetMapping
    public String listAppliances(Model model) {
        model.addAttribute("appliances", applianceService.findAll());
        return "appliance/appliances";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("appliance", new Appliance());
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "appliance/newAppliance";
    }

    @PostMapping("/create")
    public String createAppliance(@RequestParam(required = false) Long id,
                                  @RequestParam String name,
                                  @RequestParam Category category,
                                  @RequestParam String model,
                                  @RequestParam Long manufacturerId,
                                  @RequestParam PowerType powerType,
                                  @RequestParam BigDecimal price,
                                  @RequestParam(required = false) Integer power,
                                  @RequestParam(required = false) String characteristic,
                                  @RequestParam(required = false) String description,
                                  RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== CREATE APPLIANCE ===");
            System.out.println("Name: " + name);
            System.out.println("Category: " + category);
            System.out.println("Model: " + model);
            System.out.println("Manufacturer ID: " + manufacturerId);
            System.out.println("PowerType: " + powerType);
            System.out.println("Price: " + price);

            Appliance appliance = new Appliance();
            if (id != null) {
                appliance.setId(id);
            }
            appliance.setName(name);
            appliance.setCategory(category);
            appliance.setModel(model);

            Manufacturer manufacturer = manufacturerService.findById(manufacturerId);
            if (manufacturer == null) {
                redirectAttributes.addFlashAttribute("error", "Manufacturer not found!");
                return "redirect:/appliances/new";
            }
            appliance.setManufacturer(manufacturer);

            appliance.setPowerType(powerType);
            appliance.setPrice(price);
            appliance.setPower(power);
            appliance.setCharacteristic(characteristic);
            appliance.setDescription(description);

            applianceService.save(appliance);
            redirectAttributes.addFlashAttribute("success", "Appliance created successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to create: " + e.getMessage());
        }
        return "redirect:/appliances";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Appliance appliance = applianceService.findById(id);
        if (appliance == null) {
            return "redirect:/appliances";
        }
        model.addAttribute("appliance", appliance);
        model.addAttribute("categories", Category.values());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        return "appliance/newAppliance";
    }

    @PostMapping("/edit/{id}")
    public String updateAppliance(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam Category category,
                                  @RequestParam String model,
                                  @RequestParam Long manufacturerId,
                                  @RequestParam PowerType powerType,
                                  @RequestParam BigDecimal price,
                                  @RequestParam(required = false) Integer power,
                                  @RequestParam(required = false) String characteristic,
                                  @RequestParam(required = false) String description,
                                  RedirectAttributes redirectAttributes) {
        try {
            Appliance appliance = new Appliance();
            appliance.setId(id);
            appliance.setName(name);
            appliance.setCategory(category);
            appliance.setModel(model);

            Manufacturer manufacturer = manufacturerService.findById(manufacturerId);
            appliance.setManufacturer(manufacturer);

            appliance.setPowerType(powerType);
            appliance.setPrice(price);
            appliance.setPower(power);
            appliance.setCharacteristic(characteristic);
            appliance.setDescription(description);

            applianceService.update(id, appliance);
            redirectAttributes.addFlashAttribute("success", "Appliance updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to update: " + e.getMessage());
        }
        return "redirect:/appliances";
    }

    @GetMapping("/delete/{id}")
    public String deleteAppliance(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes,
                                  Locale locale) {
        try {
            applianceService.delete(id);
            String successMsg = messageSource.getMessage("appliance.delete.success", null, locale);
            redirectAttributes.addFlashAttribute("success", successMsg);

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            String errorMsg = messageSource.getMessage("appliance.delete.error.integrity", null, locale);
            redirectAttributes.addFlashAttribute("error", errorMsg);

        } catch (Exception e) {
            Object[] args = {e.getMessage()};
            String errorMsg = messageSource.getMessage("appliance.delete.error.general", args, locale);
            redirectAttributes.addFlashAttribute("error", errorMsg);
        }
        return "redirect:/appliances";
    }

    @GetMapping("/category/{category}")
    public String filterByCategory(@PathVariable Category category, Model model) {
        model.addAttribute("appliances", applianceService.findByCategory(category));
        model.addAttribute("currentCategory", category);
        return "appliance/appliances";
    }
}
