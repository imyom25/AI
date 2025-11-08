package com.example.mcp.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountSummary {
    private String accountId;
    private double salary;
    private double averageBalance;
    private int creditScore;
}