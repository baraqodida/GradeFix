package com.example.gradefix;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LecturerVerifyAppealActivity extends AppCompatActivity {

    private static final String TAG = "LecturerVerifyAppeal";

    private TextView textUnit, textLecturer, textSemester, textYear, textMessage, textStudentName,
            textStatus, textVerifiedBy, textTimestamp;
    private Button btnApprove, btnReject;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private String appealId;
    private String lecturerName;

    private com.example.gradefix.Appeal currentAppeal;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_verify_appeal);

        textUnit = findViewById(R.id.textUnit);
        textLecturer = findViewById(R.id.textLecturer);
        textSemester = findViewById(R.id.textSemester);
        textYear = findViewById(R.id.textYear);
        textMessage = findViewById(R.id.textMessage);
        textStudentName = findViewById(R.id.textStudentName);
        textStatus = findViewById(R.id.textStatus);
        textVerifiedBy = findViewById(R.id.textVerifiedBy);
        textTimestamp = findViewById(R.id.textTimestamp);
        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);
        progressBar = findViewById(R.id.progressBar);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        appealId = getIntent().getStringExtra("appealId");
        if (appealId == null) {
            Toast.makeText(this, "No appeal ID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchLecturerNameAndLoadAppeal();
    }

    private void fetchLecturerNameAndLoadAppeal() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(currentUser.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        lecturerName = snapshot.getString("fullName");
                        loadAppealDetails();
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Lecturer details not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to fetch lecturer info", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void loadAppealDetails() {
        DocumentReference docRef = db.collection("appeals").document(appealId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            progressBar.setVisibility(View.GONE);
            if (documentSnapshot.exists()) {
                currentAppeal = documentSnapshot.toObject(com.example.gradefix.Appeal.class);
                if (currentAppeal != null) {
                    textUnit.setText(currentAppeal.getUnit());
                    textLecturer.setText(currentAppeal.getLecturer());
                    textSemester.setText(currentAppeal.getSemester());
                    textYear.setText(currentAppeal.getYear());
                    textMessage.setText(currentAppeal.getMessage());
                    textStudentName.setText(currentAppeal.getStudentName());
                    textStatus.setText(currentAppeal.getStatus());

                    if (currentAppeal.getVerifiedBy() != null && !currentAppeal.getVerifiedBy().isEmpty()) {
                        textVerifiedBy.setText("Verified by: " + currentAppeal.getVerifiedBy());
                    } else {
                        textVerifiedBy.setText("Verified by: Not yet");
                    }

                    if (currentAppeal.getVerifiedAt() != null && !currentAppeal.getVerifiedAt().isEmpty()) {
                        textTimestamp.setText("Verified at: " + currentAppeal.getVerifiedAt());
                    } else {
                        textTimestamp.setText("Verified at: Not yet");
                    }

                    // Only allow lecturer to verify their own appeals
                    if (!lecturerName.equalsIgnoreCase(currentAppeal.getLecturer())) {
                        Toast.makeText(this, "You are not allowed to verify this appeal", Toast.LENGTH_LONG).show();
                        btnApprove.setVisibility(View.GONE);
                        btnReject.setVisibility(View.GONE);
                    } else {
                        // Show buttons only if not already verified
                        String status = currentAppeal.getStatus();
                        if ("Approved".equalsIgnoreCase(status) || "Rejected".equalsIgnoreCase(status)) {
                            btnApprove.setEnabled(false);
                            btnReject.setEnabled(false);
                        } else {
                            btnApprove.setOnClickListener(v -> showConfirmationDialog(
                                    "Approve",
                                    "Are you sure you want to approve this appeal?",
                                    () -> updateAppealStatus("Approved")
                            ));
                            btnReject.setOnClickListener(v -> showConfirmationDialog(
                                    "Reject",
                                    "Are you sure you want to reject this appeal?",
                                    () -> updateAppealStatus("Rejected")
                            ));
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Appeal not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Failed to load appeal details", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void updateAppealStatus(String newStatus) {
        progressBar.setVisibility(View.VISIBLE);
        btnApprove.setEnabled(false);
        btnReject.setEnabled(false);

        String verifiedAt = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);
        updates.put("verifiedBy", lecturerName);
        updates.put("verifiedAt", verifiedAt);

        db.collection("appeals").document(appealId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    saveToHistoryAndRemoveFromAppeals(newStatus, verifiedAt);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
                    btnApprove.setEnabled(true);
                    btnReject.setEnabled(true);
                });
    }

    private void saveToHistoryAndRemoveFromAppeals(String status, String verifiedAt) {
        Map<String, Object> appealHistory = new HashMap<>();
        appealHistory.put("unit", currentAppeal.getUnit());
        appealHistory.put("lecturer", currentAppeal.getLecturer());
        appealHistory.put("semester", currentAppeal.getSemester());
        appealHistory.put("year", currentAppeal.getYear());
        appealHistory.put("message", currentAppeal.getMessage());
        appealHistory.put("studentName", currentAppeal.getStudentName());
        appealHistory.put("status", status);
        appealHistory.put("verifiedBy", lecturerName);
        appealHistory.put("verifiedAt", verifiedAt);

        db.collection("appeal_history").document(appealId)
                .set(appealHistory)
                .addOnSuccessListener(unused -> {
                    db.collection("appeals").document(appealId)
                            .delete()
                            .addOnSuccessListener(unused2 -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Appeal " + status.toLowerCase() + " and archived", Toast.LENGTH_SHORT).show();
                                finish(); // Go back after processing
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, "Failed to remove from active appeals", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to save to history", Toast.LENGTH_SHORT).show();
                });
    }

    private void showConfirmationDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Yes", (dialog, which) -> onConfirm.run())
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
