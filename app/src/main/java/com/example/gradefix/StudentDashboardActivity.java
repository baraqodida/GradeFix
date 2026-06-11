package com.example.gradefix;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.Manifest;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;

public class StudentDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Retrieve and save FCM token for this student
        saveFcmTokenForStudent();

        // Card for submitting an appeal
        MaterialCardView cardAppeal = findViewById(R.id.cardAppeal);
        cardAppeal.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, AppealMissingMarksActivity.class);
            startActivity(intent);
        });

        // Card for tracking appeal status
        MaterialCardView cardTrackStatus = findViewById(R.id.cardTrackStatus);
        cardTrackStatus.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, TrackAppealStatusActivity.class);
            startActivity(intent);
        });

        // Card for viewing submitted appeals
        MaterialCardView cardViewYourAppeals = findViewById(R.id.cardViewYourAppeals);
        cardViewYourAppeals.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, ViewYourAppealsActivity.class);
            startActivity(intent);
        });

        //  New: Card for uploading evidence
        MaterialCardView cardUploadEvidence = findViewById(R.id.cardUploadEvidence);
        cardUploadEvidence.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, UploadEvidenceCardActivity.class);
            startActivity(intent);
        });

        // Notification bell click listener
        ImageView bellIcon = findViewById(R.id.bellIcon);
        bellIcon.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, NotificationActivity.class);
            startActivity(intent);
        });

        // Logout button
        Button buttonLogout = findViewById(R.id.buttonLogout);
        buttonLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(StudentDashboardActivity.this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Setup notification channel and listener
        createNotificationChannel();
        listenForStudentNotifications();
    }

    private void saveFcmTokenForStudent() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()) {
                            return;
                        }
                        String token = task.getResult();
                        FirebaseDatabase.getInstance()
                                .getReference("students")
                                .child(user.getUid())
                                .child("fcmToken")
                                .setValue(token);
                    });
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "gradefix_channel",
                    "GradeFix Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void listenForStudentNotifications() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("notifications").child(uid);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String title = snapshot.child("title").getValue(String.class);
                    String message = snapshot.child("message").getValue(String.class);
                    showNotification(title, message);
                    ref.removeValue(); // Clear after displaying
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Optional error handler
            }
        });
    }

    private void showNotification(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "gradefix_channel")
                .setSmallIcon(R.drawable.ic_notification) // Replace with your app's icon
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            return;
        }

        int id = (int) System.currentTimeMillis();
        notificationManager.notify(id, builder.build());
    }
}
