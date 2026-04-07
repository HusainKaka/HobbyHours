package com.example.hobbyhours.model;

public class Hobby {
    private long id;
    private String name;
    private String category;
    private String description;
    private double targetHours;
    private String color;
    private String createdAt;

    public Hobby() {
    }

    public Hobby(String name, String description, String color) {
        this.name = name;
        this.description = description;
        this.color = color;
    }

    public Hobby(long id, String name, String category, String description, double targetHours, String color, String createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.targetHours = targetHours;
        this.color = color;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name == null ? "" : name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public String getDisplayCategory() {
        return category == null || category.trim().isEmpty() ? "General" : category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public String getDisplayDescription() {
        return description == null || description.trim().isEmpty() ? "No description added yet." : description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getTargetHours() {
        return targetHours;
    }

    public void setTargetHours(double targetHours) {
        this.targetHours = targetHours;
    }

    public String getColor() {
        return color;
    }

    public String getDisplayColor() {
        return color == null || color.trim().isEmpty() ? "#6C63FF" : color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
