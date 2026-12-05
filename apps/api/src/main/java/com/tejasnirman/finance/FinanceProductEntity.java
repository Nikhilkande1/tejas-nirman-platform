package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "finance_products")
public class FinanceProductEntity {
    @Id
    private UUID id;
    @Column(name = "finance_partner_id", nullable = false)
    private UUID financePartnerId;
    @Column(name = "loan_category", nullable = false, length = 48)
    private String loanCategory;
    @Column(name = "product_title", nullable = false, length = 180)
    private String productTitle;
    @Column(name = "indicative_rate_min", nullable = false, precision = 5, scale = 2)
    private BigDecimal indicativeRateMin;
    @Column(name = "indicative_rate_max", nullable = false, precision = 5, scale = 2)
    private BigDecimal indicativeRateMax;
    @Column(name = "max_tenure_years", nullable = false)
    private int maxTenureYears;
    @Column(name = "max_ltv_percent", nullable = false)
    private int maxLtvPercent;
    @Column(name = "eligibility_summary", nullable = false, columnDefinition = "TEXT")
    private String eligibilitySummary;
    @Column(name = "is_active", nullable = false)
    private boolean active;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getFinancePartnerId() { return financePartnerId; }
    public void setFinancePartnerId(UUID financePartnerId) { this.financePartnerId = financePartnerId; }
    public String getLoanCategory() { return loanCategory; }
    public void setLoanCategory(String loanCategory) { this.loanCategory = loanCategory; }
    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }
    public BigDecimal getIndicativeRateMin() { return indicativeRateMin; }
    public void setIndicativeRateMin(BigDecimal indicativeRateMin) { this.indicativeRateMin = indicativeRateMin; }
    public BigDecimal getIndicativeRateMax() { return indicativeRateMax; }
    public void setIndicativeRateMax(BigDecimal indicativeRateMax) { this.indicativeRateMax = indicativeRateMax; }
    public int getMaxTenureYears() { return maxTenureYears; }
    public void setMaxTenureYears(int maxTenureYears) { this.maxTenureYears = maxTenureYears; }
    public int getMaxLtvPercent() { return maxLtvPercent; }
    public void setMaxLtvPercent(int maxLtvPercent) { this.maxLtvPercent = maxLtvPercent; }
    public String getEligibilitySummary() { return eligibilitySummary; }
    public void setEligibilitySummary(String eligibilitySummary) { this.eligibilitySummary = eligibilitySummary; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
