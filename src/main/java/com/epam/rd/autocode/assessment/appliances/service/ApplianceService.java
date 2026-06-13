package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;

import java.math.BigDecimal;
import java.util.List;

public interface ApplianceService {
    List<Appliance> findAll();
    Appliance findById(Long id);
    Appliance save(Appliance appliance);
    Appliance update(Long id, Appliance appliance);
    void delete(Long id);
    List<Appliance> findByCategory(Category category);
    List<Appliance> findByPriceRange(BigDecimal min, BigDecimal max);
}
