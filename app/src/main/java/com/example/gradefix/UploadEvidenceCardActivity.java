package com.example.gradefix;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.UUID;

public class UploadEvidenceCardActivity extends AppCompatActivity {

    private EditText editTextFileName;
    private EditText editTextEvidenceUrl;
    private Button buttonSubmitEvidence;

    private DatabaseReference databaseReference;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_evidence_card);

        editTextFileName = findViewById(R.id.editTextFileName);
        editTextEvidenceUrl = findViewById(R.id.editTextEvidenceUrl);
        buttonSubmitEvidence = findViewById(R.id.buttonSubmitEvidence);

        studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("Evidence");

        buttonSubmitEvidence.setOnClickListener(v -> {
            String fileName = editTextFileName.getText().toString().trim();
            String evidenceUrl = editTextEvidenceUrl.getText().toString().trim();

            if (fileName.isEmpty()) {
                Toast.makeText(this, "Please enter the file name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (evidenceUrl.isEmpty()) {
                Toast.makeText(this, "Please enter the URL of your evidence", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadEvidenceUrl(fileName, evidenceUrl);
        });
    }

    private void uploadEvidenceUrl(String fileName, String url) {
        String evidenceId = UUID.randomUUID().toString();

        HashMap<String, String> evidenceData = new HashMap<>();
        evidenceData.put("fileName", fileName);
        evidenceData.put("fileUrl", url);
        evidenceData.put("studentId", studentId);

        databaseReference.child(studentId).child(evidenceId).setValue(evidenceData)
                .addOnSuccessListener(unused -> Toast.makeText(this, "Evidence URL uploaded successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to upload evidence URL", Toast.LENGTH_SHORT).show());
    }
}
