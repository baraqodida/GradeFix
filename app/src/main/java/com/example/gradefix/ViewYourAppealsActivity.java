package com.example.gradefix;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.StudentAppealsAdapter;
import com.example.gradefix.Appeal;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewYourAppealsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentAppealsAdapter adapter;
    private List<Appeal> appealList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ProgressBar progressBar;
    private TextView textNoAppeals;

    private static final String TAG = "ViewYourAppeals";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_your_appeals);

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Get current user
        FirebaseUser currentUser = auth.getCurrentUser();
        Log.d(TAG, "CurrentUser UID: " + (currentUser != null ? currentUser.getUid() : "null"));

        // Initialize UI components
        recyclerView = findViewById(R.id.recyclerViewAppeals);
        progressBar = findViewById(R.id.progressBar);
        textNoAppeals = findViewById(R.id.textNoAppeals);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        appealList = new ArrayList<>();
        adapter = new StudentAppealsAdapter(appealList);
        recyclerView.setAdapter(adapter);

        // Load appeals if user logged in, else show message
        if (currentUser != null) {
            loadAppeals(currentUser.getUid());
        } else {
            textNoAppeals.setText("Please log in to view your appeals.");
            textNoAppeals.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
            Log.w(TAG, "User not logged in. Cannot load appeals.");
        }
    }

    private void loadAppeals(String studentId) {
        progressBar.setVisibility(View.VISIBLE);
        textNoAppeals.setVisibility(View.GONE); // Hide "no appeals" initially
        Log.d(TAG, "Loading appeals for studentId: " + studentId);

        db.collection("appeals")
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful() && task.getResult() != null) {
                        appealList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Appeal appeal = document.toObject(Appeal.class);
                            appeal.setDocumentId(document.getId()); // Store doc ID if needed
                            appealList.add(appeal);
                        }
                        adapter.notifyDataSetChanged();

                        if (appealList.isEmpty()) {
                            textNoAppeals.setText("You have no appeals submitted.");
                            textNoAppeals.setVisibility(View.VISIBLE);
                            Log.d(TAG, "No appeals found for user.");
                        } else {
                            textNoAppeals.setVisibility(View.GONE);
                            Log.d(TAG, "Appeals loaded: " + appealList.size());
                        }
                    } else {
                        Log.e(TAG, "Error getting appeals documents: ", task.getException());
                        textNoAppeals.setText("Failed to load appeals. Please try again later.");
                        textNoAppeals.setVisibility(View.VISIBLE);
                    }
                });


        // ✅ Use this instead to show only VERIFIED appeals (uncomment this block and comment out the one above)
        db.collection("appeals")
                .whereEqualTo("studentId", studentId)
                .whereIn("status", List.of("Approved", "Rejected"))
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful() && task.getResult() != null) {
                        appealList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Appeal appeal = document.toObject(Appeal.class);
                            appeal.setDocumentId(document.getId());
                            appealList.add(appeal);
                        }
                        adapter.notifyDataSetChanged();

                        if (appealList.isEmpty()) {
                            textNoAppeals.setText("No verified appeals found.");
                            textNoAppeals.setVisibility(View.VISIBLE);
                            Log.d(TAG, "No verified appeals found for user.");
                        } else {
                            textNoAppeals.setVisibility(View.GONE);
                            Log.d(TAG, "Verified appeals loaded: " + appealList.size());
                        }
                    } else {
                        Log.e(TAG, "Error getting verified appeals: ", task.getException());
                        textNoAppeals.setText("Failed to load appeals. Please try again later.");
                        textNoAppeals.setVisibility(View.VISIBLE);
                    }
                });

    }
}
