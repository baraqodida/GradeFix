package com.example.gradefix;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.LecturerAppealsAdapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.gradefix.Appeal;

import java.util.ArrayList;
import java.util.List;

public class LecturerNotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LecturerAppealsAdapter adapter;
    private List<Appeal> appealList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_notification);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        appealList = new ArrayList<>();
        adapter = new LecturerAppealsAdapter(appealList, appeal -> {
            // Handle click event here, e.g., open verify appeal activity
            Intent intent = new Intent(LecturerNotificationActivity.this, LecturerVerifyAppealActivity.class);
            intent.putExtra("appealId", appeal.getDocumentId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadPendingAppeals();
    }

    private void loadPendingAppeals() {
        db.collection("appeals")
                .whereEqualTo("status", "Pending")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    appealList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Appeal appeal = doc.toObject(Appeal.class);
                        appeal.setDocumentId(doc.getId());
                        appealList.add(appeal);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    // Handle error, optionally show toast
                });
    }
}
