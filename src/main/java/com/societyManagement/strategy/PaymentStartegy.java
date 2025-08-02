package com.societyManagement.strategy;

import com.razorpay.RazorpayException;
import org.json.JSONObject;

interface PaymentStrategy {
    JSONObject pay(int amount, String currency, String receipt) throws RazorpayException;
}
