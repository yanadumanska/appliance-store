package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
    Optional<Manufacturer> findByName(String name);

    @Query("SELECT m FROM Manufacturer m ORDER BY m.name")
    List<Manufacturer> findAllOrderedByName();

    @Query("SELECT m FROM Manufacturer m WHERE m.name LIKE %:keyword%")
    List<Manufacturer> searchByName(@Param("keyword") String keyword);
}
