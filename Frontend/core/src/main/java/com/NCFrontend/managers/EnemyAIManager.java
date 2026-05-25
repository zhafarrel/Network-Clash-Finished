package com.NCFrontend.managers;

import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Timer;

public class EnemyAIManager {
    private GameplayScreen screen;

    public EnemyAIManager(GameplayScreen screen) {
        this.screen = screen;
    }

    /**
     * 1. SISTEM DECK KHUSUS AI
     * Dipanggil di GameplayScreen saat inisialisasi untuk menyaring kartu apa
     * saja yang akan dibawa AI sebagai musuh di level ini.
     */
    public Array<String> getAIDeckForLevel(int levelId, String enemyFaction) {
        Array<String> aiDeck = new Array<>();

        if (enemyFaction.equalsIgnoreCase("OMEGA")) {
            // KAMU SEBAGAI SYSADMIN, MELAWAN AI OMEGA
            if (levelId == 1) {
                // LEVEL 1: Beragam malware dasar, DIBAN: BOTNET NODE
                aiDeck.addAll(
                    "Phishing Campaign", "Adware Drone", "Zero-Day Scout", 
                    "SQLi Payload", "Rootkit Worm", "Boot Sector Virus", 
                    "Adware Drone", "Spyware Wasp", "Polymorphic Virus", "Man-in-the-Middle"
                );
            } else if (levelId == 2) {
                // LEVEL 2: Tambahkan kartu Cloud Storage
                aiDeck.addAll("Spyware Wasp", "Crypto-Jacker", "SQLi Payload", "Ransomware Beast", "Adware Drone");
            } else if (levelId >= 3) {
                // LEVEL 3-5: Kombinasi mengerikan dengan kartu Dark Node
                aiDeck.addAll("Ransomware Beast", "Trojan Knight", "C2 Server", "Polymorphic Virus", "Advanced Persistent Threat");
            }
        } else {
            // KAMU SEBAGAI OMEGA, MELAWAN AI SYSADMIN
            if (levelId == 1) {
                // LEVEL 1: Beragam program dasar, DIBAN: DATA MINER
                aiDeck.addAll(
                    "Interrupt Handler", "Mutex Lock", "Packet Sniffer Hound", 
                    "Ping Request", "System Patch", "Emergency Patch Unit", 
                    "IDS", "Load Balancer", "Interrupt Handler", "Packet Sniffer Hound"
                );
            } else if (levelId >= 2) {
                aiDeck.addAll("Load Balancer", "Backup Server", "Threat Hunter", "Honeypot Decoy", "Port Scanner");
            }
        }

        // --- SISTEM AUTO-FILL ---
        // Memastikan deck AI selalu pas 10 kartu. Jika kurang, penuhi dengan kartu dasar yang bervariasi.
        String[] fallbackOmega = {"Adware Drone", "Spyware Wasp", "Rootkit Worm"};
        String[] fallbackSysadmin = {"Interrupt Handler", "Packet Sniffer Hound", "Mutex Lock"};
        
        while (aiDeck.size < 10) {
            if (enemyFaction.equalsIgnoreCase("OMEGA")) {
                aiDeck.add(fallbackOmega[MathUtils.random(fallbackOmega.length - 1)]);
            } else {
                aiDeck.add(fallbackSysadmin[MathUtils.random(fallbackSysadmin.length - 1)]);
            }
        }

        return aiDeck;
    }

    /**
     * 2. LOGIKA GILIRAN (TURN LOGIC)
     */
    public void executeTurn() {
        Gdx.app.log("AI", "Giliran AI dimulai. Mengambil kartu...");

        // 1. AI menarik kartu dari deck ke tangan
        if (screen.enemyDeck.size > 0 && screen.enemyHand.size < screen.MAX_HAND_SIZE) {
            CardActor drawn = screen.enemyDeck.pop();
            drawn.isFaceUp = false; // Kartu musuh tidak perlu terlihat face-up oleh player
            screen.enemyHand.add(drawn);
            Gdx.app.log("AI", "AI menarik kartu: " + drawn.getData().name);
        }

        Gdx.app.log("AI", "AI sedang berpikir...");

        // Beri jeda 1.5 detik agar terlihat natural
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                playCards();
            }
        }, 1.5f);
    }

    /**
     * 3. LOGIKA BERMAIN (BOARD AWARENESS)
     */
    private void playCards() {
        // Reset RAM musuh setiap giliran
        if (screen.enemyProfile.maxRam < 5) screen.enemyProfile.maxRam = 5;
        screen.enemyProfile.currentRam = screen.enemyProfile.maxRam;

        // A. Filter kartu di tangan AI yang harganya cukup dengan RAM AI saat ini
        com.badlogic.gdx.utils.Array<CardActor> playableCards = new com.badlogic.gdx.utils.Array<>();
        for (CardActor card : screen.enemyHand) {
            if (card.getData().ramCost <= screen.enemyProfile.currentRam) {
                playableCards.add(card);
            }
        }

        boolean hasPlayedCard = false;

        if (playableCards.size > 0 && screen.activeLanes.size > 0) {

            // B. Cari jalur yang masih KOSONG di sisi musuh
            com.badlogic.gdx.utils.Array<String> emptyLanes = new com.badlogic.gdx.utils.Array<>();
            for (String lane : screen.activeLanes) {
                if (!screen.enemyActiveCards.containsKey(lane)) {
                    emptyLanes.add(lane);
                }
            }

            if (emptyLanes.size > 0) {
                // Filter kartu yang benar-benar bisa ditaruh di emptyLanes berdasarkan validLane
                com.badlogic.gdx.utils.Array<CardActor> validCardsForLanes = new com.badlogic.gdx.utils.Array<>();
                for (CardActor c : playableCards) {
                    String vLane = "ANY_LANE";
                    try {
                        vLane = (String) c.getData().getClass().getField("validLane").get(c.getData());
                    } catch (Exception e) {}
                    
                    if (vLane == null || vLane.equalsIgnoreCase("ANY_LANE") || emptyLanes.contains(vLane, false)) {
                        validCardsForLanes.add(c);
                    }
                }

                if (validCardsForLanes.size > 0) {
                    // Pilih kartu secara acak
                    CardActor cardToPlay = validCardsForLanes.random();
                    
                    // Cek validLane kartu tersebut
                    String cardValidLane = "ANY_LANE";
                    try {
                        cardValidLane = (String) cardToPlay.getData().getClass().getField("validLane").get(cardToPlay.getData());
                    } catch (Exception e) {}

                    // Pilih lane yang cocok dengan kartu
                    String targetLane;
                    if (cardValidLane != null && !cardValidLane.equalsIgnoreCase("ANY_LANE") && emptyLanes.contains(cardValidLane, false)) {
                        targetLane = cardValidLane;
                    } else {
                        targetLane = emptyLanes.random();
                    }

                    Gdx.app.log("AI", "AI memainkan " + cardToPlay.getData().name + " ke jalur " + targetLane);

                // C. Cari slot index dari lane name
                int slotIdx = -1;
                for (int i = 0; i < screen.boardLanes.length; i++) {
                    if (targetLane.equals(screen.boardLanes[i])) {
                        slotIdx = i;
                        break;
                    }
                }

                if (slotIdx == -1) {
                    Gdx.app.log("AI", "Error: Lane '" + targetLane + "' tidak ditemukan di boardLanes!");
                } else {
                    String slotActorName = "Slot " + slotIdx;
                    com.badlogic.gdx.scenes.scene2d.Actor dropZone = screen.stage.getRoot().findActor(slotActorName);

                    if (dropZone != null) {
                        screen.enemyProfile.currentRam -= cardToPlay.getData().ramCost;
                        screen.enemyHand.removeValue(cardToPlay, true);
                        cardToPlay.setVisible(true);
                        cardToPlay.isFaceUp = true;
                        cardToPlay.isOnBoard = true;
                        cardToPlay.isEnemyCard = true;
                        screen.stage.addActor(cardToPlay); // Pastikan ada di stage

                        // Panggil placeCardInSlot dengan isEnemy=true
                        screen.placeCardInSlot(cardToPlay, targetLane, dropZone, true);
                        hasPlayedCard = true;
                    } else {
                        Gdx.app.log("AI", "Error: Tidak menemukan dropZone bernama '" + slotActorName + "'");
                    }
                }
                } else {
                    Gdx.app.log("AI", "Tidak ada kartu yang valid untuk lane yang kosong saat ini.");
                }
            } else {
                Gdx.app.log("AI", "Semua jalur musuh sudah penuh!");
            }
        } else {
            Gdx.app.log("AI", "AI tidak memiliki kartu atau RAM untuk dimainkan.");
        }

        // D. Selesai bermain, beri jeda 1 detik lalu eksekusi SERANGAN MUSUH, kemudian oper ke Pemain
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                Gdx.app.log("AI", "AI melakukan serangan...");

                // Fase serangan musuh (isPlayerAttacking = false)
                com.NCFrontend.logic.CombatResolver.resolveBoardCombat(screen, false, () -> {
                    Gdx.app.log("AI", "AI mengakhiri giliran, kembalikan ke Pemain.");
                    if (screen.phaseManager != null) {
                        screen.phaseManager.startPlayerTurn();
                    }
                });
            }
        }, 1.0f);
    }
}