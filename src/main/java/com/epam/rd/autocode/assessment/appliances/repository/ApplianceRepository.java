package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    List<Appliance> findByCategory(Category category);

    List<Appliance> findByPriceBetween(BigDecimal min, BigDecimal max);
}
