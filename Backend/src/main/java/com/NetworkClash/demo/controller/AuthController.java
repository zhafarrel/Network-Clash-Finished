package com.NetworkClash.demo.controller;

import com.NetworkClash.demo.entity.UserEntity;
import com.NetworkClash.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Controller untuk autentikasi pemain Network Clash.
 *
 * Endpoint:
 *   POST /api/auth/register  — daftar akun baru
 *   POST /api/auth/login     — masuk dengan akun yang sudah ada
 *
 * Format request JSON (kedua endpoint):
 *   { "email": "...", "password": "...", "username": "..." }
 *   (username hanya wajib saat register)
 *
 * Format response JSON:
 *   { "success": true/false, "message": "...", "userId": "..." }
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Izinkan request dari mana saja (termasuk LibGDX desktop)
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ================================================================
    // POST /api/auth/register
    // ================================================================
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {

        String email    = request.getEmail();
        String password = request.getPassword();
        String username = request.getUsername();

        // --- Validasi input ---
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(AuthResponse.fail("Email tidak boleh kosong."));
        }
        if (password == null || password.length() < 6) {
            return ResponseEntity.badRequest().body(AuthResponse.fail("Password minimal 6 karakter."));
        }
        if (username == null || username.isBlank()) {
            // Jika username tidak dikirim, gunakan bagian lokal dari email
            username = email.split("@")[0];
        }

        // --- Cek duplikat email ---
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(AuthResponse.fail("Email sudah terdaftar. Silakan login."));
        }

        // --- Simpan user baru dengan password yang di-hash ---
        String hashedPassword = passwordEncoder.encode(password);
        UserEntity newUser = new UserEntity(username, email, hashedPassword);
        userRepository.save(newUser);

        return ResponseEntity.ok(AuthResponse.ok(newUser.getId(), "Registrasi berhasil! Selamat datang, " + username + "."));
    }

    // ================================================================
    // POST /api/auth/login
    // ================================================================
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {

        String email    = request.getEmail();
        String password = request.getPassword();

        // --- Validasi input ---
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(AuthResponse.fail("Email dan password tidak boleh kosong."));
        }

        // --- Cari user berdasarkan email ---
        Optional<UserEntity> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(AuthResponse.fail("Email tidak ditemukan."));
        }

        UserEntity user = userOpt.get();

        // --- Cocokkan password dengan hash di database ---
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(AuthResponse.fail("Password salah."));
        }

        return ResponseEntity.ok(AuthResponse.ok(user.getId(), "Login berhasil! Selamat datang kembali, " + user.getUsername() + "."));
    }
}
