package com.NetworkClash.demo.controller;

/**
 * DTO untuk request login dan register dari frontend (LibGDX).
 * JSON yang diterima:
 * {
 *   "email": "...",
 *   "password": "...",
 *   "username": "..."   // hanya untuk register, opsional saat login
 * }
 */
public class AuthRequest {

    private String email;
    private String password;
    private String username; // dipakai hanya saat register

    public AuthRequest() {}

    public String getEmail()    { return email; }
    public String getPassword() { return password; }
    public String getUsername() { return username; }

    public void setEmail(String email)       { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setUsername(String username) { this.username = username; }
}
