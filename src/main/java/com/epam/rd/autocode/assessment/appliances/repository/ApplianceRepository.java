package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    List<Appliance> findByCategory(Category category);
    List<Appliance> findByPriceBetween(BigDecimal min, BigDecimal max);


    Page<Appliance> findAll(Pageable pageable);
    Page<Appliance> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Appliance> findByCategory(Category category, Pageable pageable);
    Page<Appliance> findByNameContainingIgnoreCaseAndCategory(String name, Category category, Pageable pageable);

    Page<Appliance> findByPriceBetween(BigDecimal min, BigDecimal max, Pageable pageable);
    Page<Appliance> findByNameContainingIgnoreCaseAndCategoryAndPriceBetween(
            String name, Category category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    Page<Appliance> findByCategoryAndPriceBetween(
            Category category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    Page<Appliance> findByNameContainingIgnoreCaseAndPriceBetween(
            String name, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);


    List<Appliance> findByNameContainingIgnoreCase(String name);
}
