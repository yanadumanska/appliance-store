package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @InjectMocks
    private ApplianceServiceImpl applianceService;

    @Test
    void testFindById() {
        Appliance appliance = new Appliance();
        appliance.setId(1L);
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance));

        Appliance result = applianceService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(applianceRepository, times(1)).findById(1L);
    }

    @Test
    void testDelete() {
        doNothing().when(applianceRepository).deleteById(1L);
        applianceService.delete(1L);
        verify(applianceRepository, times(1)).deleteById(1L);
    }
}
