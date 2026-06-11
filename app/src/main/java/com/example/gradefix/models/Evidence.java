package com.example.gradefix.models;

import com.google.firebase.database.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Evidence {

    private String fileName;
    private String fileUrl;

    // Required default constructor for Firebase
    public Evidence() {}

    public Evidence(String fileName, String fileUrl) {
        this.fileName = fileName;
        this.fileUrl = fileUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        if (fileName != null) {
            this.fileName = fileName;
        }
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        if (fileUrl != null) {
            this.fileUrl = fileUrl;
        }
    }

    @Override
    public String toString() {
        return "Evidence{" +
                "fileName='" + fileName + '\'' +
                ", fileUrl='" + fileUrl + '\'' +
                '}';
    }
}
