package com.societyManagement.service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.societyManagement.strategy.CardPaymentStrategy;
import com.societyManagement.strategy.PaymentContext;
import com.societyManagement.strategy.UPIPaymentStrategy;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Value("${razorpay.key}")
    private String razorpayKey;

    @Value("${razorpay.secret}")
    private String razorpaySecret;

    public JSONObject makePayment(String flatType, String method) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(razorpayKey, razorpaySecret);

        int amount = 0;
        if ("2BHK".equalsIgnoreCase(flatType)) {
            amount = 13000;
        } else if ("3BHK".equalsIgnoreCase(flatType)) {
            amount = 20000;
        }

        PaymentContext context = new PaymentContext();

        if ("UPI".equalsIgnoreCase(method)) {
            context.setStrategy(new UPIPaymentStrategy(razorpayClient));
        } else if ("CARD".equalsIgnoreCase(method)) {
            context.setStrategy(new CardPaymentStrategy(razorpayClient));
        } else {
            throw new IllegalArgumentException("Invalid payment method");
        }

        return context.executeStrategy(amount, "INR", "rent_receipt_" + System.currentTimeMillis());
    }
}
