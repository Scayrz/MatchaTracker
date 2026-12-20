package com.schatzi.matchatracker.models;

import java.util.UUID;

public class Matcha {

    private String id;
    private String name;
    private String cafe;
    private long date;
    private float rating;
    private double price;
    private String notes;
    private boolean favorite;
    private String imagePath;
    private String tags;
    private String location;

    public Matcha(String name,
                  String cafe,
                  float rating,
                  double price,
                  String notes) {

        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.cafe = cafe;
        this.rating = rating;
        this.price = price;
        this.notes = notes;
        this.date = System.currentTimeMillis();
        this.favorite = false;
        this.imagePath = null;
        this.tags = "";
        this.location = "";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCafe() { return cafe; }
    public long getDate() { return date; }
    public float getRating() { return rating; }
    public double getPrice() { return price; }
    public String getNotes() { return notes; }
    public boolean isFavorite() { return favorite; }
    public String getImagePath() { return imagePath; }
    public String getTags() { return tags; }
    public String getLocation() { return location; }

    public void setName(String name) { this.name = name; }
    public void setCafe(String cafe) { this.cafe = cafe; }
    public void setRating(float rating) { this.rating = rating; }
    public void setPrice(double price) { this.price = price; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setTags(String tags) { this.tags = tags; }
    public void setLocation(String location) { this.location = location; }
}
