package com.NetworkClash.demo.controller;

public class ProfileRequest {
    private Integer maxLevelSysadmin;
    private Integer maxLevelOmega;
    private Integer coins;
    private String sysadminCollection;
    private String omegaCollection;
    private String sysadminDeck;
    private String omegaDeck;

    public ProfileRequest() {}

    public Integer getMaxLevelSysadmin() { return maxLevelSysadmin; }
    public void setMaxLevelSysadmin(Integer maxLevelSysadmin) { this.maxLevelSysadmin = maxLevelSysadmin; }

    public Integer getMaxLevelOmega() { return maxLevelOmega; }
    public void setMaxLevelOmega(Integer maxLevelOmega) { this.maxLevelOmega = maxLevelOmega; }

    public Integer getCoins() { return coins; }
    public void setCoins(Integer coins) { this.coins = coins; }

    public String getSysadminCollection() { return sysadminCollection; }
    public void setSysadminCollection(String sysadminCollection) { this.sysadminCollection = sysadminCollection; }

    public String getOmegaCollection() { return omegaCollection; }
    public void setOmegaCollection(String omegaCollection) { this.omegaCollection = omegaCollection; }

    public String getSysadminDeck() { return sysadminDeck; }
    public void setSysadminDeck(String sysadminDeck) { this.sysadminDeck = sysadminDeck; }

    public String getOmegaDeck() { return omegaDeck; }
    public void setOmegaDeck(String omegaDeck) { this.omegaDeck = omegaDeck; }
}
