package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void delete_ShouldRemoveFromBothRepositories() {
        Long id = 1L;
        employeeService.delete(id);

        verify(employeeRepository, times(1)).deleteById(id);
        verify(userRepository, times(1)).deleteById(id);
    }

    @Test
    void findById_ShouldReturnEmployee_WhenExistsInEmployeeRepo() {
        Employee emp = new Employee(1L, "e@test.com", "Name", "pass", Role.ROLE_EMPLOYEE, "IT");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(emp));

        Employee found = employeeService.findById(1L);
        assertNotNull(found);
        assertEquals("IT", found.getDepartment());
    }
}
