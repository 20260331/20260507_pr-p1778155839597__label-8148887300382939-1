package com.example.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "person")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Person {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    @Column(name = "gender", length = 10)
    private String gender;
    
    @Column(name = "id_card", length = 18)
    private String idCard;
    
    @Column(name = "query_count", length = 20)
    private String queryCount;
    
    @Column(name = "category", length = 20)
    private String category;
    
    @Column(name = "base_qualification", precision = 18, scale = 2)
    private BigDecimal baseQualification;
    
    @Column(name = "credit_multiplier", length = 20)
    private String creditMultiplier;
    
    @Column(name = "expected_rate", precision = 10, scale = 4)
    private BigDecimal expectedRate;
}
