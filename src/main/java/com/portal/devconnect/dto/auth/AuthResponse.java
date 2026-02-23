package com.portal.devconnect.dto.auth;

public class AuthResponse {
    private final String token;
    private final String tokenType;
    private final String developerId;
    private final String fullName;
    private final String email;
    private final String role;
    private final String consumerCategory;
    private final String message;

    public AuthResponse(String token,
                        String tokenType,
                        String developerId,
                        String fullName,
                        String email,
                        String role,
                        String consumerCategory,
                        String message) {
        this.token = token;
        this.tokenType = tokenType;
        this.developerId = developerId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.consumerCategory = consumerCategory;
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getDeveloperId() {
        return developerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getConsumerCategory() {
        return consumerCategory;
    }

    public String getMessage() {
        return message;
    }
}
