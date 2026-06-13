package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

public interface ApplianceInOrderRepository extends JpaRepository<OrderRow, Long> {
    List<OrderRow> findByOrderId(Long orderId);

    @Query("SELECT SUM(o.amount) FROM OrderRow o WHERE o.order.id = :orderId")
    BigDecimal getTotalAmountForOrder(@Param("orderId") Long orderId);

    @Query("SELECT o FROM OrderRow o WHERE o.appliance.id = :applianceId")
    List<OrderRow> findByApplianceId(@Param("applianceId") Long applianceId);

    @Modifying
    @Transactional
    @Query("DELETE FROM OrderRow o WHERE o.order.id = :orderId")
    void deleteByOrderId(@Param("orderId") Long orderId);
}
