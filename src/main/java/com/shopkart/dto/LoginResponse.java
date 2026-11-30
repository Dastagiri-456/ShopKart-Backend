
package com.shopkart.dto;

public class LoginResponse {

    private int userId;
    private String fullName;
    private String email;
    private String role;
    private String token;
    private String message;

    public LoginResponse() {
    }

    // Constructor with JWT details
    public LoginResponse(int userId, String fullName, String email,
                         String role, String token, String message) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.token = token;
        this.message = message;
    }

    // Existing constructor kept for compatibility
    public LoginResponse(int userId, String fullName,
                         String email, String message) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.message = message;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
