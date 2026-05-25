package com.NCFrontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

/**
 * Manager untuk komunikasi dengan backend Network Clash (Spring Boot).
 * Base URL: http://localhost:8080
 *
 * Endpoint:
 *   POST /api/auth/register  — daftar akun baru
 *   POST /api/auth/login     — masuk dengan akun yang sudah ada
 *
 * Format JSON request:
 *   { "email": "...", "password": "...", "username": "..." }
 *
 * Format JSON response dari server:
 *   { "success": true/false, "message": "...", "userId": "..." }
 */
public class NetworkClashAuthManager {

    private static final String BASE_URL = "https://network-clash-production.up.railway.app";

    /** Callback yang dipanggil setelah request selesai (berhasil atau gagal). */
    public interface AuthCallback {
        void onSuccess(String userId, String message);
        void onFailed(String errorMessage);
    }

    /**
     * Daftar akun baru.
     * @param email    email player
     * @param password password (min 6 karakter)
     * @param username nama tampilan (opsional; jika kosong, backend akan generate dari email)
     * @param callback dipanggil di main thread setelah response diterima
     */
    public static void register(String email, String password, String username, AuthCallback callback) {
        String json = buildJson(email, password, username);
        sendRequest("/api/auth/register", json, callback);
    }

    /**
     * Login dengan akun yang sudah ada.
     * @param email    email player
     * @param password password
     * @param callback dipanggil di main thread setelah response diterima
     */
    public static void login(String email, String password, AuthCallback callback) {
        String json = buildJson(email, password, null);
        sendRequest("/api/auth/login", json, callback);
    }

    // ---- Private helpers ----

    private static String buildJson(String email, String password, String username) {
        if (username != null && !username.isEmpty()) {
            // Escape karakter khusus sederhana
            return "{\"email\":\"" + escape(email)
                + "\",\"password\":\"" + escape(password)
                + "\",\"username\":\"" + escape(username) + "\"}";
        } else {
            return "{\"email\":\"" + escape(email)
                + "\",\"password\":\"" + escape(password) + "\"}";
        }
    }

    /** Escape backslash dan double-quote di dalam nilai string JSON. */
    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void sendRequest(String endpoint, String jsonBody, AuthCallback callback) {
        HttpRequestBuilder builder = new HttpRequestBuilder();
        Net.HttpRequest request = builder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(BASE_URL + endpoint)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .build();
        request.setTimeOut(60000); // Tunggu sampai 60 detik untuk Railway "cold start"
        request.setContent(jsonBody);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String body = httpResponse.getResultAsString();
                Gdx.app.log("Auth", "Response: " + body);

                try {
                    JsonReader reader = new JsonReader();
                    JsonValue  json   = reader.parse(body);

                    boolean success = json.getBoolean("success", false);
                    String  message = json.getString("message", "Terjadi kesalahan.");
                    String  userId  = json.getString("userId", null);

                    if (success && userId != null) {
                        Gdx.app.postRunnable(() -> callback.onSuccess(userId, message));
                    } else {
                        Gdx.app.postRunnable(() -> callback.onFailed(message));
                    }
                } catch (Exception e) {
                    Gdx.app.error("Auth", "Gagal parse response: " + e.getMessage());
                    Gdx.app.postRunnable(() -> callback.onFailed("Gagal membaca respon server."));
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("Auth", "HTTP request gagal: " + t.getMessage());
                Gdx.app.postRunnable(() -> callback.onFailed(
                    "Tidak bisa terhubung ke server.\nPastikan backend berjalan di localhost:8080."
                ));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> callback.onFailed("Request dibatalkan."));
            }
        });
    }
}
