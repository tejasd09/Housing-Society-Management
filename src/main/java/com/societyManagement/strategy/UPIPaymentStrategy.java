package com.societyManagement.strategy;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;

public class UPIPaymentStrategy implements PaymentStrategy {

    private RazorpayClient razorpayClient;

    public UPIPaymentStrategy(RazorpayClient razorpayClient) {
        this.razorpayClient = razorpayClient;
    }

    @Override
    public JSONObject pay(int amount, String currency, String receipt) throws RazorpayException {
        JSONObject options = new JSONObject();
        options.put("amount", amount * 100); // In paisa
        options.put("currency", currency);
        options.put("receipt", receipt);
        options.put("payment_capture", true);

        return razorpayClient.orders.create(options).toJson();
    }
}
