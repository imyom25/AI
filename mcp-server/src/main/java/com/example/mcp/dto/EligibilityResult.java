package com.example.mcp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EligibilityResult {
    private boolean eligible;
    private double approvedAmount;
    private double interestRate;
    private String reason;
}