package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;

    @Override
    public List<Appliance> findAll() {
        log.debug("Fetching all appliances");
        return applianceRepository.findAll();
    }

    @Override
    public Appliance findById(Long id) {
        log.debug("Fetching appliance by id: {}", id);
        return applianceRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Appliance save(Appliance appliance) {
        log.info("Saving appliance: {}", appliance.getName());
        return applianceRepository.save(appliance);
    }

    @Override
    @Transactional
    public Appliance update(Long id, Appliance appliance) {
        log.info("Updating appliance with id: {}", id);
        appliance.setId(id);
        return applianceRepository.save(appliance);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting appliance with id: {}", id);
        applianceRepository.deleteById(id);
    }

    @Override
    public List<Appliance> findByCategory(Category category) {
        log.debug("Fetching appliances by category: {}", category);
        return applianceRepository.findByCategory(category);
    }

    @Override
    public List<Appliance> findByPriceRange(BigDecimal min, BigDecimal max) {
        log.debug("Fetching appliances in price range: {} - {}", min, max);
        return applianceRepository.findByPriceBetween(min, max);
    }

    @Override
    public Page<Appliance> findAllPaginated(Pageable pageable) {
        log.debug("Fetching all appliances with pagination");
        return applianceRepository.findAll(pageable);
    }

    @Override
    public Page<Appliance> searchByName(String name, Pageable pageable) {
        log.debug("Searching appliances by name: {}", name);
        return applianceRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    @Override
    public Page<Appliance> searchByCategory(Category category, Pageable pageable) {
        log.debug("Searching appliances by category: {}", category);
        return applianceRepository.findByCategory(category, pageable);
    }

    @Override
    public Page<Appliance> searchByNameAndCategory(String name, Category category, Pageable pageable) {
        log.debug("Searching appliances by name: {} and category: {}", name, category);
        return applianceRepository.findByNameContainingIgnoreCaseAndCategory(name, category, pageable);
    }

    @Override
    public Page<Appliance> searchByPriceRange(BigDecimal min, BigDecimal max, Pageable pageable) {
        log.debug("Searching appliances by price range: {} - {}", min, max);
        return applianceRepository.findByPriceBetween(min, max, pageable);
    }

    @Override
    public Page<Appliance> searchByNameAndCategoryAndPriceRange(String name, Category category,
                                                                BigDecimal minPrice, BigDecimal maxPrice,
                                                                Pageable pageable) {
        log.debug("Searching by name: {}, category: {}, price: {} - {}", name, category, minPrice, maxPrice);
        return applianceRepository.findByNameContainingIgnoreCaseAndCategoryAndPriceBetween(
                name, category, minPrice, maxPrice, pageable);
    }

    @Override
    public Page<Appliance> searchByCategoryAndPriceRange(Category category,
                                                         BigDecimal minPrice, BigDecimal maxPrice,
                                                         Pageable pageable) {
        log.debug("Searching by category: {}, price: {} - {}", category, minPrice, maxPrice);
        return applianceRepository.findByCategoryAndPriceBetween(category, minPrice, maxPrice, pageable);
    }

    @Override
    public Page<Appliance> searchByNameAndPriceRange(String name,
                                                     BigDecimal minPrice, BigDecimal maxPrice,
                                                     Pageable pageable) {
        log.debug("Searching by name: {}, price: {} - {}", name, minPrice, maxPrice);
        return applianceRepository.findByNameContainingIgnoreCaseAndPriceBetween(
                name, minPrice, maxPrice, pageable);
    }
}
