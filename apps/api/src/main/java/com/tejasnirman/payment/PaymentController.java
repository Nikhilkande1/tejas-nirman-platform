package com.tejasnirman.payment;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/payments/gateway-status")
    public ApiResponse<PaymentDtos.PaymentGatewayStatusView> getGatewayStatus() {
        return ApiResponse.ok(paymentService.getGatewayStatus());
    }

    @GetMapping("/my/payments")
    public ApiResponse<List<PaymentDtos.PaymentOrderView>> listMyPayments(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ApiResponse.ok(paymentService.listCustomerPaymentOrders(user.userId()));
    }

    @GetMapping("/orgs/{orgId}/payments")
    public ApiResponse<List<PaymentDtos.PaymentOrderView>> listOrgPayments(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId
    ) {
        return ApiResponse.ok(paymentService.listOrgPaymentOrders(user.userId(), orgId));
    }

    @PostMapping("/orgs/{orgId}/payments/orders")
    public ResponseEntity<ApiResponse<PaymentDtos.PaymentOrderView>> createPaymentOrder(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orgId,
            @Valid @RequestBody PaymentDtos.CreatePaymentOrderRequest req,
            HttpServletRequest httpReq
    ) {
        var created = paymentService.createPaymentOrder(user.userId(), user.email(), orgId, req, httpReq.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/payments/webhook/{provider}")
    public ApiResponse<PaymentDtos.PaymentOrderView> handleWebhook(
            @PathVariable String provider,
            @RequestHeader(value = "X-TN-Webhook-Signature", required = false) String signature,
            @Valid @RequestBody PaymentDtos.PaymentWebhookRequest req,
            HttpServletRequest httpReq
    ) {
        return ApiResponse.ok(paymentService.processWebhook(provider, signature, req, httpReq.getRemoteAddr()));
    }
}
