package com.wipro.payment_ms.service;

import com.wipro.payment_ms.dto.PaymentRequest;
import com.wipro.payment_ms.dto.PaymentResponse;
import java.util.List;

public interface PaymentService {
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse getPaymentById(Long paymentId);
    List<PaymentResponse> getPaymentsByBookingId(Long bookingId);
    List<PaymentResponse> getPaymentsByUserId(Long userId);
}