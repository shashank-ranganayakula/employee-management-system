package com.example.employee_mgmt.web.dto;

public class LoginResponse {
    private String token;
    private String tokenType = "Bearer";
    private long expiresIn;

    public LoginResponse(String token, long expiresIn) {
        this.token = token; this.expiresIn = expiresIn;
    }
    public String getToken() { return token; }
    public String getTokenType() { return tokenType; }
    public long getExpiresIn() { return expiresIn; }
}