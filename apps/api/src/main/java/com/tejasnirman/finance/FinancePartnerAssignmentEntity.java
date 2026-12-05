package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "finance_partner_assignments")
public class FinancePartnerAssignmentEntity {
    @Id
    private UUID id;
    @Column(name = "loan_enquiry_id", nullable = false)
    private UUID loanEnquiryId;
    @Column(name = "finance_partner_id", nullable = false)
    private UUID financePartnerId;
    @Column(name = "assigned_to_user_id")
    private UUID assignedToUserId;
    @Column(name = "assigned_by_user_id")
    private UUID assignedByUserId;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @Column(name = "assigned_at", nullable = false)
    private OffsetDateTime assignedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getLoanEnquiryId() { return loanEnquiryId; }
    public void setLoanEnquiryId(UUID loanEnquiryId) { this.loanEnquiryId = loanEnquiryId; }
    public UUID getFinancePartnerId() { return financePartnerId; }
    public void setFinancePartnerId(UUID financePartnerId) { this.financePartnerId = financePartnerId; }
    public UUID getAssignedToUserId() { return assignedToUserId; }
    public void setAssignedToUserId(UUID assignedToUserId) { this.assignedToUserId = assignedToUserId; }
    public UUID getAssignedByUserId() { return assignedByUserId; }
    public void setAssignedByUserId(UUID assignedByUserId) { this.assignedByUserId = assignedByUserId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public OffsetDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(OffsetDateTime assignedAt) { this.assignedAt = assignedAt; }
}
