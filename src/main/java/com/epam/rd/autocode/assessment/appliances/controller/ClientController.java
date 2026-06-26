package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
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
@RequestMapping("/clients")
@RequiredArgsConstructor
@Slf4j
public class ClientController {
    private final ClientService clientService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listClients(Model model) {
        log.info("=== LISTING ALL CLIENTS ===");
        model.addAttribute("clients", clientService.findAll());
        return "client/clients";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        log.info("=== SHOWING CREATE FORM ===");
        model.addAttribute("client", new Client());
        return "client/newClient";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createClient(@Valid @ModelAttribute("client") Client client,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        log.info("=== CREATING CLIENT: {} ===", client.getEmail());

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors: {}", bindingResult.getAllErrors());
            return "client/newClient";
        }

        try {
            client.setRole(Role.ROLE_CLIENT);
            if (client.getPassword() != null && !client.getPassword().isEmpty()) {
                client.setPassword(passwordEncoder.encode(client.getPassword()));
            }
            clientService.save(client);
            log.info("Client created successfully: {}", client.getEmail());
            redirectAttributes.addFlashAttribute("success", "Client created successfully!");
        } catch (Exception e) {
            log.error("Error creating client: ", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create client: " + e.getMessage());
        }
        return "redirect:/clients";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        log.info("=== SHOWING EDIT FORM FOR ID: {} ===", id);

        Client client = clientService.findById(id);
        if (client == null) {
            log.warn("Client with id {} not found!", id);
            return "redirect:/clients";
        }

        log.info("Client found: {} - {}", client.getId(), client.getName());
        model.addAttribute("client", client);
        return "client/newClient";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateClient(@PathVariable Long id,
                               @Valid @ModelAttribute Client client,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        log.info("=== UPDATING CLIENT ID: {} ===", id);

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors: {}", bindingResult.getAllErrors());
            return "client/newClient";
        }

        try {
            Client existingClient = clientService.findById(id);
            if (existingClient == null) {
                log.warn("Client with id {} not found!", id);
                redirectAttributes.addFlashAttribute("error", "Client not found!");
                return "redirect:/clients";
            }

            existingClient.setName(client.getName());
            existingClient.setCard(client.getCard());

            clientService.update(id, existingClient);
            log.info("Client updated successfully: {}", existingClient.getEmail());
            redirectAttributes.addFlashAttribute("success", "Client updated successfully!");
        } catch (Exception e) {
            log.error("Error updating client: ", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update client: " + e.getMessage());
        }
        return "redirect:/clients";
    }

    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("=== DELETING CLIENT ID: {} ===", id);

        try {
            clientService.delete(id);
            log.info("Client deleted successfully: {}", id);
            redirectAttributes.addFlashAttribute("success", "Client deleted successfully!");
        } catch (Exception e) {
            log.error("Error deleting client: ", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete client: " + e.getMessage());
        }
        return "redirect:/clients";
    }
}
