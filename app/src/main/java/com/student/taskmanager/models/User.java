package com.student.taskmanager.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String fullName;
    private String email;
    private String password; // In production, use hashed password
    private String studentId;
    private String university;
    private String fieldOfStudy;
    private String profileImagePath;
    private String binomeName;
    private String binomeEmail;
    private long createdAt;

    public User() {
        this.createdAt = System.currentTimeMillis();
    }

    public User(String fullName, String email, String password, String studentId,
                String university, String fieldOfStudy) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.studentId = studentId;
        this.university = university;
        this.fieldOfStudy = fieldOfStudy;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }

    public String getProfileImagePath() { return profileImagePath; }
    public void setProfileImagePath(String profileImagePath) { this.profileImagePath = profileImagePath; }

    public String getBinomeName() { return binomeName; }
    public void setBinomeName(String binomeName) { this.binomeName = binomeName; }

    public String getBinomeEmail() { return binomeEmail; }
    public void setBinomeEmail(String binomeEmail) { this.binomeEmail = binomeEmail; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getInitials() {
        if (fullName == null || fullName.isEmpty()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)).toUpperCase() +
                   String.valueOf(parts[1].charAt(0)).toUpperCase();
        }
        return String.valueOf(parts[0].charAt(0)).toUpperCase();
    }
}
