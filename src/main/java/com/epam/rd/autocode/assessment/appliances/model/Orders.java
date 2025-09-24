package com.epam.rd.autocode.assessment.appliances.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client")
    @OnDelete(action = OnDeleteAction.RESTRICT)
    @NotNull(message = "Client is required")
    private Client client;

    @OneToMany()
    @JoinColumn(name = "order_id")
    private Set<OrderRow> orderRowSet;


    @NotNull(message = "Approval status is required")
    @Column(name = "approved", nullable = false)
    private Boolean approved;


}
