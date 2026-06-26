package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.config.JwtTokenProvider;
import com.epam.rd.autocode.assessment.appliances.config.LocaleFilter;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrdersController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrdersControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private OrderService orderService;
    @MockBean private ClientService clientService;
    @MockBean private EmployeeService employeeService;
    @MockBean private ApplianceService applianceService;

    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @WithMockUser(username = "user@test.com")
    void testCreateOrder_WithCartItems() throws Exception {
        Map<Long, CartController.CartItem> cart = new LinkedHashMap<>();
        CartController.CartItem item = new CartController.CartItem();
        item.setProductId(1L);
        cart.put(1L, item);

        when(clientService.findByEmail("user@test.com")).thenReturn(new Client());
        when(orderService.save(any())).thenReturn(new Orders(1L));

        mockMvc.perform(post("/orders/create")
                        .sessionAttr("cart", cart)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/view/1"));
    }
}
