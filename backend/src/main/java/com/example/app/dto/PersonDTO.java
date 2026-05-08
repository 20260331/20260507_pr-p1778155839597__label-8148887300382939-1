package com.example.app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonDTO {
    
    private Long id;
    private String name;
    private String gender;
    private String idCard;
    private String queryCount;
    private String category;
    private BigDecimal baseQualification;
    private String creditMultiplier;
    private BigDecimal expectedRate;
}
