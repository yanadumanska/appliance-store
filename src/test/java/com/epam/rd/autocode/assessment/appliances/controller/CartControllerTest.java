package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.config.JwtTokenProvider;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@AutoConfigureMockMvc(addFilters = false)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @WithMockUser
    void testAddToCart_Success() throws Exception {
        Appliance appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("Toaster");
        appliance.setPrice(new BigDecimal("50.00"));

        when(applianceService.findById(1L)).thenReturn(appliance);

        mockMvc.perform(post("/cart/add/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    @WithMockUser
    void testViewCart_WithItems() throws Exception {
        Map<Long, CartController.CartItem> cart = new LinkedHashMap<>();
        CartController.CartItem item = new CartController.CartItem();
        item.setProductId(1L);
        item.setPrice(new BigDecimal("50.00"));
        item.setQuantity(2);
        cart.put(1L, item);

        mockMvc.perform(get("/cart").sessionAttr("cart", cart))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("cartItems"))
                .andExpect(model().attribute("cartTotal", new BigDecimal("100.00")));
    }

    @Test
    @WithMockUser
    void testUpdateQuantity() throws Exception {
        Map<Long, CartController.CartItem> cart = new LinkedHashMap<>();
        CartController.CartItem item = new CartController.CartItem();
        item.setQuantity(1);
        cart.put(1L, item);

        mockMvc.perform(post("/cart/update/1")
                        .sessionAttr("cart", cart)
                        .param("quantity", "5")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser
    void testRemoveFromCart() throws Exception {
        Map<Long, CartController.CartItem> cart = new LinkedHashMap<>();
        cart.put(1L, new CartController.CartItem());

        mockMvc.perform(post("/cart/remove/1")
                        .sessionAttr("cart", cart)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }
}
