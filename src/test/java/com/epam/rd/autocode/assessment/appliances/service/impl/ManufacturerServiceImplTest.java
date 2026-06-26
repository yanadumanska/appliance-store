package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @InjectMocks
    private ManufacturerServiceImpl manufacturerService;

    @Test
    void findAllOrderedByName_ShouldReturnSortedList() {
        Manufacturer m1 = new Manufacturer(1L, "Apple");
        Manufacturer m2 = new Manufacturer(2L, "Bosch");
        when(manufacturerRepository.findAllOrderedByName()).thenReturn(Arrays.asList(m1, m2));

        List<Manufacturer> result = manufacturerService.findAllOrderedByName();

        assertEquals(2, result.size());
        assertEquals("Apple", result.get(0).getName());
        verify(manufacturerRepository, times(1)).findAllOrderedByName();
    }

    @Test
    void delete_ShouldCallRepository() {
        manufacturerService.delete(1L);
        verify(manufacturerRepository, times(1)).deleteById(1L);
    }
}
