package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Override
    @Transactional
    public Employee save(Employee employee) {
        if (employee.getName() == null || employee.getName().isBlank()) {
            employee.setName("Employee");
        }
        if (employee.getEmail() == null || employee.getEmail().isBlank()) {
            employee.setEmail("employee" + System.currentTimeMillis() + "@store.com");
        }
        if (employee.getPassword() == null || employee.getPassword().isBlank()) {
            employee.setPassword("password123");
        }

        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        employee.setRole(User.Role.ROLE_EMPLOYEE);

        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public Employee update(Long id, Employee updatedEmployee) {
        Employee existingEmployee = findById(id);
        existingEmployee.setDepartment(updatedEmployee.getDepartment());
        existingEmployee.setName(updatedEmployee.getName());
        existingEmployee.setEmail(updatedEmployee.getEmail());

        if (updatedEmployee.getPassword() != null && !updatedEmployee.getPassword().isBlank()) {
            existingEmployee.setPassword(passwordEncoder.encode(updatedEmployee.getPassword()));
        }

        return employeeRepository.save(existingEmployee);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        employeeRepository.deleteById(id);
    }
}
