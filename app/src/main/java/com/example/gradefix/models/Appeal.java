package com.example.gradefix;

import com.google.firebase.firestore.Exclude;

public class Appeal {

    private String unit;
    private String lecturer;
    private String semester;
    private String year;
    private String message;
    private String status;       // e.g., "Pending", "Approved", "Rejected"
    private String studentId;    // Firebase UID of the student
    private String studentName;  // Student full name (for lecturer to see)
    private String verifiedBy;   // Lecturer ID or name who verified
    private String verifiedAt;   // Timestamp of verification

    private String documentId;   // Firestore document ID (excluded from serialization)

    // No-arg constructor required for Firebase deserialization
    public Appeal() {}

    // Full constructor
    public Appeal(String unit, String lecturer, String semester, String year,
                  String message, String status, String studentId, String studentName,
                  String verifiedBy, String verifiedAt) {
        this.unit = unit;
        this.lecturer = lecturer;
        this.semester = semester;
        this.year = year;
        this.message = message;
        this.status = status;
        this.studentId = studentId;
        this.studentName = studentName;
        this.verifiedBy = verifiedBy;
        this.verifiedAt = verifiedAt;
    }

    // Getters and setters
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getLecturer() { return lecturer; }
    public void setLecturer(String lecturer) { this.lecturer = lecturer; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(String verifiedAt) { this.verifiedAt = verifiedAt; }

    @Exclude
    public String getDocumentId() { return documentId; }

    @Exclude
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}
