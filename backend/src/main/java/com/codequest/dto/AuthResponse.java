package com.codequest.dto;

public class AuthResponse {
    private String token;
    private String username;
    private int totalXp;

    public AuthResponse(String token, String username, int totalXp) {
        this.token = token;
        this.username = username;
        this.totalXp = totalXp;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getTotalXp() { return totalXp; }
    public void setTotalXp(int totalXp) { this.totalXp = totalXp; }
}
