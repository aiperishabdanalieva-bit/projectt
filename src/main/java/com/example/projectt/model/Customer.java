package com.example.projectt.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Customer {
    private Long id;
    private String name;
    private String phone;
    /** Salted PBKDF2 hash of the password (see PasswordHasher). Never the password itself. */
    private String passwordHash;
    private LocalDateTime createdAt;

    public Customer(String name, String phone) {
        setName(name);
        setPhone(phone);
    }

    public Customer(Long id, String name, String phone, LocalDateTime createdAt) {
        this(name, phone);
        this.id = id;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Checks a new password before it is hashed: 6..64 characters, not only spaces.
     */
    public static void validatePassword(String password) {
        if (password == null || password.isBlank() || password.length() < 6 || password.length() > 64) {
            throw new IllegalArgumentException("Password must be 6 to 64 characters long");
        }
    }

    /** Human-friendly customer number shown in the UI, e.g. CUST-3. */
    public String getCode() {
        return id == null ? "CUST-?" : "CUST-" + id;
    }

    public void setId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive");
        }
        this.id = id;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.trim().matches("[+0-9 ()-]{6,20}")) {
            throw new IllegalArgumentException("Phone number is not valid (example: +996 555 123456)");
        }
        this.phone = phone.trim();
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer other = (Customer) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return getCode() + " | " + name + " | " + phone;
    }
}
