package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;

import java.util.List;

public interface ManufacturerService {
    List<Manufacturer> findAll();
    Manufacturer findById(Long id);
    Manufacturer save(Manufacturer manufacturer);
    Manufacturer update(Long id, Manufacturer manufacturer);
    void delete(Long id);
    Manufacturer findByName(String name);
    List<Manufacturer> findAllOrderedByName();
    List<Manufacturer> searchByName(String keyword);
}
