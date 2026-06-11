package com.example.gradefix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LecturerLoginActivity extends AppCompatActivity {
    private EditText loginEmail, loginPassword;
    private Button loginBtn;
    private TextView signUpLink, forgotPassword;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loginEmail = findViewById(R.id.loginEmail);
        loginPassword = findViewById(R.id.loginPassword);
        loginBtn = findViewById(R.id.loginButton);
        signUpLink = findViewById(R.id.signUpLink);
        forgotPassword = findViewById(R.id.forgotPassword);

        loginBtn.setOnClickListener(v -> {
            String email = loginEmail.getText().toString().trim();
            String password = loginPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LecturerLoginActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                // Check role from Firestore
                                db.collection("lecturers").document(user.getUid())
                                        .get()
                                        .addOnSuccessListener(documentSnapshot -> {
                                            if (documentSnapshot.exists()) {
                                                String role = documentSnapshot.getString("role");
                                                if ("lecturer".equals(role)) {
                                                    Toast.makeText(LecturerLoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                                                    startActivity(new Intent(LecturerLoginActivity.this, LecturerDashboardActivity.class));
                                                    finish();
                                                } else {
                                                    Toast.makeText(LecturerLoginActivity.this, "Access denied: Not a lecturer account", Toast.LENGTH_SHORT).show();
                                                    mAuth.signOut();
                                                }
                                            } else {
                                                Toast.makeText(LecturerLoginActivity.this, "No lecturer data found. Access denied.", Toast.LENGTH_SHORT).show();
                                                mAuth.signOut();
                                            }
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(LecturerLoginActivity.this, "Failed to verify role: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            mAuth.signOut();
                                        });
                            }
                        } else {
                            Toast.makeText(LecturerLoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        signUpLink.setOnClickListener(v -> {
            startActivity(new Intent(LecturerLoginActivity.this, LecturerSignupActivity.class));
            finish();
        });

        forgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Forgot Password feature not yet implemented", Toast.LENGTH_SHORT).show();
        });
    }
}
