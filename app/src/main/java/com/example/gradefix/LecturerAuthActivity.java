package com.example.gradefix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class LecturerAuthActivity extends AppCompatActivity {
    Button btnLogin, btnSignup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_auth);

        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);

        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LecturerLoginActivity.class));
        });

        btnSignup.setOnClickListener(v -> {
            startActivity(new Intent(this, LecturerSignupActivity.class));
        });
    }
}

