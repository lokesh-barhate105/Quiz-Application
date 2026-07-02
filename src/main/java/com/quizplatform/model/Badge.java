package com.quizplatform.model;

import java.time.LocalDateTime;

/**
 * Represents an achievement badge.
 * earnedAt is populated when fetched for a specific user.
 */
public class Badge {

    private int           id;
    private String        name;
    private String        description;
    private String        icon;        // Bootstrap icon class e.g. "bi-trophy"
    private LocalDateTime earnedAt;   // null if not yet earned by user

    public Badge() {}

    public Badge(int id, String name, String description, String icon) {
        this.id          = id;
        this.name        = name;
        this.description = description;
        this.icon        = icon;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public String getName()                     { return name; }
    public void setName(String name)            { this.name = name; }

    public String getDescription()              { return description; }
    public void setDescription(String d)        { this.description = d; }

    public String getIcon()                     { return icon; }
    public void setIcon(String icon)            { this.icon = icon; }

    public LocalDateTime getEarnedAt()               { return earnedAt; }
    public void setEarnedAt(LocalDateTime earnedAt)  { this.earnedAt = earnedAt; }

    public boolean isEarned()                   { return earnedAt != null; }
}
