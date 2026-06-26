package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrdersRepository ordersRepository;
    @Mock
    private ApplianceInOrderRepository orderRowRepository;
    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void addOrderRow_ShouldLinkRowToOrder() {
        Orders order = new Orders();
        order.setOrderRowSet(new HashSet<>());
        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderRow row = new OrderRow();
        when(orderRowRepository.save(any())).thenReturn(row);

        orderService.addOrderRow(1L, row);

        assertFalse(order.getOrderRowSet().isEmpty());
        verify(ordersRepository).save(order);
    }
}
