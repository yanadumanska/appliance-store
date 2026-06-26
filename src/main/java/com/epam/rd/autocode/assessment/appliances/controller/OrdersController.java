package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        var client = clientService.findByEmail(email);
        List<Orders> orders;

        if (client != null) {
            orders = orderService.findOrdersByClientId(client.getId());
        } else {
            orders = orderService.findAll();
        }

        model.addAttribute("orders", orders);
        return "order/orders";
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String listPendingOrders(Model model) {
        model.addAttribute("orders", orderService.findPendingOrders());
        return "order/pending";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, HttpSession session) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        var client = clientService.findByEmail(email);

        if (client == null) {
            model.addAttribute("error", "Клієнта не знайдено");
            return "order/newOrder";
        }

        Map<Long, CartController.CartItem> cart = (Map<Long, CartController.CartItem>) session.getAttribute("cart");
        boolean hasCartItems = cart != null && !cart.isEmpty();

        model.addAttribute("client", client);
        model.addAttribute("order", new Orders());
        model.addAttribute("appliances", applianceService.findAll());
        model.addAttribute("hasCartItems", hasCartItems);
        model.addAttribute("cartItems", cart != null ? cart.values() : null);

        return "order/newOrder";
    }

    @PostMapping("/create")
    public String createOrder(@RequestParam(required = false) String address,
                              @RequestParam(required = false) String paymentMethod,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            var client = clientService.findByEmail(email);

            if (client == null) {
                redirectAttributes.addFlashAttribute("error", "Клієнта не знайдено");
                return "redirect:/orders";
            }

            Orders order = new Orders();
            order.setClient(client);
            order.setApproved(false);

            Orders savedOrder = orderService.save(order);

            Map<Long, CartController.CartItem> cart = (Map<Long, CartController.CartItem>) session.getAttribute("cart");
            if (cart != null && !cart.isEmpty()) {
                for (CartController.CartItem cartItem : cart.values()) {
                    OrderRow orderRow = new OrderRow();
                    var appliance = applianceService.findById(cartItem.getProductId());
                    if (appliance != null) {
                        orderRow.setAppliance(appliance);
                        orderRow.setNumber((long) cartItem.getQuantity());
                        orderRow.setAmount(appliance.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
                        orderService.addOrderRow(savedOrder.getId(), orderRow);
                    }
                }
                session.removeAttribute("cart");
            }

            redirectAttributes.addFlashAttribute("success", "Замовлення створено успішно!");
            return "redirect:/orders/view/" + savedOrder.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка створення замовлення: " + e.getMessage());
            return "redirect:/orders";
        }
    }

    @GetMapping("/view/{id}")
    public String viewOrder(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Orders order = orderService.findById(id);
        if (order == null) {
            return "redirect:/orders";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        var client = clientService.findByEmail(email);

        if (client != null && !order.getClient().getId().equals(client.getId())) {
            redirectAttributes.addFlashAttribute("error", "Ви не маєте прав переглядати це замовлення");
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("isPending", !order.isApproved());
        model.addAttribute("isAdminOrEmployee",
                auth.getAuthorities().stream().anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_EMPLOYEE")
                )
        );

        return "order/editOrder";
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public String approveOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.findById(id);
            if (order == null) {
                redirectAttributes.addFlashAttribute("error", "Замовлення не знайдено");
                return "redirect:/orders/pending";
            }

            if (order.isApproved()) {
                redirectAttributes.addFlashAttribute("error", "Замовлення вже підтверджено");
                return "redirect:/orders/pending";
            }

            orderService.approveOrder(id);
            redirectAttributes.addFlashAttribute("success", "Замовлення підтверджено успішно!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка підтвердження: " + e.getMessage());
        }
        return "redirect:/orders/pending";
    }

    @GetMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.findById(id);
            if (order == null) {
                redirectAttributes.addFlashAttribute("error", "Замовлення не знайдено");
                return "redirect:/orders";
            }

            if (order.isApproved()) {
                redirectAttributes.addFlashAttribute("error", "Не можна видалити підтверджене замовлення");
                return "redirect:/orders/view/" + id;
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            var client = clientService.findByEmail(email);

            if (client != null && !order.getClient().getId().equals(client.getId())) {
                redirectAttributes.addFlashAttribute("error", "Ви не маєте прав видаляти це замовлення");
                return "redirect:/orders";
            }

            orderService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Замовлення видалено!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка видалення: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/add-row/{id}")
    public String addOrderRow(@PathVariable Long id,
                              @RequestParam Long applianceId,
                              @RequestParam Long quantity,
                              RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.findById(id);
            if (order == null) {
                redirectAttributes.addFlashAttribute("error", "Замовлення не знайдено");
                return "redirect:/orders";
            }

            if (order.isApproved()) {
                redirectAttributes.addFlashAttribute("error", "Не можна змінювати підтверджене замовлення");
                return "redirect:/orders/view/" + id;
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            var client = clientService.findByEmail(email);

            boolean isOwner = client != null && order.getClient().getId().equals(client.getId());
            boolean isAdminOrEmployee = auth.getAuthorities().stream().anyMatch(a ->
                    a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_EMPLOYEE")
            );

            if (!isOwner && !isAdminOrEmployee) {
                redirectAttributes.addFlashAttribute("error", "Ви не маєте прав змінювати це замовлення");
                return "redirect:/orders";
            }

            OrderRow orderRow = new OrderRow();
            var appliance = applianceService.findById(applianceId);
            if (appliance == null) {
                redirectAttributes.addFlashAttribute("error", "Товар не знайдено");
                return "redirect:/orders/view/" + id;
            }

            orderRow.setAppliance(appliance);
            orderRow.setNumber(quantity);
            orderRow.setAmount(appliance.getPrice().multiply(new BigDecimal(quantity)));

            orderService.addOrderRow(id, orderRow);
            redirectAttributes.addFlashAttribute("success", "Товар додано до замовлення!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка додавання товару: " + e.getMessage());
        }
        return "redirect:/orders/view/" + id;
    }

    @GetMapping("/{id}/remove-row/{rowId}")
    public String removeOrderRow(@PathVariable Long id,
                                 @PathVariable Long rowId,
                                 RedirectAttributes redirectAttributes) {
        try {
            Orders order = orderService.findById(id);
            if (order == null) {
                redirectAttributes.addFlashAttribute("error", "Замовлення не знайдено");
                return "redirect:/orders";
            }

            if (order.isApproved()) {
                redirectAttributes.addFlashAttribute("error", "Не можна змінювати підтверджене замовлення");
                return "redirect:/orders/view/" + id;
            }

            orderService.removeOrderRow(id, rowId);
            redirectAttributes.addFlashAttribute("success", "Товар видалено з замовлення!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Помилка видалення: " + e.getMessage());
        }
        return "redirect:/orders/view/" + id;
    }

    @GetMapping("/add-products/{id}")
    public String showAddProductsForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Orders order = orderService.findById(id);
        if (order == null) {
            return "redirect:/orders";
        }

        if (order.isApproved()) {
            redirectAttributes.addFlashAttribute("error", "Не можна змінювати підтверджене замовлення");
            return "redirect:/orders/view/" + id;
        }

        model.addAttribute("orderId", id);
        model.addAttribute("appliances", applianceService.findAll());
        return "order/choiceAppliance";
    }
}
