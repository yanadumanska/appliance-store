package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "clients")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=false)
public class Client extends User {
    private String card;

    public Client(Long id, String email, String name, String password, Role role, String card) {
        super(id, email, name, password, role);
        this.card = card;
    }
}
