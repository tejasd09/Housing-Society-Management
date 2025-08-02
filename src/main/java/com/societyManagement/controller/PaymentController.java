package com.societyManagement.controller;

import com.razorpay.RazorpayException;
import com.societyManagement.service.PaymentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/pay")
    public ResponseEntity<String> makePayment(@RequestParam String flatType, @RequestParam String method) {
        try {
            JSONObject response = paymentService.makePayment(flatType, method);
            return ResponseEntity.ok(response.toString());
        } catch (RazorpayException e) {
            return ResponseEntity.status(500).body("Payment failed: " + e.getMessage());
        }
    }
}
