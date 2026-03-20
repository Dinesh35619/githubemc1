package com.example.trust_track;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultListener;
import com.razorpay.PaymentResultWithDataListener;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity implements PaymentResultWithDataListener {

    EditText amount;
    Button payBtn;
    TextView textUserName;

    Preferences preferences;

    String userId, userName = "User", userEmail = "", userPhone = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Checkout.preload(getApplicationContext());

        amount = findViewById(R.id.amount);
        payBtn = findViewById(R.id.payBtn);
        textUserName = findViewById(R.id.textUserName);

        preferences = new Preferences(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Home");
        toolbar.setTitleTextColor(getResources().getColor(android.R.color.white));

        // ✅ Always get from FirebaseAuth (BEST PRACTICE)
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser != null) {
            userId = firebaseUser.getUid();

        } else {
            return;
        }

        // ✅ Firebase reference
        DatabaseReference database = FirebaseDatabase
                .getInstance()
                .getReference("Users");

        // ✅ Fetch user data
        database.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    userName = snapshot.child("name").getValue(String.class);
                    userEmail = snapshot.child("email").getValue(String.class);
                    userPhone = snapshot.child("phone").getValue(String.class);

                    // Null safety
                    if (userName == null) userName = "User";
                    if (userEmail == null) userEmail = "";
                    if (userPhone == null) userPhone = "";

                    textUserName.setText("Welcome " + userName);

                } else {
                    Toast.makeText(MainActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "DB Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        payBtn.setOnClickListener(view -> payAmount());

    }

    private void payAmount() {
        String amtText = amount.getText().toString().trim();

        if (amtText.isEmpty()) {
            Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userName == null || userName.equals("User")) {
            Toast.makeText(this, "User not loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }

        int amt = Integer.parseInt(amtText);

        if (amt >= 10000) {
            showConfirmDialog();
        } else {
            startPayment();
        }

    }

    private void startPayment() {

        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_STZtYo9AIWYt3S");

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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == R.id.action_logout) {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(this, LoginScreen.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public void onPaymentSuccess(String s, PaymentData paymentData) {
        System.out.println("Payment Id : " + paymentData.getPaymentId());
        System.out.println("Order Id : " + paymentData.getOrderId());
    }

    @Override
    public void onPaymentError(int i, String s, PaymentData paymentData) {

    }
}