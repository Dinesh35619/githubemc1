package com.example.trust_track;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity implements PaymentResultListener {

    EditText amount;
    Button payBtn;
    TextView textUserName;

    Preferences preferences;
    String userId, userName, userEmail = "", userPhone = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Checkout.preload(getApplicationContext());

        amount = findViewById(R.id.amount);
        payBtn = findViewById(R.id.payBtn);
        textUserName = findViewById(R.id.textUserName);

        preferences = new Preferences(this);

        userId = preferences.getUserId();

        if (userId == null) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            payBtn.setEnabled(false);
            return;
        }

        payBtn.setEnabled(false); // 🔒 disable until data loads

        DatabaseReference database = FirebaseDatabase
                .getInstance()
                .getReference("Users");

        // ✅ Fetch user data safely
        database.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {
                    userName = snapshot.child("name").getValue(String.class);
                    userEmail = snapshot.child("email").getValue(String.class);
                    userPhone = snapshot.child("phone").getValue(String.class);

                    textUserName.setText("Welcome " + userName);

                    payBtn.setEnabled(true);

                } else {
                    Toast.makeText(MainActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "DB Error", Toast.LENGTH_SHORT).show();
            }
        });

        payBtn.setOnClickListener(v -> {

            String amtText = amount.getText().toString().trim();

            if (amtText.isEmpty()) {
                Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userName == null) {
                Toast.makeText(this, "User not loaded yet", Toast.LENGTH_SHORT).show();
                return;
            }
            int amt = Integer.parseInt(amtText);

            if (amt >= 10000) {
                showConfirmDialog();
            }else {
                startPayment();
            }
        });
    }

    private void startPayment() {

        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_SErGFGrnmnjM2e");

        try {
            JSONObject options = new JSONObject();
            options.put("name", userName);
            options.put("description", "Payment");
            options.put("currency", "INR");

            int amt = Integer.parseInt(amount.getText().toString()) * 100;
            options.put("amount", amt);

            JSONObject prefill = new JSONObject();
            prefill.put("email", userEmail);
            prefill.put("contact", userPhone);

            options.put("prefill", prefill);

            checkout.open(this, options);

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentID) {
        Toast.makeText(this, "✅ Payment Success: " , Toast.LENGTH_LONG).show();
    }

    @Override
    public void onPaymentError(int code, String response) {
        Toast.makeText(this, "❌ Payment Failed: " + response, Toast.LENGTH_LONG).show();
    }

    private void showConfirmDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Confirm Payment");

        builder.setMessage(
                "User Name: " + userName + "\n" +
                        "Amount: ₹" + amount.getText().toString() + "\n\n" +
                        "Proceed Payment?"
        );

        builder.setPositiveButton("Yes", (dialog, which) -> startPayment());

        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());

        builder.show();
    }
}