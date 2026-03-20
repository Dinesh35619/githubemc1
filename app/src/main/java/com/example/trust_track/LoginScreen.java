package com.example.trust_track;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LoginScreen extends AppCompatActivity {

    Button btLogin;
    TextView btRegister;

    EditText email, password;
    FirebaseAuth mAuth;

    @Override
    protected void onStart() {
        super.onStart();
        Intent intent = getIntent();

        String value = intent.getStringExtra("User");
        if (mAuth.getCurrentUser() != null && value == null) {
            startActivity(new Intent(LoginScreen.this, MainActivity.class));
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_screen);

        btLogin = findViewById(R.id.btLogin);
        btRegister = findViewById(R.id.txtSignUp);

        email = findViewById(R.id.etEmail);
        password = findViewById(R.id.etPassword);

        mAuth = FirebaseAuth.getInstance();

        btLogin.setOnClickListener(view -> loginUser());

        btRegister.setOnClickListener(view -> {
            Intent intent = new Intent(LoginScreen.this, RegisterScreen.class);
            startActivity(intent);
        });
    }

    private void loginUser() {

        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();


        // Email validation
        if (userEmail.isEmpty()) {
            email.setError("Enter email");
            email.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
            email.setError("Enter valid email");
            email.requestFocus();
            return;
        }

        // Password validation
        if (userPassword.isEmpty()) {
            password.setError("Enter password");
            password.requestFocus();
            return;
        }

        if (userPassword.length() < 6) {
            password.setError("Password must be 6 characters");
            password.requestFocus();
            return;
        }

        // Firebase Login
        mAuth.signInWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(LoginScreen.this, "Login Successful", Toast.LENGTH_SHORT).show();
                        assert mAuth.getCurrentUser() != null;
                        startActivity(new Intent(LoginScreen.this, MainActivity.class));
                        finish();

                    } else {

                        Toast.makeText(LoginScreen.this, "Login Failed", Toast.LENGTH_SHORT).show();
                    }

                });
    }
}