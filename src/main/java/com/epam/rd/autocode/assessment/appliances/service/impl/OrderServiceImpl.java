package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    private final ApplianceInOrderRepository orderRowRepository;
    private final ClientRepository clientRepository;

    @Override
    public List<Orders> findAll() {
        log.debug("Fetching all orders");
        return ordersRepository.findAll();
    }

    @Override
    public Orders findById(Long id) {
        log.debug("Fetching order by id: {}", id);
        return ordersRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Orders save(Orders order) {
        log.info("Saving order for client id: {}", order.getClient() != null ? order.getClient().getId() : null);
        order.setApproved(false);
        return ordersRepository.save(order);
    }

    @Override
    @Transactional
    public Orders update(Long id, Orders order) {
        log.info("Updating order with id: {}", id);
        order.setId(id);
        return ordersRepository.save(order);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting order with id: {}", id);
        ordersRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Orders approveOrder(Long id) {
        log.info("Approving order with id: {}", id);
        ordersRepository.approveOrder(id);
        return findById(id);
    }

    @Override
    public List<Orders> findPendingOrders() {
        log.debug("Fetching pending orders");
        return ordersRepository.findByApproved(false);
    }

    @Override
    public List<Orders> findOrdersByClientId(Long clientId) {
        log.debug("Fetching orders for client id: {}", clientId);
        Client client = clientRepository.findById(clientId).orElse(null);
        return client != null ? ordersRepository.findByClient(client) : List.of();
    }

    @Override
    @Transactional
    public OrderRow addOrderRow(Long orderId, OrderRow orderRow) {
        log.info("Adding order row to order id: {}", orderId);
        Orders order = findById(orderId);
        if (order != null) {
            OrderRow savedRow = orderRowRepository.save(orderRow);
            order.getOrderRowSet().add(savedRow);
            ordersRepository.save(order);
            return savedRow;
        }
        return null;
    }

    @Override
    @Transactional
    public void removeOrderRow(Long orderId, Long orderRowId) {
        log.info("Removing order row {} from order {}", orderRowId, orderId);
        orderRowRepository.deleteById(orderRowId);
    }
}
