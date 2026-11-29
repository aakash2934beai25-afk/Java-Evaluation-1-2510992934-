package com.warrantytracker;

/** Saved details of the person using this console application. */
public class UserProfile {
    private final int id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String city;

    public UserProfile(int id, String fullName, String email, String phone, String city) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.city = city;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
}
