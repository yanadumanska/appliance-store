package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {
    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "order/orders";
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String listPendingOrders(Model model) {
        model.addAttribute("orders", orderService.findPendingOrders());
        return "order/pending";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("order", new Orders());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("appliances", applianceService.findAll());
        return "order/newOrder";
    }

    @PostMapping("/create")
    public String createOrder(@ModelAttribute Orders order,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.save(order);
            redirectAttributes.addFlashAttribute("success", "Order created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create order: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    @GetMapping("/view/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        Orders order = orderService.findById(id);
        if (order == null) {
            return "redirect:/orders";
        }
        model.addAttribute("order", order);
        return "order/editOrder";
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String approveOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.approveOrder(id);
            redirectAttributes.addFlashAttribute("success", "Order approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to approve order: " + e.getMessage());
        }
        return "redirect:/orders/pending";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Order deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete order: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/add-row")
    public String addOrderRow(@PathVariable Long id,
                              @RequestParam Long applianceId,
                              @RequestParam Long quantity,
                              RedirectAttributes redirectAttributes) {
        try {
            OrderRow orderRow = new OrderRow();
            orderRow.setAppliance(applianceService.findById(applianceId));
            orderRow.setNumber(quantity);
            orderService.addOrderRow(id, orderRow);
            redirectAttributes.addFlashAttribute("success", "Item added to order!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add item: " + e.getMessage());
        }
        return "redirect:/orders/view/" + id;
    }

    @GetMapping("/{id}/remove-row/{rowId}")
    public String removeOrderRow(@PathVariable Long id,
                                 @PathVariable Long rowId,
                                 RedirectAttributes redirectAttributes) {
        try {
            orderService.removeOrderRow(id, rowId);
            redirectAttributes.addFlashAttribute("success", "Item removed from order!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to remove item: " + e.getMessage());
        }
        return "redirect:/orders/view/" + id;
    }
    @GetMapping("/add-products/{id}")
    public String showAddProductsForm(@PathVariable Long id, Model model) {
        Orders order = orderService.findById(id);
        if (order == null) {
            return "redirect:/orders";
        }
        model.addAttribute("orderId", id);
        model.addAttribute("appliances", applianceService.findAll());
        return "order/choiceAppliance";
    }
}
