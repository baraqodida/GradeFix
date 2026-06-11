package com.example.gradefix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class StudentSignupActivity extends AppCompatActivity {

    EditText signupFullName, signupRegNo, signupEmail, signupPassword, signupConfirmPassword;
    Button signupBtn;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        signupFullName = findViewById(R.id.signupFullName);
        signupRegNo = findViewById(R.id.signupRegNo);
        signupEmail = findViewById(R.id.signupEmail);
        signupPassword = findViewById(R.id.signupPassword);
        signupConfirmPassword = findViewById(R.id.signupConfirmPassword);
        signupBtn = findViewById(R.id.signupButton);

        signupBtn.setOnClickListener(v -> {
            String fullName = signupFullName.getText().toString().trim();
            String regNo = signupRegNo.getText().toString().trim();
            String email = signupEmail.getText().toString().trim();
            String password = signupPassword.getText().toString().trim();
            String confirmPassword = signupConfirmPassword.getText().toString().trim();

            if (fullName.isEmpty() || regNo.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidPassword(password)) {
                signupPassword.setError("Password must contain uppercase, lowercase, and '@'");
                signupPassword.requestFocus();
                return;
            }

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                String uid = user.getUid();

                                Map<String, Object> studentProfile = new HashMap<>();
                                studentProfile.put("fullName", fullName);
                                studentProfile.put("regNumber", regNo);
                                studentProfile.put("email", email);
                                studentProfile.put("role", "student");  // <-- Add this line

                                db.collection("students")
                                        .document(uid)
                                        .set(studentProfile)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(this, "Signup successful. Please login.", Toast.LENGTH_SHORT).show();

                                            Intent intent = new Intent(this, StudentLoginActivity.class);
                                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                            startActivity(intent);
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        });
                            }
                        } else {
                            Toast.makeText(this, "Signup failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private boolean isValidPassword(String password) {
        // Password must have at least one uppercase, one lowercase, and one '@'
        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[@]).+$";
        return password.matches(passwordPattern);
    }
}
