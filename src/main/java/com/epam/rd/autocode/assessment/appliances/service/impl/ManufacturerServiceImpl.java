package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;

    @Override
    public List<Manufacturer> findAll() {
        log.debug("Fetching all manufacturers");
        return manufacturerRepository.findAll();
    }

    @Override
    public Manufacturer findById(Long id) {
        log.debug("Fetching manufacturer by id: {}", id);
        return manufacturerRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Manufacturer save(Manufacturer manufacturer) {
        log.info("Saving manufacturer: {}", manufacturer.getName());
        return manufacturerRepository.save(manufacturer);
    }

    @Override
    @Transactional
    public Manufacturer update(Long id, Manufacturer manufacturer) {
        log.info("Updating manufacturer with id: {}", id);
        manufacturer.setId(id);
        return manufacturerRepository.save(manufacturer);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting manufacturer with id: {}", id);
        manufacturerRepository.deleteById(id);
    }

    @Override
    public Manufacturer findByName(String name) {
        log.debug("Fetching manufacturer by name: {}", name);
        return manufacturerRepository.findByName(name).orElse(null);
    }

    @Override
    public List<Manufacturer> findAllOrderedByName() {
        log.debug("Fetching all manufacturers ordered by name");
        return manufacturerRepository.findAllOrderedByName();
    }

    @Override
    public List<Manufacturer> searchByName(String keyword) {
        log.debug("Searching manufacturers by keyword: {}", keyword);
        return manufacturerRepository.searchByName(keyword);
    }
}
