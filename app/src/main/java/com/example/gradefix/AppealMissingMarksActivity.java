package com.example.gradefix;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gradefix.models.Lecturer;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppealMissingMarksActivity extends AppCompatActivity {

    private TextInputEditText etUnit, etSemester, etYear, etMessage;
    private TextInputEditText etRegNumber, etPhone, etUnitCode;
    private AutoCompleteTextView etLecturer;
    private Button btnSubmitAppeal;
    private FirebaseFirestore db;

    private List<Lecturer> lecturerList = new ArrayList<>();
    private List<String> validLecturerNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appeal_missing_marks);

        db = FirebaseFirestore.getInstance();

        etRegNumber = findViewById(R.id.etRegNumber);
        etUnit = findViewById(R.id.etUnit);
        etUnitCode = findViewById(R.id.etUnitCode);
        etLecturer = findViewById(R.id.etLecturer);
        etSemester = findViewById(R.id.etSemester);
        etYear = findViewById(R.id.etYear);
        etPhone = findViewById(R.id.etPhone);
        etMessage = findViewById(R.id.etMessage);
        btnSubmitAppeal = findViewById(R.id.btnSubmitAppeal);

        loadLecturerNames();

        btnSubmitAppeal.setOnClickListener(v -> submitAppeal());
    }

    private void loadLecturerNames() {
        db.collection("lecturers")
                .whereGreaterThan("uid", "")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    lecturerList.clear();
                    validLecturerNames.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String id = doc.getString("uid");
                        String name = doc.getString("fullName");
                        if (name != null && id != null) {
                            Lecturer lecturer = new Lecturer(id, name);
                            lecturerList.add(lecturer);
                            validLecturerNames.add(name);
                        }
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_dropdown_item_1line,
                            validLecturerNames
                    );
                    etLecturer.setAdapter(adapter);
                    etLecturer.setKeyListener(null);
                    etLecturer.setOnClickListener(v -> etLecturer.showDropDown());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load lecturers", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                });
    }

    private void submitAppeal() {
        String regNumber = etRegNumber.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();
        String unitCode = etUnitCode.getText().toString().trim();
        String lecturerName = etLecturer.getText().toString().trim();
        String semester = etSemester.getText().toString().trim();
        String year = etYear.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(regNumber) || TextUtils.isEmpty(unit) || TextUtils.isEmpty(unitCode)
                || TextUtils.isEmpty(lecturerName) || TextUtils.isEmpty(semester)
                || TextUtils.isEmpty(year) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validLecturerNames.contains(lecturerName)) {
            Toast.makeText(this, "Please select a valid lecturer from the dropdown", Toast.LENGTH_SHORT).show();
            return;
        }

        final Lecturer[] selectedLecturer = {null};
        for (Lecturer lecturer : lecturerList) {
            if (lecturer.getFullName().equalsIgnoreCase(lecturerName)) {
                selectedLecturer[0] = lecturer;
                break;
            }
        }

        if (selectedLecturer[0] == null) {
            Toast.makeText(this, "Could not find lecturer ID. Try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("students")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String studentName = documentSnapshot.getString("fullName");
                    if (studentName == null) studentName = "Unknown";

                    Map<String, Object> appeal = new HashMap<>();
                    appeal.put("regNumber", regNumber);
                    appeal.put("unit", unit);
                    appeal.put("unitCode", unitCode);
                    appeal.put("lecturer", selectedLecturer[0].getFullName());
                    appeal.put("lecturerId", selectedLecturer[0].getId());
                    appeal.put("semester", semester);
                    appeal.put("year", year);
                    appeal.put("phone", phone);
                    appeal.put("message", message);
                    appeal.put("studentId", user.getUid());
                    appeal.put("studentName", studentName);
                    appeal.put("timestamp", FieldValue.serverTimestamp());

                    db.collection("appeals")
                            .add(appeal)
                            .addOnSuccessListener(documentReference -> {
                                Toast.makeText(this, "Appeal submitted successfully", Toast.LENGTH_LONG).show();
                                clearFields();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to submit appeal", Toast.LENGTH_SHORT).show();
                                e.printStackTrace();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to get student info", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                });
    }

    private void clearFields() {
        etRegNumber.setText("");
        etUnit.setText("");
        etUnitCode.setText("");
        etLecturer.setText("");
        etSemester.setText("");
        etYear.setText("");
        etPhone.setText("");
        etMessage.setText("");
    }
}
