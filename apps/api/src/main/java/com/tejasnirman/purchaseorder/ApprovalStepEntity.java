package com.tejasnirman.purchaseorder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "approval_steps")
public class ApprovalStepEntity {
    @Id
    private UUID id;

    @Column(name = "approval_request_id", nullable = false)
    private UUID approvalRequestId;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @Column(name = "approver_user_id")
    private UUID approverUserId;

    @Column(name = "delegated_from_user_id")
    private UUID delegatedFromUserId;

    @Column(nullable = false, length = 24)
    private String decision;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "decided_at")
    private OffsetDateTime decidedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getApprovalRequestId() { return approvalRequestId; }
    public void setApprovalRequestId(UUID approvalRequestId) { this.approvalRequestId = approvalRequestId; }
    public int getStepOrder() { return stepOrder; }
    public void setStepOrder(int stepOrder) { this.stepOrder = stepOrder; }
    public UUID getApproverUserId() { return approverUserId; }
    public void setApproverUserId(UUID approverUserId) { this.approverUserId = approverUserId; }
    public UUID getDelegatedFromUserId() { return delegatedFromUserId; }
    public void setDelegatedFromUserId(UUID delegatedFromUserId) { this.delegatedFromUserId = delegatedFromUserId; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public OffsetDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(OffsetDateTime decidedAt) { this.decidedAt = decidedAt; }
}
