package com.warrantytracker;

import java.sql.SQLException;

/** Validates the user information before it is stored in the database. */
public class UserProfileService {
    private final UserProfileRepository repository;

    public UserProfileService(UserProfileRepository repository) {
        this.repository = repository;
    }

    public UserProfile getProfile() throws SQLException {
        return repository.find();
    }

    public UserProfile saveOrUpdate(String fullName, String email, String phone, String city)
            throws SQLException {
        fullName = normalise(fullName);
        email = normalise(email);
        phone = normalise(phone);
        city = normalise(city);

        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.length() > 100 || city.length() > 100) {
            throw new IllegalArgumentException("Name and city must be 100 characters or fewer.");
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || email.length() > 120) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (phone.length() > 25 || !phone.matches("[+0-9() -]+") ||
                phone.replaceAll("[^0-9]", "").length() < 7 ||
                phone.replaceAll("[^0-9]", "").length() > 15) {
            throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
        }
        return repository.saveOrUpdate(fullName, email, phone, city);
    }

    private String normalise(String value) {
        return value == null ? "" : value.trim();
    }
}
