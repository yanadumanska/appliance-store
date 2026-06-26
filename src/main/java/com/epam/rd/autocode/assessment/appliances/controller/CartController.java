package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final ApplianceService applianceService;

    @PostMapping("/add/{id}")
    @ResponseBody
    public Map<String, Object> addToCart(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Appliance appliance = applianceService.findById(id);
            if (appliance == null) {
                response.put("success", false);
                response.put("message", "Товар не знайдено");
                return response;
            }

            Map<Long, CartItem> cart = getCart(session);

            if (cart.containsKey(id)) {
                CartItem item = cart.get(id);
                item.setQuantity(item.getQuantity() + 1);
            } else {
                CartItem item = new CartItem();
                item.setProductId(id);
                item.setProductName(appliance.getName());
                item.setPrice(appliance.getPrice());
                item.setQuantity(1);
                cart.put(id, item);
            }

            response.put("success", true);
            response.put("count", cart.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, CartItem> cart = getCart(session);
        List<CartItem> items = new ArrayList<>(cart.values());

        model.addAttribute("cartItems", items);

        BigDecimal total = items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cartTotal", total);
        model.addAttribute("cartCount", items.size());

        return "cart";
    }

    @PostMapping("/update/{id}")
    @ResponseBody
    public Map<String, Object> updateQuantity(@PathVariable Long id,
                                              @RequestParam int quantity,
                                              HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<Long, CartItem> cart = getCart(session);
            if (quantity <= 0) {
                cart.remove(id);
            } else if (cart.containsKey(id)) {
                cart.get(id).setQuantity(quantity);
            }
            response.put("success", true);
            response.put("count", cart.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/remove/{id}")
    @ResponseBody
    public Map<String, Object> removeFromCart(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(id);
        response.put("success", true);
        response.put("count", cart.size());
        return response;
    }

    public static class CartItem {
        private Long productId;
        private String productName;
        private BigDecimal price;
        private int quantity;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
}
