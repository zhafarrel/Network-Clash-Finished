package com.NCFrontend.logic;

import com.badlogic.gdx.utils.Array;
import java.util.Random;
import com.NCFrontend.managers.GachaCollectionManager;

/**
 * GachaPool — Pool kartu gacha berdasarkan sistem rank 4-tier.
 * * Mapping Image ID Disesuaikan dengan Lane:
 * 01-04: LocalHost
 * 05-08: Cloud Storage
 * 09-12: DMZ
 * 13-16: Dark Node
 * 17-20: Wildcard
 *
 * SYSADMIN (Programs):
 * [LocalHost]
 * prog_01 = Firewall Golem (SR)
 * prog_02 = Anti-Virus Paladin (SR)
 * prog_03 = Kernel Guardian (SSR)
 * prog_04 = Mutex Lock (R)
 * [Cloud Storage]
 * prog_05 = Data Miner (R)
 * prog_06 = Load Balancer (R)
 * prog_07 = Backup Server (SR)
 * prog_08 = Interrupt Handler (C)
 * [DMZ]
 * prog_09 = IDS (R)
 * prog_10 = Reverse Proxy Shield (SR)
 * prog_11 = Web App Firewall (SSR)
 * prog_12 = Port Scanner (SR)
 * [Dark Node]
 * prog_13 = Honeypot Decoy (R)
 * prog_14 = Traceroute Sentinel (SR)
 * prog_15 = Threat Hunter (R)
 * prog_16 = Sandbox Environment (SSR)
 * [Wildcard]
 * prog_17 = Packet Sniffer Hound (C)
 * prog_18 = Emergency Patch Unit (R)
 * prog_19 = Mobile Proxy (R)
 * prog_20 = System Admin Avatar (SSR)
 *
 * OMEGA (Malware):
 * [LocalHost]
 * malw_01 = Rootkit Worm (R)
 * malw_02 = Boot Sector Virus (R)
 * malw_03 = Logic Bomb (SSR)
 * malw_04 = Privilege Escalator (SR)
 * [Cloud Storage]
 * malw_05 = Spyware Wasp (C)
 * malw_06 = Crypto-Jacker (SSR)
 * malw_07 = Data Exfiltrator (SR)
 * malw_08 = Shadow Instance (SR)
 * [DMZ]
 * malw_09 = DDoS Swarm (SR)
 * malw_10 = SQLi Payload (R)
 * malw_11 = Cross-Site Scripter (SSR)
 * malw_12 = Ping of Death (SR)
 * [Dark Node]
 * malw_13 = Ransomware Beast (SR)
 * malw_14 = Trojan Knight (SR)
 * malw_15 = C2 Server (SSR)
 * malw_16 = Polymorphic Virus (R)
 * [Wildcard]
 * malw_17 = Botnet Node (C)
 * malw_18 = Adware Drone (C)
 * malw_19 = Zero-Day Scout (R)
 * malw_20 = APT (SSR)
 *
 * SCRIPTS (Shared, dibagi per faction):
 * scpt_01 = Ping Request (Sysadmin, C)
 * scpt_02 = System Patch (Sysadmin, R)
 * scpt_03 = Clear Cache (Sysadmin, SR)
 * scpt_04 = Deep Packet Inspection(Sysadmin, SR)
 * scpt_05 = Man-in-the-Middle (Omega, R)
 * scpt_06 = Phishing Campaign (Omega, R)
 * scpt_07 = Zero-Day Exploit (Omega, SR)
 * scpt_08 = Fork Bomb (Omega, SSR)
 */
public class GachaPool {

    // =====================================================================
    // KONSTANTA RARITY
    // =====================================================================
    public static final String RARITY_SSR = "🌟 SSR";
    public static final String RARITY_SR = "⭐ SR";
    public static final String RARITY_R = "🔹 R";
    public static final String RARITY_C = "⚪ C";

    private static final Random random = new Random();

    // =====================================================================
    // POOL KARTU SYSADMIN
    // =====================================================================

    /** SSR Sysadmin — 4 kartu */
    private static final String[] SYSADMIN_SSR = {
            "prog_03", // Kernel Guardian (LocalHost)
            "prog_11", // Web App Firewall (DMZ)
            "prog_16", // Sandbox Environment (Dark Node)
            "prog_20" // System Admin Avatar (Wildcard)
    };

    /** SR Sysadmin — 8 kartu */
    private static final String[] SYSADMIN_SR = {
            "prog_01", // Firewall Golem (LocalHost)
            "prog_02", // Anti-Virus Paladin (LocalHost)
            "prog_07", // Backup Server (Cloud Storage)
            "prog_10", // Reverse Proxy Shield (DMZ)
            "prog_12", // Port Scanner (DMZ)
            "prog_14", // Traceroute Sentinel (Dark Node)
            "scpt_03", // Clear Cache
            "scpt_04" // Deep Packet Inspection
    };

    /** R Sysadmin — 9 kartu */
    private static final String[] SYSADMIN_R = {
            "prog_04", // Mutex Lock (LocalHost)
            "prog_05", // Data Miner (Cloud Storage)
            "prog_06", // Load Balancer (Cloud Storage)
            "prog_09", // IDS (DMZ)
            "prog_13", // Honeypot Decoy (Dark Node)
            "prog_15", // Threat Hunter (Dark Node)
            "prog_18", // Emergency Patch Unit (Wildcard)
            "prog_19", // Mobile Proxy (Wildcard)
            "scpt_02" // System Patch
    };

    /** C Sysadmin — 3 kartu */
    private static final String[] SYSADMIN_C = {
            "prog_08", // Interrupt Handler (Cloud Storage)
            "prog_17", // Packet Sniffer Hound (Wildcard)
            "scpt_01" // Ping Request
    };

    // =====================================================================
    // POOL KARTU OMEGA
    // =====================================================================

    /** SSR Omega — 6 kartu */
    private static final String[] OMEGA_SSR = {
            "malw_03", // Logic Bomb (LocalHost)
            "malw_06", // Crypto-Jacker (Cloud Storage)
            "malw_11", // Cross-Site Scripter (DMZ)
            "malw_15", // C2 Server (Dark Node)
            "malw_20", // APT (Wildcard)
            "scpt_08" // Fork Bomb
    };

    /** SR Omega — 8 kartu */
    private static final String[] OMEGA_SR = {
            "malw_04", // Privilege Escalator (LocalHost)
            "malw_07", // Data Exfiltrator (Cloud Storage)
            "malw_08", // Shadow Instance (Cloud Storage)
            "malw_09", // DDoS Swarm (DMZ)
            "malw_12", // Ping of Death (DMZ)
            "malw_13", // Ransomware Beast (Dark Node)
            "malw_14", // Trojan Knight (Dark Node)
            "scpt_07" // Zero-Day Exploit
    };

    /** R Omega — 7 kartu */
    private static final String[] OMEGA_R = {
            "malw_01", // Rootkit Worm (LocalHost)
            "malw_02", // Boot Sector Virus (LocalHost)
            "malw_10", // SQLi Payload (DMZ)
            "malw_16", // Polymorphic Virus (Dark Node)
            "malw_19", // Zero-Day Scout (Wildcard)
            "scpt_05", // Man-in-the-Middle
            "scpt_06" // Phishing Campaign
    };

    /** C Omega — 3 kartu */
    private static final String[] OMEGA_C = {
            "malw_05", // Spyware Wasp (Cloud Storage)
            "malw_17", // Botnet Node (Wildcard)
            "malw_18" // Adware Drone (Wildcard)
    };

    // =====================================================================
    // STARTER PACK POOLS — Pull 10x Pertama
    // Hanya LocalHost, DMZ, Wildcard, dan Script.
    // Cloud Storage dan Dark Node DIBLOKIR.
    // =====================================================================

    /** SSR Starter Sysadmin */
    private static final String[] SYSADMIN_STARTER_SSR = {
            "prog_03", // Kernel Guardian (LocalHost)
            "prog_11", // Web App Firewall (DMZ)
            "prog_20" // System Admin Avatar (Wildcard)
    };

    /** SR Starter Sysadmin */
    private static final String[] SYSADMIN_STARTER_SR = {
            "prog_01", // Firewall Golem (LocalHost)
            "prog_02", // Anti-Virus Paladin (LocalHost)
            "prog_10", // Reverse Proxy Shield (DMZ)
            "prog_12", // Port Scanner (DMZ)
            "scpt_03", // Clear Cache
            "scpt_04" // Deep Packet Inspection
    };

    /** R Starter Sysadmin */
    private static final String[] SYSADMIN_STARTER_R = {
            "prog_04", // Mutex Lock (LocalHost)
            "prog_09", // IDS (DMZ)
            "prog_18", // Emergency Patch Unit (Wildcard)
            "prog_19", // Mobile Proxy (Wildcard)
            "scpt_02" // System Patch
    };

    /** C Starter Sysadmin */
    private static final String[] SYSADMIN_STARTER_C = {
            "prog_17", // Packet Sniffer Hound (Wildcard)
            "scpt_01" // Ping Request
    };

    /** SSR Starter Omega */
    private static final String[] OMEGA_STARTER_SSR = {
            "malw_03", // Logic Bomb (LocalHost)
            "malw_11", // Cross-Site Scripter (DMZ)
            "malw_20", // APT (Wildcard)
            "scpt_08" // Fork Bomb
    };

    /** SR Starter Omega */
    private static final String[] OMEGA_STARTER_SR = {
            "malw_04", // Privilege Escalator (LocalHost)
            "malw_09", // DDoS Swarm (DMZ)
            "malw_12", // Ping of Death (DMZ)
            "scpt_07" // Zero-Day Exploit
    };

    /** R Starter Omega */
    private static final String[] OMEGA_STARTER_R = {
            "malw_01", // Rootkit Worm (LocalHost)
            "malw_02", // Boot Sector Virus (LocalHost)
            "malw_10", // SQLi Payload (DMZ)
            "malw_19", // Zero-Day Scout (Wildcard)
            "scpt_05", // Man-in-the-Middle
            "scpt_06" // Phishing Campaign
    };

    /** C Starter Omega */
    private static final String[] OMEGA_STARTER_C = {
            "malw_17", // Botnet Node (Wildcard)
            "malw_18" // Adware Drone (Wildcard)
    };

    // =====================================================================
    // PUBLIC API
    // =====================================================================

    public static Array<GachaResult> pullCards(String faction, int count) {
        Array<GachaResult> results = new Array<>();
        boolean isSysadmin = faction.equalsIgnoreCase("Sysadmin");

        boolean guaranteedSROrAbove = (count >= 10);
        boolean srGuaranteeUsed = false;

        int pityCount = GachaCollectionManager.getPityCount(faction);

        for (int i = 0; i < count; i++) {
            pityCount++;

            boolean isLastPull = (i == count - 1);
            String rarity;

            if (pityCount >= 30) {
                rarity = RARITY_SSR;
                pityCount = 0;
                srGuaranteeUsed = true;
            } else if (guaranteedSROrAbove && isLastPull && !srGuaranteeUsed) {
                rarity = rollRarityAtLeastSR();
            } else {
                rarity = rollRarity();
            }

            if (rarity.equals(RARITY_SSR)) {
                pityCount = 0;
                srGuaranteeUsed = true;
            } else if (!srGuaranteeUsed && rarity.equals(RARITY_SR)) {
                srGuaranteeUsed = true;
            }

            String cardId = pickCardFromPool(isSysadmin, rarity);
            results.add(new GachaResult(cardId, rarity));
        }

        GachaCollectionManager.setPityCount(faction, pityCount);
        return results;
    }

    // =====================================================================
    // STARTER PACK LOGIC
    // =====================================================================

    public static Array<GachaResult> pullStarterCards(String faction) {
        Array<GachaResult> results = new Array<>();
        boolean isSysadmin = faction.equalsIgnoreCase("Sysadmin");
        boolean srGuaranteeUsed = false;

        int pityCount = GachaCollectionManager.getPityCount(faction);

        for (int i = 0; i < 10; i++) {
            pityCount++;

            String rarity;
            boolean isLastPull = (i == 9);

            if (pityCount >= 30) {
                rarity = RARITY_SSR;
                pityCount = 0;
                srGuaranteeUsed = true;
            } else if (isLastPull && !srGuaranteeUsed) {
                rarity = rollRarityAtLeastSR();
            } else {
                rarity = rollRarity();
            }

            if (rarity.equals(RARITY_SSR)) {
                pityCount = 0;
                srGuaranteeUsed = true;
            } else if (rarity.equals(RARITY_SR)) {
                srGuaranteeUsed = true;
            }

            String cardId;

            // Slot Allocation: 0-2 (Local), 3-5 (DMZ), 6-9 (Random Starter)
            if (i < 3) {
                if (rarity.equals(RARITY_C))
                    rarity = RARITY_R; // Starter Buff
                cardId = pickStarterLaneCard(isSysadmin, true, rarity);
            } else if (i < 6) {
                if (rarity.equals(RARITY_C))
                    rarity = RARITY_R; // Starter Buff
                cardId = pickStarterLaneCard(isSysadmin, false, rarity);
            } else {
                cardId = pickStarterCardFromPool(isSysadmin, rarity);
            }

            results.add(new GachaResult(cardId, rarity));
        }

        results.shuffle();
        GachaCollectionManager.setPityCount(faction, pityCount);
        return results;
    }

    /**
     * Helper ID untuk LocalHost / DMZ Starter Pack.
     */
    private static String pickStarterLaneCard(boolean isSysadmin, boolean isLocalHost, String rarity) {
        String[] pool;

        if (isSysadmin) {
            if (isLocalHost) {
                switch (rarity) {
                    case RARITY_SSR:
                        pool = new String[] { "prog_03" };
                        break;
                    case RARITY_SR:
                        pool = new String[] { "prog_01", "prog_02" };
                        break;
                    default:
                        pool = new String[] { "prog_04" };
                        break;
                }
            } else { // DMZ
                switch (rarity) {
                    case RARITY_SSR:
                        pool = new String[] { "prog_11" };
                        break;
                    case RARITY_SR:
                        pool = new String[] { "prog_10", "prog_12" };
                        break;
                    default:
                        pool = new String[] { "prog_09" };
                        break;
                }
            }
        } else {
            if (isLocalHost) {
                switch (rarity) {
                    case RARITY_SSR:
                        pool = new String[] { "malw_03" };
                        break;
                    case RARITY_SR:
                        pool = new String[] { "malw_04" };
                        break;
                    default:
                        pool = new String[] { "malw_01", "malw_02" };
                        break;
                }
            } else { // DMZ
                switch (rarity) {
                    case RARITY_SSR:
                        pool = new String[] { "malw_11" };
                        break;
                    case RARITY_SR:
                        pool = new String[] { "malw_09", "malw_12" };
                        break;
                    default:
                        pool = new String[] { "malw_10" };
                        break;
                }
            }
        }

        return pool[random.nextInt(pool.length)];
    }

    private static String rollRarity() {
        int roll = random.nextInt(100);
        if (roll < 3)
            return RARITY_SSR;
        if (roll < 18)
            return RARITY_SR;
        if (roll < 60)
            return RARITY_R;
        return RARITY_C;
    }

    private static String rollRarityAtLeastSR() {
        int roll = random.nextInt(100);
        if (roll < 17)
            return RARITY_SSR;
        return RARITY_SR;
    }

    private static String pickCardFromPool(boolean isSysadmin, String rarity) {
        String[] pool;
        if (isSysadmin) {
            switch (rarity) {
                case RARITY_SSR:
                    pool = SYSADMIN_SSR;
                    break;
                case RARITY_SR:
                    pool = SYSADMIN_SR;
                    break;
                case RARITY_R:
                    pool = SYSADMIN_R;
                    break;
                default:
                    pool = SYSADMIN_C;
                    break;
            }
        } else {
            switch (rarity) {
                case RARITY_SSR:
                    pool = OMEGA_SSR;
                    break;
                case RARITY_SR:
                    pool = OMEGA_SR;
                    break;
                case RARITY_R:
                    pool = OMEGA_R;
                    break;
                default:
                    pool = OMEGA_C;
                    break;
            }
        }
        return pool[random.nextInt(pool.length)];
    }

    private static String pickStarterCardFromPool(boolean isSysadmin, String rarity) {
        String[] pool;
        if (isSysadmin) {
            switch (rarity) {
                case RARITY_SSR:
                    pool = SYSADMIN_STARTER_SSR;
                    break;
                case RARITY_SR:
                    pool = SYSADMIN_STARTER_SR;
                    break;
                case RARITY_R:
                    pool = SYSADMIN_STARTER_R;
                    break;
                default:
                    pool = SYSADMIN_STARTER_C;
                    break;
            }
        } else {
            switch (rarity) {
                case RARITY_SSR:
                    pool = OMEGA_STARTER_SSR;
                    break;
                case RARITY_SR:
                    pool = OMEGA_STARTER_SR;
                    break;
                case RARITY_R:
                    pool = OMEGA_STARTER_R;
                    break;
                default:
                    pool = OMEGA_STARTER_C;
                    break;
            }
        }
        return pool[random.nextInt(pool.length)];
    }

    public static int getExecuteRamCost(String cardId) {
        String[][] highRarity = {
            SYSADMIN_SSR, SYSADMIN_SR, OMEGA_SSR, OMEGA_SR,
            SYSADMIN_STARTER_SSR, SYSADMIN_STARTER_SR, OMEGA_STARTER_SSR, OMEGA_STARTER_SR
        };
        for (String[] arr : highRarity) {
            for (String id : arr) {
                if (id != null && id.equals(cardId)) {
                    return 2;
                }
            }
        }
        return 1;
    }

    public static class GachaResult {
        public final String cardId;
        public final String rarity;

        public GachaResult(String cardId, String rarity) {
            this.cardId = cardId;
            this.rarity = rarity;
        }
    }
}