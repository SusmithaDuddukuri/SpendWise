package com.spendwise.dto;

import com.spendwise.entity.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank @Size(max = 80)
    private String name;
    private String icon = "bi-tag";
    private String color = "#6366f1";
    private TransactionType type = TransactionType.EXPENSE;
}
