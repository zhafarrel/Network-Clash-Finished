package com.NetworkClash.demo.controller;

import com.NetworkClash.demo.entity.UserEntity;
import com.NetworkClash.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth/profile")
@CrossOrigin(origins = "*")
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{id}")
    public ResponseEntity<ProfileRequest> getProfile(@PathVariable String id) {
        Optional<UserEntity> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        UserEntity user = userOpt.get();
        ProfileRequest response = new ProfileRequest();
        response.setMaxLevelSysadmin(user.getMaxLevelSysadmin());
        response.setMaxLevelOmega(user.getMaxLevelOmega());
        response.setCoins(user.getCoins());
        response.setSysadminCollection(user.getSysadminCollection());
        response.setOmegaCollection(user.getOmegaCollection());
        response.setSysadminDeck(user.getSysadminDeck());
        response.setOmegaDeck(user.getOmegaDeck());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}")
    public ResponseEntity<String> saveProfile(@PathVariable String id, @RequestBody ProfileRequest request) {
        Optional<UserEntity> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        UserEntity user = userOpt.get();
        user.setMaxLevelSysadmin(request.getMaxLevelSysadmin());
        user.setMaxLevelOmega(request.getMaxLevelOmega());
        user.setCoins(request.getCoins());
        user.setSysadminCollection(request.getSysadminCollection());
        user.setOmegaCollection(request.getOmegaCollection());
        user.setSysadminDeck(request.getSysadminDeck());
        user.setOmegaDeck(request.getOmegaDeck());

        userRepository.save(user);
        
        return ResponseEntity.ok("Profile updated successfully");
    }
}
