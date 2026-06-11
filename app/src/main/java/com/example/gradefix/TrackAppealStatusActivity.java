package com.example.gradefix;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.StudentAppealsAdapter;
import com.example.gradefix.Appeal;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.List;

public class TrackAppealStatusActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentAppealsAdapter adapter;
    private final List<Appeal> appealList = new ArrayList<>();

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private static final String TAG = "TrackAppealStatus";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_appeal_status);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAppealsAdapter(appealList);
        recyclerView.setAdapter(adapter);

        recyclerView.postDelayed(() -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                String uid = currentUser.getUid();
                Log.d(TAG, "Current User UID: " + uid);
                listenToPendingAppeals(uid);
            } else {
                Toast.makeText(this, "Unable to load your appeals. Try restarting the app.", Toast.LENGTH_LONG).show();
                Log.w(TAG, "Firebase user is null.");
            }
        }, 300);
    }

    private void listenToPendingAppeals(String studentId) {
        db.collection("appeals")
                .whereEqualTo("studentId", studentId)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null) {
                        Log.e(TAG, "Real-time fetch failed", e);
                        Toast.makeText(this, "Failed to load appeals", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (querySnapshot != null) {
                        Log.d(TAG, "Fetched " + querySnapshot.size() + " appeals");
                        appealList.clear();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Appeal appeal = doc.toObject(Appeal.class);
                            if (appeal != null) {
                                String status = appeal.getStatus();
                                // Show only appeals with null/empty status or status == "Pending"
                                if (status == null || status.isEmpty() || status.equalsIgnoreCase("Pending")) {
                                    if (status == null || status.isEmpty()) {
                                        appeal.setStatus("Pending"); // Normalize display status
                                    }
                                    appealList.add(appeal);
                                    Log.d(TAG, "Pending appeal loaded: " + doc.getData());
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Log.d(TAG, "Query snapshot is null");
                    }
                });
    }
}
