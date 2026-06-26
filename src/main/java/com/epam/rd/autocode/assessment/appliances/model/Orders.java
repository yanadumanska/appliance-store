package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Set<OrderRow> orderRowSet = new HashSet<>();

    private Boolean approved = false;

    public Orders(Long id, Client client, Employee employee, Set<OrderRow> orderRowSet, Boolean approved) {
        this.id = id;
        this.client = client;
        this.employee = employee;
        this.orderRowSet = orderRowSet;
        this.approved = approved;
    }
    public boolean isApproved() {
        return approved != null && approved;
    }

    public Orders(Long id) {
        this.id = id;
    }
    public BigDecimal getTotalAmount() {
        return orderRowSet.stream()
                .map(OrderRow::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
