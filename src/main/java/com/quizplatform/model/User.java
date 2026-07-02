package com.quizplatform.model;

import java.time.LocalDateTime;

/**
 * Represents a registered user in the system.
 * Role determines access: student, teacher, admin.
 */
public class User {

    public enum Role {
        student, teacher, admin
    }

    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private Role role;
    private String avatarUrl;
    private int totalScore;
    private int badgeCount;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public User() {}

    public User(int id, String name, String email, String passwordHash, Role role) {
        this.id           = id;
        this.name         = name;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
    }

    // --- Role helpers ---
    public boolean isAdmin()   { return role == Role.admin; }
    public boolean isTeacher() { return role == Role.teacher; }
    public boolean isStudent() { return role == Role.student; }

    // --- Getters & Setters ---
    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getName()                   { return name; }
    public void setName(String name)          { this.name = name; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getPasswordHash()           { return passwordHash; }
    public void setPasswordHash(String h)     { this.passwordHash = h; }

    public Role getRole()                     { return role; }
    public void setRole(Role role)            { this.role = role; }

    public String getAvatarUrl()              { return avatarUrl; }
    public void setAvatarUrl(String url)      { this.avatarUrl = url; }

    public int getTotalScore()                { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }

    public int getBadgeCount()                { return badgeCount; }
    public void setBadgeCount(int badgeCount) { this.badgeCount = badgeCount; }

    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt){ this.createdAt = createdAt; }

    public LocalDateTime getLastLogin()              { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin){ this.lastLogin = lastLogin; }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', role=" + role + "}";
    }
}
