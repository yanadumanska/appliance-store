package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface OrdersRepository extends JpaRepository<Orders, Long> {
    List<Orders> findByClient(Client client);
    List<Orders> findByApproved(Boolean approved);

    @Modifying
    @Transactional
    @Query("UPDATE Orders o SET o.approved = true WHERE o.id = :orderId")
    void approveOrder(@Param("orderId") Long orderId);
}
