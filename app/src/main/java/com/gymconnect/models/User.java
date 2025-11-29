package com.gymconnect.models;

public class User {
    private String id;
    private String name;
    private String email;
    private String photoUrl;
    private String role;             // "user" or "staff"
    private String subscriptionType;
    private long subscriptionExpiry; // timestamp millis

    public User() { }

    public User(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = "user";
    }

    // getters and setters ...

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getSubscriptionType() { return subscriptionType; }
    public void setSubscriptionType(String subscriptionType) { this.subscriptionType = subscriptionType; }

    public long getSubscriptionExpiry() { return subscriptionExpiry; }
    public void setSubscriptionExpiry(long subscriptionExpiry) { this.subscriptionExpiry = subscriptionExpiry; }
}
