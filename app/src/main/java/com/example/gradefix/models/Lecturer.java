package com.example.gradefix.models;

public class Lecturer {
    private String id;
    private String fullName;

    // Required empty constructor for Firestore
    public Lecturer() {}

    public Lecturer(String id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
