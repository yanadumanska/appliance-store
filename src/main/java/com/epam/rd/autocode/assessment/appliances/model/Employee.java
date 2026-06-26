package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Employee extends User {

    private String department;

    public Employee(Long id, String email, String name, String password, Role role, String department) {
        super(id, email, name, password, role);
        this.department = department;
    }
}
