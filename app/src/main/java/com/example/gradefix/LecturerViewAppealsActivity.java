package com.example.gradefix;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.LecturerAppealsAdapter;
import com.example.gradefix.Appeal;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class LecturerViewAppealsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LecturerAppealsAdapter adapter;
    private final List<Appeal> appealList = new ArrayList<>();
    private FirebaseFirestore db;

    private ProgressBar progressBar;
    private TextView emptyTextView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_view_appeals);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LecturerAppealsAdapter(appealList, null);
        recyclerView.setAdapter(adapter);

        progressBar = findViewById(R.id.progressBar);
        emptyTextView = findViewById(R.id.emptyTextView);

        db = FirebaseFirestore.getInstance();

        loadLecturerAppeals();
    }

    private void loadLecturerAppeals() {
        progressBar.setVisibility(View.VISIBLE);
        emptyTextView.setVisibility(View.GONE);

        String currentLecturerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("appeals")
                .whereEqualTo("lecturerId", currentLecturerId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    appealList.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Appeal appeal = doc.toObject(Appeal.class);
                        appeal.setDocumentId(doc.getId());
                        appealList.add(appeal);
                    }
                    adapter.notifyDataSetChanged();

                    progressBar.setVisibility(View.GONE);
                    if (appealList.isEmpty()) {
                        emptyTextView.setVisibility(View.VISIBLE);
                    } else {
                        emptyTextView.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading appeals: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
