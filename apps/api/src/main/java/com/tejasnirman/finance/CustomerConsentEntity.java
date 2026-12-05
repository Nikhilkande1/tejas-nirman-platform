package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer_consents")
public class CustomerConsentEntity {
    @Id
    private UUID id;
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "subject_email", nullable = false, length = 180)
    private String subjectEmail;
    @Column(name = "consent_purpose", nullable = false, length = 120)
    private String consentPurpose;
    @Column(name = "consent_version", nullable = false, length = 32)
    private String consentVersion;
    @Column(name = "consent_granted", nullable = false)
    private boolean consentGranted;
    @Column(name = "consent_text", nullable = false, columnDefinition = "TEXT")
    private String consentText;
    @Column(name = "source_ip", length = 64)
    private String sourceIp;
    @Column(name = "granted_at", nullable = false)
    private OffsetDateTime grantedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getSubjectEmail() { return subjectEmail; }
    public void setSubjectEmail(String subjectEmail) { this.subjectEmail = subjectEmail; }
    public String getConsentPurpose() { return consentPurpose; }
    public void setConsentPurpose(String consentPurpose) { this.consentPurpose = consentPurpose; }
    public String getConsentVersion() { return consentVersion; }
    public void setConsentVersion(String consentVersion) { this.consentVersion = consentVersion; }
    public boolean isConsentGranted() { return consentGranted; }
    public void setConsentGranted(boolean consentGranted) { this.consentGranted = consentGranted; }
    public String getConsentText() { return consentText; }
    public void setConsentText(String consentText) { this.consentText = consentText; }
    public String getSourceIp() { return sourceIp; }
    public void setSourceIp(String sourceIp) { this.sourceIp = sourceIp; }
    public OffsetDateTime getGrantedAt() { return grantedAt; }
    public void setGrantedAt(OffsetDateTime grantedAt) { this.grantedAt = grantedAt; }
}
