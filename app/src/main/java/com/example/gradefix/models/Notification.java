package com.example.gradefix;

public class Notification {
    private String message;
    private String studentId;
    private long timestamp;

    public Notification() {
        // Required empty constructor for Firestore
    }

    public Notification(String message, String studentId, long timestamp) {
        this.message = message;
        this.studentId = studentId;
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public String getStudentId() {
        return studentId;
    }

    public long getTimestamp() {
        return timestamp;
    }
}

