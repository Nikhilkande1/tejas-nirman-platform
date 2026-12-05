package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_enquiry_status_history")
public class LoanEnquiryStatusHistoryEntity {
    @Id
    private UUID id;
    @Column(name = "loan_enquiry_id", nullable = false)
    private UUID loanEnquiryId;
    @Column(name = "from_status", length = 32)
    private String fromStatus;
    @Column(name = "to_status", nullable = false, length = 32)
    private String toStatus;
    @Column(name = "actor_user_id")
    private UUID actorUserId;
    @Column(name = "actor_email", length = 180)
    private String actorEmail;
    @Column(columnDefinition = "TEXT")
    private String note;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getLoanEnquiryId() { return loanEnquiryId; }
    public void setLoanEnquiryId(UUID loanEnquiryId) { this.loanEnquiryId = loanEnquiryId; }
    public String getFromStatus() { return fromStatus; }
    public void setFromStatus(String fromStatus) { this.fromStatus = fromStatus; }
    public String getToStatus() { return toStatus; }
    public void setToStatus(String toStatus) { this.toStatus = toStatus; }
    public UUID getActorUserId() { return actorUserId; }
    public void setActorUserId(UUID actorUserId) { this.actorUserId = actorUserId; }
    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
