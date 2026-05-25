package com.NetworkClash.demo.controller;

/**
 * DTO untuk response login/register ke frontend (LibGDX).
 * JSON yang dikirim:
 * {
 *   "success": true/false,
 *   "message": "...",
 *   "userId": "..."     // hanya ada jika success = true
 * }
 */
public class AuthResponse {

    private boolean success;
    private String  message;
    private String  userId; // UUID player, disimpan di SessionManager frontend

    public AuthResponse() {}

    public AuthResponse(boolean success, String message, String userId) {
        this.success = success;
        this.message = message;
        this.userId  = userId;
    }

    // Static factory helpers
    public static AuthResponse ok(String userId, String message) {
        return new AuthResponse(true, message, userId);
    }

    public static AuthResponse fail(String message) {
        return new AuthResponse(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public String  getMessage(){ return message; }
    public String  getUserId() { return userId; }

    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message)  { this.message = message; }
    public void setUserId(String userId)    { this.userId  = userId; }
}
