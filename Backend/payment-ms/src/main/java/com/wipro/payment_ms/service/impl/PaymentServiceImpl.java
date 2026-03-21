package com.wipro.payment_ms.service.impl;

import com.wipro.payment_ms.dto.PaymentRequest;
import com.wipro.payment_ms.dto.PaymentResponse;
import com.wipro.payment_ms.entity.Payment;
import com.wipro.payment_ms.repository.PaymentRepo;
import com.wipro.payment_ms.service.PaymentService;
import com.wipro.payment_ms.util.AppConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Autowired
    private PaymentRepo paymentRepo;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment for booking: {}", request.getBookingId());

        Payment payment = new Payment();
        payment.setBookingId(request.getBookingId());
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMode(request.getPaymentMode());
        payment.setPaidAt(LocalDateTime.now());

        // ✅ Simple validation check
        String validationError = validatePayment(request);

        if (validationError != null) {
            // FAILED
            payment.setPaymentStatus(AppConstant.STATUS_FAILED);
            payment.setCardNumber(maskCardNumber(request.getCardNumber()));
            paymentRepo.save(payment);

            String resultMessage = request.getBookingId() + "," + AppConstant.STATUS_FAILED;
            kafkaTemplate.send("payment-result", resultMessage);
            logger.info("Payment FAILED for booking: {}", request.getBookingId());

            return mapToResponse(payment, "Payment failed. " + validationError);
        }

        // SUCCESS
        payment.setPaymentStatus(AppConstant.STATUS_SUCCESS);
        payment.setCardNumber(maskCardNumber(request.getCardNumber()));
        Payment saved = paymentRepo.save(payment);

        String resultMessage = request.getBookingId() + "," + AppConstant.STATUS_SUCCESS;
        kafkaTemplate.send("payment-result", resultMessage);
        logger.info("Payment SUCCESS for booking: {}", request.getBookingId());

        return mapToResponse(saved, "Payment successful.");
    }

    // ✅ THIS IS THE ONLY METHOD YOU NEED TO CHANGE
    private String validatePayment(PaymentRequest request) {

        String mode = request.getPaymentMode();

        // Check amount first - same for all modes
        if (request.getAmount() == null || request.getAmount() <= 0) {
            return "Invalid payment amount.";
        }

        // UPI validation
        if ("UPI".equals(mode)) {
            if (request.getUpiId() == null || request.getUpiId().isEmpty()) {
                return "UPI ID is required.";
            }
            if (!request.getUpiId().contains("@")) {
                return "UPI ID must contain @. Example: name@paytm";
            }
            return null; // UPI is valid
        }

        // DEBIT or CREDIT card validation
        if ("DEBIT".equals(mode) || "CREDIT".equals(mode)) {
            if (request.getCardNumber() == null ||
                request.getCardNumber().replaceAll("\\s", "").length() != 16) {
                return "Card number must be 16 digits.";
            }
            if (request.getCardExpiry() == null || !isExpiryValid(request.getCardExpiry())) {
                return "Card expiry date is invalid or expired.";
            }
            return null; // Card is valid
        }

        // Unknown payment mode
        return "Invalid payment mode selected.";
    }

    private boolean isExpiryValid(String expiry) {
        try {
            String[] parts   = expiry.split("/");
            int month        = Integer.parseInt(parts[0]);
            int year         = Integer.parseInt("20" + parts[1]);
            int currentYear  = LocalDateTime.now().getYear();
            int currentMonth = LocalDateTime.now().getMonthValue();

            if (year > currentYear) return true;
            if (year == currentYear && month >= currentMonth) return true;
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return "************" + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override
    public PaymentResponse getPaymentById(Long paymentId) {
        Optional<Payment> optional = paymentRepo.findById(paymentId);
        return optional.map(p -> mapToResponse(p, "Payment found.")).orElse(null);
    }

    @Override
    public List<PaymentResponse> getPaymentsByBookingId(Long bookingId) {
        return paymentRepo.findByBookingId(bookingId)
                .stream()
                .map(p -> mapToResponse(p, "Payment found."))
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepo.findByUserId(userId)
                .stream()
                .map(p -> mapToResponse(p, "Payment found."))
                .collect(Collectors.toList());
    }

    private PaymentResponse mapToResponse(Payment payment, String message) {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(payment.getId());
        response.setBookingId(payment.getBookingId());
        response.setUserId(payment.getUserId());
        response.setAmount(payment.getAmount());
        response.setPaymentMode(payment.getPaymentMode());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setMessage(message);
        response.setPaidAt(payment.getPaidAt());
        return response;
    }
}