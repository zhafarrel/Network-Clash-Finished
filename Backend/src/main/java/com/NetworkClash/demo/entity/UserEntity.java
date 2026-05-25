package com.NetworkClash.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "players")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    private String id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password; // disimpan sebagai bcrypt hash

    @Column(name = "max_level_sysadmin", columnDefinition = "integer default 1")
    private Integer maxLevelSysadmin = 1;

    @Column(name = "max_level_omega", columnDefinition = "integer default 1")
    private Integer maxLevelOmega = 1;

    @Column(name = "coins", columnDefinition = "integer default 900")
    private Integer coins = 900;

    @Column(name = "sysadmin_collection", columnDefinition = "TEXT")
    private String sysadminCollection = "";

    @Column(name = "omega_collection", columnDefinition = "TEXT")
    private String omegaCollection = "";

    @Column(name = "sysadmin_deck", columnDefinition = "TEXT")
    private String sysadminDeck = "";

    @Column(name = "omega_deck", columnDefinition = "TEXT")
    private String omegaDeck = "";

    public UserEntity() {}

    public UserEntity(String username, String email, String password) {
        this.username = username;
        this.email    = email;
        this.password = password;
    }

    public String getId()       { return id; }
    public String getUsername() { return username; }
    public String getEmail()    { return email; }
    public String getPassword() { return password; }

    public Integer getMaxLevelSysadmin() { return maxLevelSysadmin; }
    public Integer getMaxLevelOmega() { return maxLevelOmega; }
    public Integer getCoins() { return coins; }
    public String getSysadminCollection() { return sysadminCollection; }
    public String getOmegaCollection() { return omegaCollection; }
    public String getSysadminDeck() { return sysadminDeck; }
    public String getOmegaDeck() { return omegaDeck; }

    public void setId(String id)             { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email)       { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    public void setMaxLevelSysadmin(Integer maxLevelSysadmin) { this.maxLevelSysadmin = maxLevelSysadmin; }
    public void setMaxLevelOmega(Integer maxLevelOmega) { this.maxLevelOmega = maxLevelOmega; }
    public void setCoins(Integer coins) { this.coins = coins; }
    public void setSysadminCollection(String sysadminCollection) { this.sysadminCollection = sysadminCollection; }
    public void setOmegaCollection(String omegaCollection) { this.omegaCollection = omegaCollection; }
    public void setSysadminDeck(String sysadminDeck) { this.sysadminDeck = sysadminDeck; }
    public void setOmegaDeck(String omegaDeck) { this.omegaDeck = omegaDeck; }
}
