package com.tejasnirman.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class PaymentDtos {
    private PaymentDtos() {}

    public record PaymentGatewayStatusView(
            String gatewayMode,
            boolean liveGatewayConfigured,
            boolean webhookSigningConfigured,
            String notice
    ) {}

    public record CreatePaymentOrderRequest(
            UUID projectId,
            UUID invoiceId,
            @DecimalMin("1.00") BigDecimal amountInr,
            @NotBlank @Size(min = 8, max = 120) String idempotencyKey,
            @NotBlank @Size(min = 3, max = 200) String purpose
    ) {}

    public record PaymentWebhookRequest(
            @NotBlank @Size(max = 120) String providerEventId,
            @NotBlank @Size(max = 40) String orderReference,
            @NotBlank @Pattern(regexp = "^(SUCCEEDED|FAILED|REFUNDED)$") String status,
            @DecimalMin("0.01") BigDecimal amountInr,
            @Size(max = 300) String reason
    ) {}

    public record PaymentTransactionView(
            UUID id,
            UUID paymentOrderId,
            String eventType,
            String providerEventId,
            String status,
            BigDecimal amountInr,
            boolean signatureVerified,
            String payloadSummary,
            OffsetDateTime createdAt
    ) {}

    public record PaymentOrderView(
            UUID id,
            String orderReference,
            UUID organizationId,
            UUID projectId,
            String projectCode,
            UUID invoiceId,
            String invoiceNumber,
            UUID customerUserId,
            String gatewayMode,
            String gatewayOrderId,
            String currency,
            BigDecimal amountInr,
            String status,
            String idempotencyKey,
            String purpose,
            String failureReason,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<PaymentTransactionView> transactions
    ) {}
}
