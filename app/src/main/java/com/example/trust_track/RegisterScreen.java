package com.example.trust_track;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class RegisterScreen extends AppCompatActivity {
    TextView txtLogin;
    Button btnRegister;

    FirebaseAuth mAuth;
    EditText name, email, password, phone, confirmPassword;

    Preferences preferences;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        name = findViewById(R.id.textName);
        email = findViewById(R.id.textEmail);
        password = findViewById(R.id.textPassword);
        phone = findViewById(R.id.textPhone);
        confirmPassword = findViewById(R.id.textConfirmPassword);
        btnRegister = findViewById(R.id.btRegister);
        txtLogin = findViewById(R.id.textLog);
        preferences = new Preferences(this);
        mAuth = FirebaseAuth.getInstance();

        btnRegister.setOnClickListener(view -> registerUser());

        txtLogin.setOnClickListener(view -> {
            Intent intent = new Intent(RegisterScreen.this, LoginScreen.class);
            startActivity(intent);
        });
    }

    private void registerUser() {

        String userName = name.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPhone = phone.getText().toString().trim();
        String userPassword = password.getText().toString().trim();
        String userConfirmPassword = confirmPassword.getText().toString().trim();

        // Name validation
        if (userName.isEmpty()) {
            name.setError("Enter your name");
            name.requestFocus();
            return;
        }

        // Email validation
        if (userEmail.isEmpty()) {
            email.setError("Enter email");
            email.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
            email.setError("Enter valid email");
            email.requestFocus();
            return;
        }

        // Phone validation
        if (userPhone.isEmpty() && !userPhone.matches("[0-9]{10}")) {
            phone.setError("Enter valid phone number");
            phone.requestFocus();
            return;
        }

        // Password validation
        if (userPassword.length() < 6) {
            password.setError("Password must be 6 characters");
            password.requestFocus();
            return;
        }

        // Confirm password validation
        if (!userPassword.equals(userConfirmPassword)) {
            confirmPassword.setError("Password not match");
            confirmPassword.requestFocus();
            return;
        }

        // Firebase Register
        mAuth.createUserWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String userId = mAuth.getCurrentUser().getUid();

                        // 🔥 Firebase Database reference
                        DatabaseReference database = FirebaseDatabase
                                .getInstance()
                                .getReference("Users");

                        // Create user object
                        User user = new User(userName, userEmail, userPhone);

                        // Save to database
                        database.child(userId).setValue(user)
                                .addOnCompleteListener(task1 -> {

                                    if(task1.isSuccessful()){

                                        // optional: save locally
                                        if(preferences.getUserId() !=null){
                                            preferences.saveUser(userId, userName);
                                        }
                                        Intent intent = new Intent(RegisterScreen.this, LoginScreen.class);
                                        intent.putExtra("User","Register");
                                        startActivity(intent);
                                        finish();
                                    }else{
                                        Toast.makeText(this, "DB Error", Toast.LENGTH_SHORT).show();
                                    }
                                });

                    } else {
                        Toast.makeText(RegisterScreen.this,
                                "Error: " + Objects.requireNonNull(task.getException()).getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }

                });
    }


}