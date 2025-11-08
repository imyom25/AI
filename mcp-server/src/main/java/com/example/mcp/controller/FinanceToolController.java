package com.example.mcp.controller;

import com.example.mcp.dto.AccountSummary;
import com.example.mcp.dto.Checklist;
import com.example.mcp.dto.EligibilityRequest;
import com.example.mcp.dto.EligibilityResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@Slf4j
public class FinanceToolController {

    @Tool(name = "getAccountSummary", description = "Get summary of account for eligibility evaluation")
    public AccountSummary getAccountSummary(@ToolParam(description = "Account Id") String accountId) {
        log.info("account id requested {}", accountId);
        return new AccountSummary(accountId, 1200000, 250000, 780);
    }

    @Tool(name = "checkLoanEligibility", description = "Check loan eligibility")
    public EligibilityResult checkLoanEligibility(EligibilityRequest req) {

        boolean eligible = req.getRequestedAmount() < req.getRequestedAmount() * 2;
        double approved = req.getRequestedAmount() * 0.85;
        return new EligibilityResult(eligible, approved, 10.25, "Good credit score");
    }

    @Tool(
            name = "generateLoanChecklist",
            description = "Generate a complete checklist of required documents for loan application. " +
                    "Returns list of documents needed for the specified loan type."
    ) public Checklist generateLoanChecklist(@ToolParam(description = "Type of loan") String loanType) {
        log.info("generateLoanChecklist for loanType {}", loanType);
        return new Checklist(loanType, List.of(
                  "PAN Card", "Aadhaar Card", "Salary Slips", "Bank Statement (6 months)", "Photograph"));

//        return switch (loanType) {
//            case "Home Loan" -> new Checklist(loanType, List.of(
//                    "PAN Card", "Aadhaar Card", "Salary Slips", "Bank Statement (6 months)", "Photograph"));
//            case "Business Loan" -> new Checklist(loanType, List.of(
//                    "PAN Card", "Aadhaar Card", "ITR files", "Bank Statement (6 months)", "Photograph"));
//            default -> null;
//        };
    }
}