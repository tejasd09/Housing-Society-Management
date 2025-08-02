package com.societyManagement.strategy;

import com.razorpay.RazorpayException;
import org.json.JSONObject;

public class PaymentContext {

    private PaymentStrategy strategy;

    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public JSONObject executeStrategy(int amount, String currency, String receipt) throws RazorpayException {
        return strategy.pay(amount, currency, receipt);
    }
}
