package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    Page<Appliance> findAllPaginated(Pageable pageable);
    Page<Appliance> searchByName(String name, Pageable pageable);
    Page<Appliance> searchByCategory(Category category, Pageable pageable);
    Page<Appliance> searchByNameAndCategory(String name, Category category, Pageable pageable);
    Page<Appliance> searchByPriceRange(BigDecimal min, BigDecimal max, Pageable pageable);

    Page<Appliance> searchByNameAndCategoryAndPriceRange(String name, Category category,
                                                         BigDecimal minPrice, BigDecimal maxPrice,
                                                         Pageable pageable);
    Page<Appliance> searchByCategoryAndPriceRange(Category category,
                                                  BigDecimal minPrice, BigDecimal maxPrice,
                                                  Pageable pageable);
    Page<Appliance> searchByNameAndPriceRange(String name,
                                              BigDecimal minPrice, BigDecimal maxPrice,
                                              Pageable pageable);
}
