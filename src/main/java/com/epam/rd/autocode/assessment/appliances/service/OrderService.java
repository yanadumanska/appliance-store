package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;

import java.util.List;

public interface OrderService {
    List<Orders> findAll();
    Orders findById(Long id);
    Orders save(Orders order);
    Orders update(Long id, Orders order);
    void delete(Long id);
    Orders approveOrder(Long id);
    List<Orders> findPendingOrders();
    List<Orders> findOrdersByClientId(Long clientId);
    OrderRow addOrderRow(Long orderId, OrderRow orderRow);
    void removeOrderRow(Long orderId, Long orderRowId);
}
