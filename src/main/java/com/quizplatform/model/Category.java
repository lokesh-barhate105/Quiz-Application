package com.quizplatform.model;

/**
 * Represents a quiz category (e.g. Science, Math).
 */
public class Category {

    private int    id;
    private String name;
    private String color; // hex color for UI badge

    public Category() {}

    public Category(int id, String name, String color) {
        this.id    = id;
        this.name  = name;
        this.color = color;
    }

    public int    getId()            { return id; }
    public void   setId(int id)      { this.id = id; }

    public String getName()          { return name; }
    public void   setName(String n)  { this.name = n; }

    public String getColor()         { return color; }
    public void   setColor(String c) { this.color = c; }

    @Override
    public String toString() {
        return "Category{id=" + id + ", name='" + name + "'}";
    }
}
