package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<Employee> findAll() {
        log.debug("Fetching all employees");

        List<User> users = userRepository.findByRole(Role.ROLE_EMPLOYEE);
        List<Employee> employees = new ArrayList<>();

        for (User user : users) {
            Employee employee = employeeRepository.findById(user.getId()).orElse(null);
            if (employee == null) {
                employee = new Employee();
                employee.setId(user.getId());
                employee.setEmail(user.getEmail());
                employee.setName(user.getName());
                employee.setPassword(user.getPassword());
                employee.setRole(user.getRole());
                employee.setDepartment("N/A");
                log.warn("Employee {} exists in users but not in employees. Displaying with default department.", user.getEmail());
            }
            employees.add(employee);
        }

        log.info("Found {} employees", employees.size());
        return employees;
    }

    @Override
    public Employee findById(Long id) {
        log.debug("Fetching employee by id: {}", id);

        Employee employee = employeeRepository.findById(id).orElse(null);
        if (employee == null) {
            User user = userRepository.findById(id).orElse(null);
            if (user != null && user.getRole() == Role.ROLE_EMPLOYEE) {
                employee = new Employee();
                employee.setId(user.getId());
                employee.setEmail(user.getEmail());
                employee.setName(user.getName());
                employee.setPassword(user.getPassword());
                employee.setRole(user.getRole());
                employee.setDepartment("N/A");
                log.warn("Employee found in users but not in employees. Returning with default department.");
            }
        }
        return employee;
    }

    @Override
    @Transactional
    public Employee save(Employee employee) {
        log.info("Saving employee: {}", employee.getEmail());

        if (employee.getRole() == null) {
            employee.setRole(Role.ROLE_EMPLOYEE);
        }

        User existingUser = userRepository.findByEmail(employee.getEmail()).orElse(null);
        if (existingUser != null) {
            existingUser.setName(employee.getName());
            existingUser.setPassword(employee.getPassword());
            userRepository.save(existingUser);

            Employee existingEmployee = employeeRepository.findById(existingUser.getId()).orElse(null);
            if (existingEmployee == null) {
                existingEmployee = new Employee();
                existingEmployee.setId(existingUser.getId());
                existingEmployee.setEmail(existingUser.getEmail());
                existingEmployee.setName(existingUser.getName());
                existingEmployee.setPassword(existingUser.getPassword());
                existingEmployee.setRole(existingUser.getRole());
            }
            existingEmployee.setDepartment(employee.getDepartment());
            return employeeRepository.save(existingEmployee);
        } else {
            if (employee.getPassword() == null || employee.getPassword().isEmpty()) {
                employee.setPassword("password123");
            }
            User savedUser = userRepository.save(employee);
            employee.setId(savedUser.getId());
            return employeeRepository.save(employee);
        }
    }

    @Override
    @Transactional
    public Employee update(Long id, Employee employee) {
        log.info("Updating employee with id: {}", id);

        Employee existingEmployee = employeeRepository.findById(id).orElse(null);

        if (existingEmployee == null) {
            User user = userRepository.findById(id).orElse(null);
            if (user != null && user.getRole() == Role.ROLE_EMPLOYEE) {
                existingEmployee = new Employee();
                existingEmployee.setId(user.getId());
                existingEmployee.setEmail(user.getEmail());
                existingEmployee.setName(user.getName());
                existingEmployee.setPassword(user.getPassword());
                existingEmployee.setRole(user.getRole());
                existingEmployee.setDepartment(employee.getDepartment() != null ? employee.getDepartment() : "N/A");
                return employeeRepository.save(existingEmployee);
            } else {
                throw new RuntimeException("Employee not found with id: " + id);
            }
        }

        existingEmployee.setName(employee.getName());
        existingEmployee.setDepartment(employee.getDepartment());

        return employeeRepository.save(existingEmployee);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting employee with id: {}", id);
        employeeRepository.deleteById(id);
        userRepository.deleteById(id);
    }
}
