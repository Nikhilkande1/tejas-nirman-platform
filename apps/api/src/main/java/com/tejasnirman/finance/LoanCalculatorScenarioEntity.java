package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_calculator_scenarios")
public class LoanCalculatorScenarioEntity {
    @Id
    private UUID id;
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "principal_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal principalInr;
    @Column(name = "annual_interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;
    @Column(name = "tenure_years", nullable = false)
    private int tenureYears;
    @Column(name = "monthly_emi_inr", nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyEmiInr;
    @Column(name = "total_interest_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalInterestInr;
    @Column(name = "total_repayment_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalRepaymentInr;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public BigDecimal getPrincipalInr() { return principalInr; }
    public void setPrincipalInr(BigDecimal principalInr) { this.principalInr = principalInr; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(BigDecimal annualInterestRate) { this.annualInterestRate = annualInterestRate; }
    public int getTenureYears() { return tenureYears; }
    public void setTenureYears(int tenureYears) { this.tenureYears = tenureYears; }
    public BigDecimal getMonthlyEmiInr() { return monthlyEmiInr; }
    public void setMonthlyEmiInr(BigDecimal monthlyEmiInr) { this.monthlyEmiInr = monthlyEmiInr; }
    public BigDecimal getTotalInterestInr() { return totalInterestInr; }
    public void setTotalInterestInr(BigDecimal totalInterestInr) { this.totalInterestInr = totalInterestInr; }
    public BigDecimal getTotalRepaymentInr() { return totalRepaymentInr; }
    public void setTotalRepaymentInr(BigDecimal totalRepaymentInr) { this.totalRepaymentInr = totalRepaymentInr; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
