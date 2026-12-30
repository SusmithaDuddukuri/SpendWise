package com.spendwise.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProfileUpdateRequest {
    @Size(max = 80)
    private String fullName;
    private String currency;
    private BigDecimal monthlyIncomeGoal;
}
