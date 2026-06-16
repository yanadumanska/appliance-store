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

    @Query(value = "SELECT * FROM order_rows WHERE order_id = :orderId", nativeQuery = true)
    List<OrderRow> findByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT SUM(row.amount) FROM Orders o JOIN o.orderRowSet row WHERE o.id = :orderId")
    BigDecimal getTotalAmountForOrder(@Param("orderId") Long orderId);

    @Query("SELECT o FROM OrderRow o WHERE o.appliance.id = :applianceId")
    List<OrderRow> findByApplianceId(@Param("applianceId") Long applianceId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM order_rows WHERE order_id = :orderId", nativeQuery = true)
    void deleteByOrderId(@Param("orderId") Long orderId);
}
