package com.example.gradefix;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.EvidenceAdapter;
import com.example.gradefix.models.Evidence;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CheckEvidenceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EvidenceAdapter adapter;
    private List<Evidence> evidenceList;

    private DatabaseReference evidenceRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_evidence);

        recyclerView = findViewById(R.id.recyclerViewEvidence);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        evidenceList = new ArrayList<>();

        adapter = new EvidenceAdapter(evidenceList, this);
        recyclerView.setAdapter(adapter);

        evidenceRef = FirebaseDatabase.getInstance().getReference("Evidence");

        loadEvidenceFromFirebase();
    }

    private void loadEvidenceFromFirebase() {
        // Listen to all students' evidence
        evidenceRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                evidenceList.clear();

                // Iterate over all student nodes
                for (DataSnapshot studentSnapshot : snapshot.getChildren()) {
                    // Each student node contains multiple evidence items
                    for (DataSnapshot evidenceSnapshot : studentSnapshot.getChildren()) {
                        Evidence evidence = evidenceSnapshot.getValue(Evidence.class);
                        if (evidence != null) {
                            evidenceList.add(evidence);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CheckEvidenceActivity.this, "Failed to load evidence: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
