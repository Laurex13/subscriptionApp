package com.subscription.subscriptionapi.entity;

import com.subscription.subscriptionapi.enums.ServiceType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plan extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServiceType serviceType;

    private Integer dataLimit; // optional

    @Column(nullable = false)
    private boolean active;

    @ManyToOne
    @JoinColumn(name = "operator_id", nullable = false)
    private Operator operator;
}
