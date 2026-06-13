package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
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
}
