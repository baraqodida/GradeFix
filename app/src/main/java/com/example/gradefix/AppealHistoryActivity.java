package com.example.gradefix;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.AppealHistoryAdapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AppealHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AppealHistoryAdapter adapter;
    private List<com.example.gradefix.Appeal> appealList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView textNoAppeals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appeal_history);

        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.recyclerViewAppealHistory);
        progressBar = findViewById(R.id.progressBar);
        textNoAppeals = findViewById(R.id.textNoAppeals);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        appealList = new ArrayList<>();
        adapter = new AppealHistoryAdapter(this, appealList);
        recyclerView.setAdapter(adapter);

        loadAppeals();
    }

    private void loadAppeals() {
        progressBar.setVisibility(View.VISIBLE);
        textNoAppeals.setVisibility(View.GONE);

        db.collection("appeals")
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful() && task.getResult() != null) {
                        appealList.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            com.example.gradefix.Appeal appeal = doc.toObject(com.example.gradefix.Appeal.class);
                            appeal.setDocumentId(doc.getId());
                            appealList.add(appeal);
                        }
                        adapter.notifyDataSetChanged();

                        if (appealList.isEmpty()) {
                            textNoAppeals.setVisibility(View.VISIBLE);
                            textNoAppeals.setText("No appeals found.");
                        } else {
                            textNoAppeals.setVisibility(View.GONE);
                        }
                    } else {
                        textNoAppeals.setVisibility(View.VISIBLE);
                        textNoAppeals.setText("Failed to load appeals.");
                    }
                });
    }
}
