package com.wipro.payment_ms.controller;

import com.wipro.payment_ms.dto.PaymentRequest;
import com.wipro.payment_ms.dto.PaymentResponse;
import com.wipro.payment_ms.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Controller", description = "Payment processing and management")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @Operation(summary = "Process payment for a booking")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment processed successfully"),
        @ApiResponse(responseCode = "400", description = "Payment failed")
    })
//    @PostMapping("/process")
//    public ResponseEntity<PaymentResponse> processPayment(
//            @RequestBody PaymentRequest request) {
//        logger.info("Payment request received for booking: {}", request.getBookingId());
//        PaymentResponse response = paymentService.processPayment(request);
//        if (response.getPaymentStatus().equals("SUCCESS")) {
//            return ResponseEntity.ok(response);
//        }
//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//    }
    
    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        logger.info("Payment request received for booking: {}", request.getBookingId());
        PaymentResponse response = paymentService.processPayment(request);

        // ✅ Always return 200 - let frontend read paymentStatus field
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get payment by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment found"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId) {
        PaymentResponse response = paymentService.getPaymentById(paymentId);
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }

    @Operation(summary = "Get payments by booking ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payments found"),
        @ApiResponse(responseCode = "404", description = "No payments found")
    })
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByBookingId(
            @PathVariable Long bookingId) {
        List<PaymentResponse> list = paymentService.getPaymentsByBookingId(bookingId);
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "Get payments by user ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payments found"),
        @ApiResponse(responseCode = "404", description = "No payments found")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByUserId(
            @PathVariable Long userId) {
        List<PaymentResponse> list = paymentService.getPaymentsByUserId(userId);
        if (list.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(list);
    }
}