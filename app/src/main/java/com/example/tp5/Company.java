package com.example.tp5;

public class Company {
    private int id;
    private String name;
    private String website;
    private String phone;
    private String email;
    private String location;
    private String imageUri;

    public Company(int id, String name, String website, String phone, String email, String location, String imageUri) {
        this.id = id;
        this.name = name;
        this.website = website;
        this.phone = phone;
        this.email = email;
        this.location = location;
        this.imageUri = imageUri;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getWebsite() { return website; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getLocation() { return location; }
    public String getImageUri() { return imageUri; }
}
