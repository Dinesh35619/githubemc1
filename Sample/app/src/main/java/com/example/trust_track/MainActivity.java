package com.example.trust_track;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity implements PaymentResultListener {

    EditText amount;
    Button payBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Checkout.preload(getApplicationContext());

        amount = findViewById(R.id.amount);
        payBtn = findViewById(R.id.payBtn);

        payBtn.setOnClickListener(v -> {
            if (amount.getText().toString().isEmpty()) {
                Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            } else {
                startPayment();
            }
        });
    }

    private void startPayment() {

        Checkout checkout = new Checkout();

        // ✅ Only Key ID here
        checkout.setKeyID("rzp_test_SErGFGrnmnjM2e");

        try {
            JSONObject options = new JSONObject();
            options.put("name", "My App");
            options.put("description", "Test Payment");
            options.put("currency", "INR");

            // Convert rupees to paise
            int amt = Integer.parseInt(amount.getText().toString()) * 100;
            options.put("amount", amt);

            JSONObject prefill = new JSONObject();
            prefill.put("email", "mpanneerselvam971@gmail.com");
            prefill.put("contact", "9487261953");

            options.put("prefill", prefill);

            checkout.open(MainActivity.this, options);

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        Toast.makeText(this, "Payment Success: " + razorpayPaymentID, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onPaymentError(int code, String response) {
        Toast.makeText(this, "Payment Failed: " + response, Toast.LENGTH_LONG).show();
    }
}
