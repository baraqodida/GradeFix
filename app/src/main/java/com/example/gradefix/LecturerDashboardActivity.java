package com.example.gradefix;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;

public class LecturerDashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_dashboard);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Save FCM token
        saveFcmTokenForLecturer();

        // Initialize UI elements
        setupCardViewListeners();
        setupBellClickListener();
        setupLogoutButton();
    }

    private void setupCardViewListeners() {
        // View Student Appeals
        MaterialCardView cardViewStudentAppeals = findViewById(R.id.cardViewStudentAppeals);
        cardViewStudentAppeals.setOnClickListener(view ->
                startActivity(new Intent(this, LecturerViewAppealsActivity.class))
        );

        // Verify Appeals
        MaterialCardView cardVerifyAppeals = findViewById(R.id.cardVerifyAppeals);
        cardVerifyAppeals.setOnClickListener(view ->
                startActivity(new Intent(this, LecturerAppealsListActivity.class))
        );

        // Appeal History
        MaterialCardView cardAppealHistory = findViewById(R.id.cardViewAppealHistory);
        cardAppealHistory.setOnClickListener(view ->
                startActivity(new Intent(this, AppealHistoryActivity.class))
        );

        // Corrected: Check Evidence (fixed ID to match XML)
        MaterialCardView cardCheckEvidence = findViewById(R.id.cardViewCheckEvidence);
        cardCheckEvidence.setOnClickListener(view ->
                startActivity(new Intent(this, CheckEvidenceActivity.class))
        );
    }

    private void setupBellClickListener() {
        ImageView bellIcon = findViewById(R.id.bellIcon);
        bellIcon.setOnClickListener(view ->
                startActivity(new Intent(this, LecturerNotificationActivity.class))
        );
    }

    private void setupLogoutButton() {
        Button buttonLogout = findViewById(R.id.buttonLogout);
        buttonLogout.setOnClickListener(view -> {
            mAuth.signOut();
            Intent intent = new Intent(this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void saveFcmTokenForLecturer() {
        if (currentUser != null) {
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful() || task.getResult() == null) {
                            return;
                        }
                        String token = task.getResult();
                        FirebaseDatabase.getInstance()
                                .getReference("lecturers")
                                .child(currentUser.getUid())
                                .child("fcmToken")
                                .setValue(token);
                    });
        }
    }
}
