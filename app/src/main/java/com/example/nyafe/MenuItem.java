package com.example.nyafe;

import java.io.Serializable;

public class MenuItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String category; // coffee, dessert, snack
    private double price;
    private String description;
    private int imageResource;

    public MenuItem(int id, String name, String category,
                    double price, String description, int imageResource) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.imageResource = imageResource;
    }

    // ===== GETTER =====
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public int getImageResource() { return imageResource; }
    public int getImageRes() { return imageResource; }

    // ===== SETTER =====
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price < 0 ? 0 : price; }
    public void setDescription(String description) { this.description = description; }
    public void setImageResource(int imageResource) { this.imageResource = imageResource; }
}
