package com.example.chat_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chat_app.databinding.ActivityRegisterBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity {

    ActivityRegisterBinding binding;

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Register Button Click
        binding.registerBtn.setOnClickListener(v -> {

            String name = binding.nameEdt.getText().toString().trim();
            String email = binding.emailEdt.getText().toString().trim();
            String password = binding.passwordEdt.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                binding.nameEdt.setError("Enter Name");
                return;
            }

            if (TextUtils.isEmpty(email)) {
                binding.emailEdt.setError("Enter Email");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                binding.passwordEdt.setError("Enter Password");
                return;
            }

            if (password.length() < 6) {
                binding.passwordEdt.setError("Password must be at least 6 characters");
                return;
            }

            registerUser(name, email, password);

        });

        // Open Login Screen
        binding.loginNowTxt.setOnClickListener(v -> {

            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();

        });

    }

    private void registerUser(String name, String email, String password) {

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = firebaseAuth.getCurrentUser().getUid();

                        HashMap<String, Object> userMap = new HashMap<>();

                        userMap.put("uid", uid);
                        userMap.put("name", name);
                        userMap.put("email", email);
                        userMap.put("status", "Hey there! I am using ACADEMIX");

                        firestore.collection("users")
                                .document(uid)
                                .set(userMap)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(RegisterActivity.this,
                                            "Registration Successful",
                                            Toast.LENGTH_SHORT).show();

                                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                    finish();

                                });

                    } else {

                        Toast.makeText(RegisterActivity.this,
                                task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }

                });

    }
}