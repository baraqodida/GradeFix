package com.example.gradefix;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradefix.adapters.LecturerAppealsAdapter;
import com.example.gradefix.Appeal;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class LecturerAppealsListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LecturerAppealsAdapter adapter;
    private List<Appeal> appealList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_appeals_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        appealList = new ArrayList<>();
        adapter = new LecturerAppealsAdapter(appealList, this::showVerifyDialog);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadAppeals();
    }

    private void loadAppeals() {
        db.collection("appeals")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    appealList.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Appeal appeal = doc.toObject(Appeal.class);
                        appeal.setDocumentId(doc.getId()); // store document ID for updates
                        appealList.add(appeal);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load appeals: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showVerifyDialog(Appeal appeal) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verify Appeal");
        builder.setMessage("Unit: " + appeal.getUnit() + "\nStudent: " + appeal.getStudentName() + "\nMessage: " + appeal.getMessage());

        builder.setPositiveButton("Approve", (dialog, which) -> updateAppealStatus(appeal, "Approved"));
        builder.setNegativeButton("Reject", (dialog, which) -> updateAppealStatus(appeal, "Rejected"));
        builder.setNeutralButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    private void updateAppealStatus(Appeal appeal, String newStatus) {
        // TODO: Replace this with actual lecturer ID or name from auth/session
        String lecturerId = "lecturer123";

        appeal.setStatus(newStatus);
        appeal.setVerifiedBy(lecturerId);
        appeal.setVerifiedAt(String.valueOf(System.currentTimeMillis()));

        db.collection("appeals")
                .document(appeal.getDocumentId())
                .set(appeal)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Appeal " + newStatus, Toast.LENGTH_SHORT).show();
                    loadAppeals();  // Refresh list to show updated status
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update appeal: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
