package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {

    private final ManufacturerService manufacturerService;
    private final MessageSource messageSource;

    @GetMapping
    public String listManufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.findAllOrderedByName());
        return "manufacture/manufacturers";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("manufacturer", new Manufacturer());
        return "manufacture/newManufacturer";
    }

    @PostMapping("/create")
    public String createManufacturer(@ModelAttribute Manufacturer manufacturer,
                                     RedirectAttributes redirectAttributes) {
        try {
            manufacturerService.save(manufacturer);
            redirectAttributes.addFlashAttribute("success", "Manufacturer created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create manufacturer: " + e.getMessage());
        }
        return "redirect:/manufacturers";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Manufacturer manufacturer = manufacturerService.findById(id);
        if (manufacturer == null) {
            return "redirect:/manufacturers";
        }
        model.addAttribute("manufacturer", manufacturer);
        return "manufacture/newManufacturer";
    }

    @PostMapping("/edit/{id}")
    public String updateManufacturer(@PathVariable Long id,
                                     @ModelAttribute Manufacturer manufacturer,
                                     RedirectAttributes redirectAttributes) {
        try {
            manufacturerService.update(id, manufacturer);
            redirectAttributes.addFlashAttribute("success", "Manufacturer updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update manufacturer: " + e.getMessage());
        }
        return "redirect:/manufacturers";
    }

    @GetMapping("/delete/{id}")
    public String deleteManufacturer(@PathVariable Long id,
                                     RedirectAttributes redirectAttributes,
                                     Locale locale) {
        try {
            manufacturerService.delete(id);
            String successMsg = messageSource.getMessage("manufacturer.delete.success", null, locale);
            redirectAttributes.addFlashAttribute("success", successMsg);

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            String errorMsg = messageSource.getMessage("manufacturer.delete.error.integrity", null, locale);
            redirectAttributes.addFlashAttribute("error", errorMsg);

        } catch (Exception e) {
            Object[] args = {e.getMessage()};
            String errorMsg = messageSource.getMessage("manufacturer.delete.error.general", args, locale);
            redirectAttributes.addFlashAttribute("error", errorMsg);
        }
        return "redirect:/manufacturers";
    }
}
