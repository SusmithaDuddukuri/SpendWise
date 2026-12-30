package com.spendwise.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.YearMonth;

@Data
public class BudgetRequest {
    @NotNull
    @Min(2020)
    @Max(2100)
    private Integer year = YearMonth.now().getYear();

    @NotNull
    @Min(1)
    @Max(12)
    private Integer month = YearMonth.now().getMonthValue();

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    private BigDecimal amount;

    private Long categoryId;

    private String notes;
}
