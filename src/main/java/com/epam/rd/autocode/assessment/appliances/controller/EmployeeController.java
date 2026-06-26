package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listEmployees(Model model) {
        log.info("=== LISTING ALL EMPLOYEES ===");
        model.addAttribute("employees", employeeService.findAll());
        return "employee/employees";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        log.info("=== SHOWING CREATE FORM ===");
        model.addAttribute("employee", new Employee());
        return "employee/newEmployee";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createEmployee(@Valid @ModelAttribute("employee") Employee employee,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        log.info("=== CREATING EMPLOYEE: {} ===", employee.getEmail());

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors: {}", bindingResult.getAllErrors());
            return "employee/newEmployee";
        }

        try {
            employee.setRole(Role.ROLE_EMPLOYEE);

            if (employee.getPassword() != null && !employee.getPassword().isEmpty()) {
                employee.setPassword(passwordEncoder.encode(employee.getPassword()));
            }

            employeeService.save(employee);
            log.info("Employee created successfully: {}", employee.getEmail());
            redirectAttributes.addFlashAttribute("success", "Employee created successfully!");
        } catch (Exception e) {
            log.error("Error creating employee: ", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create employee: " + e.getMessage());
        }
        return "redirect:/employees";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        log.info("=== SHOWING EDIT FORM FOR ID: {} ===", id);

        Employee employee = employeeService.findById(id);
        if (employee == null) {
            log.warn("Employee with id {} not found!", id);
            return "redirect:/employees";
        }

        log.info("Employee found: {} - {}", employee.getId(), employee.getName());
        model.addAttribute("employee", employee);
        return "employee/newEmployee";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateEmployee(@PathVariable Long id,
                                 @Valid @ModelAttribute Employee employee,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        log.info("=== UPDATING EMPLOYEE ID: {} ===", id);

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors: {}", bindingResult.getAllErrors());
            return "employee/newEmployee";
        }

        try {
            Employee existingEmployee = employeeService.findById(id);
            if (existingEmployee == null) {
                log.warn("Employee with id {} not found!", id);
                redirectAttributes.addFlashAttribute("error", "Employee not found!");
                return "redirect:/employees";
            }
            existingEmployee.setName(employee.getName());
            existingEmployee.setDepartment(employee.getDepartment());

            employeeService.update(id, existingEmployee);
            log.info("Employee updated successfully: {}", existingEmployee.getEmail());
            redirectAttributes.addFlashAttribute("success", "Employee updated successfully!");
        } catch (Exception e) {
            log.error("Error updating employee: ", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update employee: " + e.getMessage());
        }
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("=== DELETING EMPLOYEE ID: {} ===", id);

        try {
            employeeService.delete(id);
            log.info("Employee deleted successfully: {}", id);
            redirectAttributes.addFlashAttribute("success", "Employee deleted successfully!");
        } catch (Exception e) {
            log.error("Error deleting employee: ", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete employee: " + e.getMessage());
        }
        return "redirect:/employees";
    }
}
