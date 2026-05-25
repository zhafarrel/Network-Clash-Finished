package com.NCFrontend.managers;

import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.NCFrontend.models.PlayerData;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

public class GamePhaseManager {
    public enum GamePhase {
        INIT, LANE_SETUP, PLAYER_DRAW, PLAYER_MAIN, ENEMY_TURN, WIN, LOSE
    }

    private GameplayScreen screen;
    public GamePhase currentPhase = GamePhase.PLAYER_DRAW;
    private boolean isFirstTurn = true;

    public GamePhaseManager(GameplayScreen screen) {
        this.screen = screen;
    }

    public void triggerGameOver(boolean isWin) {
        if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE)
            return;

        if (isWin) {
            currentPhase = GamePhase.WIN;
            screen.uiManager.updatePhaseLabel("SISTEM AMAN: VICTORY!", Color.GOLD);
        } else {
            currentPhase = GamePhase.LOSE;
            screen.uiManager.updatePhaseLabel("SISTEM CRITICAL: DEFEAT!", Color.FIREBRICK);
        }

        Gdx.input.setInputProcessor(null);

        BitmapFont bigFont = new BitmapFont();
        Label.LabelStyle bigLabelStyle = new Label.LabelStyle(bigFont, isWin ? Color.GOLD : Color.FIREBRICK);

        Label gameOverLabel = new Label(isWin ? "VICTORY!" : "DEFEAT!", bigLabelStyle);
        gameOverLabel.setFontScale(5f);
        gameOverLabel.setAlignment(Align.center);

        Table centerTable = new Table();
        centerTable.setFillParent(true);
        centerTable.add(gameOverLabel).center();

        screen.stage.addActor(centerTable);

        for (CardActor c : screen.activeCards.values()) {
            c.clearActions();
            c.addAction(Actions.parallel(Actions.fadeOut(1f), Actions.scaleTo(0, 0, 1f)));
        }

        for (CardActor c : screen.enemyActiveCards.values()) {
            c.clearActions();
            c.addAction(Actions.parallel(Actions.fadeOut(1f), Actions.scaleTo(0, 0, 1f)));
        }

        for (CardActor c : screen.hand) {
            c.clearActions();
            c.addAction(Actions.parallel(Actions.fadeOut(1f), Actions.scaleTo(0, 0, 1f)));
        }
    }

    public void startPlayerTurn() {
        if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE)
            return;

        currentPhase = GamePhase.PLAYER_DRAW;

        // Label faksi yang benar
        boolean isOmega = screen.playerProfile != null &&
                screen.playerProfile.faction.equalsIgnoreCase("OMEGA");
        screen.uiManager.updatePhaseLabel(
                isOmega ? "GILIRAN: O.M.E.G.A" : "GILIRAN: SYSADMIN",
                isOmega ? Color.RED : Color.CYAN);

        // --- SISTEM RAM ---
        PlayerData pProfile = screen.playerProfile;
        if (pProfile.maxRam < 5)
            pProfile.maxRam = 5;
        pProfile.currentRam = pProfile.maxRam;
        screen.uiManager.updateRamLabel(pProfile.currentRam, pProfile.maxRam);

        if (isFirstTurn) {
            isFirstTurn = false;
            // Level 4 OMEGA: inisialisasi Honeypot di turn pertama
            if (isOmega && screen.levelId == 4) {
                initHoneypotForOmega();
            }
            float delay = 0.3f;
            for (int i = 0; i < 6; i++) {
                screen.stage.addAction(Actions.delay(i * delay, Actions.run(() -> screen.drawCard())));
            }
            screen.stage.addAction(Actions.delay(6 * delay, Actions.run(() -> {
                currentPhase = GamePhase.PLAYER_MAIN;
                screen.uiManager.setEndTurnButtonEnabled(true);
            })));
        } else {
            screen.drawCard();

            for (com.badlogic.gdx.utils.ObjectMap.Entry<String, CardActor> entry : screen.activeCards) {
                CardActor c = entry.value;

                // Un-floop
                if (c.isFlooped) {
                    c.isFlooped = false;
                    c.addAction(Actions.rotateTo(0, 0.4f, Interpolation.smooth));
                }
                // Hapus Stealth setelah 1 giliran (Level 3 OMEGA Shadow Protocol)
                if (c.isStealthed) {
                    c.isStealthed = false;
                    Gdx.app.log("ShadowProtocol", c.getData().name + " keluar dari Stealth.");
                }
                // Hapus Lockdown di awal giliran baru (Level 5 OMEGA)
                if (c.isLockedDown) {
                    c.isLockedDown = false;
                }
                // Hapus Silence (dari Preemption / Isolation) — efek hanya 1 giliran
                if (c.isSilenced) {
                    c.isSilenced = false;
                    c.addAction(Actions.color(com.badlogic.gdx.graphics.Color.WHITE, 0.3f));
                }
            }
            // Reset state kartu MUSUH juga (un-floop, un-silence)
            for (com.badlogic.gdx.utils.ObjectMap.Entry<String, CardActor> entry : screen.enemyActiveCards) {
                CardActor c = entry.value;
                if (c.isFlooped) {
                    c.isFlooped = false;
                    c.addAction(Actions.rotateTo(0, 0.4f, Interpolation.smooth));
                }
                if (c.isSilenced) {
                    c.isSilenced = false;
                    c.addAction(Actions.color(com.badlogic.gdx.graphics.Color.WHITE, 0.3f));
                }
            }
            // Bersihkan lockdown lane
            screen.lockdownLane = null;

            currentPhase = GamePhase.PLAYER_MAIN;
            screen.uiManager.setEndTurnButtonEnabled(true);
        }
    }

    public void endPlayerTurn() {
        if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE)
            return;

        // ========== INCREMENT TURN COUNTER ==========
        screen.turnCounter++;
        Gdx.app.log("GamePhase", "=== Giliran #" + screen.turnCounter + " Berakhir ===");
        // ============================================

        screen.uiManager.updatePhaseLabel("BATTLE PHASE", Color.ORANGE);

        // --- MEMICU SKILL AKHIR GILIRAN (ON TURN END) untuk SEMUA kartu ---
        for (CardActor c : screen.activeCards.values()) {
            if (c.getData().abilities != null) {
                for (com.NCFrontend.logic.CardAbility ability : c.getData().abilities) {
                    ability.onTurnEnd(c, screen);
                }
            }
        }
        // Picu juga untuk kartu MUSUH
        for (CardActor c : screen.enemyActiveCards.values()) {
            if (c.getData().abilities != null) {
                for (com.NCFrontend.logic.CardAbility ability : c.getData().abilities) {
                    ability.onTurnEnd(c, screen);
                }
            }
        }
        // ----------------------------------------------------------------

        // Jalankan Board Events (Level Effects) secara berurutan dengan delay
        processBoardEvents(() -> {
            if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE) return;

            screen.uiManager.updatePhaseLabel("BATTLE PHASE", Color.ORANGE);
            com.NCFrontend.logic.CombatResolver.resolveBoardCombat(screen, true, new Runnable() {
                @Override
                public void run() {
                    if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE)
                        return;

                    currentPhase = GamePhase.ENEMY_TURN;
                    boolean enemyIsOmega = screen.enemyProfile != null &&
                            screen.enemyProfile.faction.equalsIgnoreCase("OMEGA");
                    screen.uiManager.updatePhaseLabel(
                            enemyIsOmega ? "GILIRAN: O.M.E.G.A" : "GILIRAN: SYSADMIN",
                            enemyIsOmega ? Color.RED : Color.CYAN);
                    if (screen.botController != null) {
                        screen.botController.executeTurn();
                    }
                }
            });
        });
    }

    private void processBoardEvents(final Runnable onComplete) {
        com.badlogic.gdx.scenes.scene2d.actions.SequenceAction seq = Actions.sequence();
        boolean hasAnyEvent = false;

        // =================================================================
        // EFEK SPESIAL LEVEL 3: "DATA LEAK"
        // =================================================================
        if (screen.levelId == 3) {
            String darkNodeLane = findLaneNameForDarkNode();
            if (darkNodeLane != null) {
                CardActor enemyInDarkNode = screen.enemyActiveCards.get(darkNodeLane);
                CardActor playerInDarkNode = screen.activeCards.get(darkNodeLane);
                if (enemyInDarkNode != null && playerInDarkNode == null) {
                    hasAnyEvent = true;
                    seq.addAction(Actions.run(() -> {
                        screen.uiManager.updatePhaseLabel("BOARD EVENT", Color.PURPLE);
                        triggerDataLeak(darkNodeLane);
                    }));
                    seq.addAction(Actions.delay(1.5f));
                }
            }
        }

        // =================================================================
        // EFEK SPESIAL LEVEL 4: "DMZ HAZARD"
        // =================================================================
        if (screen.levelId == 4 || screen.levelId == 5) {
            String dmzLane = null;
            for (String lane : screen.boardLanes) {
                if ("DMZ".equalsIgnoreCase(lane)) { dmzLane = lane; break; }
            }
            if (dmzLane != null && (screen.activeCards.containsKey(dmzLane) || screen.enemyActiveCards.containsKey(dmzLane))) {
                hasAnyEvent = true;
                seq.addAction(Actions.run(() -> {
                    screen.uiManager.updatePhaseLabel("BOARD EVENT", Color.PURPLE);
                    applyDmzHazard();
                }));
                seq.addAction(Actions.delay(1.5f));
            }
        }

        // =================================================================
        // EFEK SPESIAL LEVEL 5: "FORK BOMB PROTOCOL"
        // =================================================================
        if (screen.levelId == 5 && screen.turnCounter % 6 == 0) {
            boolean hasOccupied = false;
            for (String lane : screen.boardLanes) {
                if (lane != null && (screen.activeCards.containsKey(lane) || screen.enemyActiveCards.containsKey(lane))) {
                    hasOccupied = true; break;
                }
            }
            if (hasOccupied) {
                hasAnyEvent = true;
                seq.addAction(Actions.run(() -> {
                    screen.uiManager.updatePhaseLabel("BOARD EVENT", Color.PURPLE);
                    triggerForkBombProtocol();
                }));
                seq.addAction(Actions.delay(2.0f));
            }
        }

        // =================================================================
        // EFEK SPESIAL LEVEL 5 OMEGA: "SYSTEM LOCKDOWN"
        // =================================================================
        boolean isOmega = screen.playerProfile != null && screen.playerProfile.faction.equalsIgnoreCase("OMEGA");
        if (isOmega && screen.levelId == 5 && screen.turnCounter % 5 == 0) {
            hasAnyEvent = true;
            seq.addAction(Actions.run(() -> {
                screen.uiManager.updatePhaseLabel("BOARD EVENT", Color.PURPLE);
                triggerSystemLockdown();
            }));
            seq.addAction(Actions.delay(1.5f));
        }

        if (!hasAnyEvent) {
            onComplete.run();
            return;
        }

        seq.addAction(Actions.run(onComplete));
        screen.stage.addAction(seq);
    }

    private void triggerDataLeak(String darkNodeLane) {
        if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE) return;
        CardActor enemyInDarkNode = screen.enemyActiveCards.get(darkNodeLane);
        if (enemyInDarkNode == null) return;
        
        int leakDamage = 2;
        screen.playerProfile.takeDamage(leakDamage);
        screen.uiManager.updateHP();

        screen.uiManager.showNotification(
                "⚠ DATA LEAK AKTIF! ⚠\n" +
                "Dark Node tidak terjaga!\n" +
                "Sysadmin terkena -" + leakDamage + " DAMAGE!");

        com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pix.setColor(1, 0, 0, 0f);
        pix.fill();
        com.badlogic.gdx.graphics.Texture flashTex = new com.badlogic.gdx.graphics.Texture(pix);
        pix.dispose();

        com.badlogic.gdx.scenes.scene2d.ui.Image redFlash = new com.badlogic.gdx.scenes.scene2d.ui.Image(flashTex);
        redFlash.setSize(com.badlogic.gdx.Gdx.graphics.getWidth(), com.badlogic.gdx.Gdx.graphics.getHeight());
        redFlash.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        screen.stage.addActor(redFlash);
        redFlash.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence(
                com.badlogic.gdx.scenes.scene2d.actions.Actions.alpha(0.45f, 0.15f, com.badlogic.gdx.math.Interpolation.fade),
                com.badlogic.gdx.scenes.scene2d.actions.Actions.fadeOut(0.4f),
                com.badlogic.gdx.scenes.scene2d.actions.Actions.removeActor()));

        spawnDataLeakWarning(enemyInDarkNode);
        Gdx.app.log("Level3", "DATA LEAK! Dark Node tidak terjaga. Sysadmin -" + leakDamage + " HP.");

        if (screen.playerProfile.hp <= 0) {
            triggerGameOver(false);
        }
    }

    /**
     * Menemukan nama lane "Dark Node" dari boardLanes berdasarkan aktiveLanes Level
     * 3
     */
    private String findLaneNameForDarkNode() {
        for (String lane : screen.boardLanes) {
            if ("Dark Node".equalsIgnoreCase(lane)) {
                return lane;
            }
        }
        return null;
    }

    // =================================================================
    // LEVEL 4 OMEGA: THE HONEYPOT
    // Pilih 1 jalur acak (bukan Dark Node) sebagai jebakan di awal game
    // =================================================================
    private void initHoneypotForOmega() {
        Array<String> candidates = new Array<>();
        for (String lane : screen.boardLanes) {
            if (lane != null && !"Dark Node".equalsIgnoreCase(lane)) {
                candidates.add(lane);
            }
        }
        if (candidates.size == 0)
            return;

        screen.honeypotLane = candidates.get(MathUtils.random(candidates.size - 1));
        Gdx.app.log("Level4-OMEGA", "HONEYPOT ditetapkan di jalur: " + screen.honeypotLane);

        screen.uiManager.showNotification(
                "⚠ THE HONEYPOT! ⚠\n" +
                        "Sysadmin telah menjebak jalur: " + screen.honeypotLane.toUpperCase() + "!\n" +
                        "Kartu OMEGA yang masuk ke sana langsung di-STUN!");

        // Tandai zona honeypot secara visual (flash kuning sebentar)
        spawnHoneypotWarningFlash();
    }

    // =================================================================
    // LEVEL 5 OMEGA: SYSTEM LOCKDOWN
    // Setiap giliran ke-2, bekukan 1 jalur acak
    // =================================================================
    private void triggerSystemLockdown() {
        Array<String> candidates = new Array<>();
        for (String lane : screen.boardLanes) {
            if (lane != null)
                candidates.add(lane);
        }
        if (candidates.size == 0)
            return;

        String targetLane = candidates.get(MathUtils.random(candidates.size - 1));
        screen.lockdownLane = targetLane;

        Gdx.app.log("Level5-OMEGA", "SYSTEM LOCKDOWN pada jalur: " + targetLane);

        // Tandai kartu pemain di jalur itu sebagai Locked Down
        CardActor playerCard = screen.activeCards.get(targetLane);
        if (playerCard != null) {
            playerCard.isLockedDown = true;
        }
        // Tandai kartu musuh di jalur itu juga (opsional: bisa tidak, tergantung
        // desain)
        // Untuk fairness, kita hanya bekukan kartu pemain

        screen.uiManager.showNotification(
                "☠ SYSTEM LOCKDOWN! ☠\n" +
                        "The Warden membekukan jalur: " + targetLane.toUpperCase() + "!\n" +
                        "Kartu di jalur itu tidak bisa menyerang giliran ini!");

        // Flash biru dingin
        spawnLockdownFlash();
    }

    /** Flash kuning di layar saat honeypot diumumkan */
    private void spawnHoneypotWarningFlash() {
        com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pix.setColor(1f, 0.9f, 0f, 0f);
        pix.fill();
        com.badlogic.gdx.graphics.Texture fTex = new com.badlogic.gdx.graphics.Texture(pix);
        pix.dispose();

        com.badlogic.gdx.scenes.scene2d.ui.Image flash = new com.badlogic.gdx.scenes.scene2d.ui.Image(fTex);
        flash.setSize(screen.stage.getViewport().getWorldWidth(), screen.stage.getViewport().getWorldHeight());
        flash.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        screen.stage.addActor(flash);
        flash.toFront();
        flash.addAction(Actions.sequence(
                Actions.alpha(0.35f, 0.15f, Interpolation.fade),
                Actions.fadeOut(0.4f),
                Actions.removeActor()));
    }

    /** Flash biru dingin saat System Lockdown aktif */
    private void spawnLockdownFlash() {
        com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pix.setColor(0f, 0.4f, 1f, 0f);
        pix.fill();
        com.badlogic.gdx.graphics.Texture fTex = new com.badlogic.gdx.graphics.Texture(pix);
        pix.dispose();

        com.badlogic.gdx.scenes.scene2d.ui.Image flash = new com.badlogic.gdx.scenes.scene2d.ui.Image(fTex);
        flash.setSize(screen.stage.getViewport().getWorldWidth(), screen.stage.getViewport().getWorldHeight());
        flash.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        screen.stage.addActor(flash);
        flash.toFront();
        flash.addAction(Actions.sequence(
                Actions.alpha(0.4f, 0.15f, Interpolation.fade),
                Actions.delay(0.1f),
                Actions.fadeOut(0.5f),
                Actions.removeActor()));

        // Floating label di setiap kartu yang kena lockdown
        CardActor playerCard = screen.lockdownLane != null ? screen.activeCards.get(screen.lockdownLane) : null;
        if (playerCard != null) {
            com.badlogic.gdx.graphics.g2d.BitmapFont f = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle ls = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
                    f, Color.CYAN);
            com.badlogic.gdx.scenes.scene2d.ui.Label lbl = new com.badlogic.gdx.scenes.scene2d.ui.Label("LOCKED DOWN!",
                    ls);
            lbl.setFontScale(1.6f);
            float cx = playerCard.getX() + (playerCard.getWidth() * playerCard.getScaleX()) / 2f;
            float cy = playerCard.getY() + (playerCard.getHeight() * playerCard.getScaleY());
            lbl.setPosition(cx - 55, cy + 15);
            screen.stage.addActor(lbl);
            lbl.toFront();
            lbl.addAction(Actions.sequence(
                    Actions.parallel(
                            Actions.moveBy(0, 50, 0.8f, Interpolation.pow2Out),
                            Actions.fadeOut(0.8f)),
                    Actions.removeActor()));
        }
    }

    // =================================================================
    // LEVEL 4: DMZ HAZARD - Semua kartu di DMZ -1 HP setiap akhir turn
    // =================================================================
    private void applyDmzHazard() {
        String dmzLane = null;
        for (String lane : screen.boardLanes) {
            if ("DMZ".equalsIgnoreCase(lane)) {
                dmzLane = lane;
                break;
            }
        }
        if (dmzLane == null)
            return;

        // Cek kartu pemain di DMZ
        CardActor playerCardInDmz = screen.activeCards.get(dmzLane);
        CardActor enemyCardInDmz = screen.enemyActiveCards.get(dmzLane);

        boolean anyHazard = (playerCardInDmz != null || enemyCardInDmz != null);
        if (!anyHazard)
            return;

        // Notifikasi hazard
        screen.uiManager.showNotification(
                "⚠ DMZ HAZARD! ⚠\n" +
                        "Semua kartu di jalur DMZ terkena -1 HP!");

        // Terapkan ke kartu pemain
        if (playerCardInDmz != null) {
            int hp = com.NCFrontend.logic.CombatResolver.getHp(playerCardInDmz.getData());
            hp -= 1;
            com.NCFrontend.logic.CombatResolver.setHp(playerCardInDmz.getData(), hp);
            Gdx.app.log("Level4", "DMZ Hazard: kartu pemain [" + playerCardInDmz.getData().name + "] HP->" + hp);
            spawnHazardEffect(playerCardInDmz);
            if (hp <= 0) {
                destroyCardFromBoard(playerCardInDmz, dmzLane, true);
                if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE)
                    return;
            }
        }

        // Terapkan ke kartu musuh
        if (enemyCardInDmz != null) {
            int hp = com.NCFrontend.logic.CombatResolver.getHp(enemyCardInDmz.getData());
            hp -= 1;
            com.NCFrontend.logic.CombatResolver.setHp(enemyCardInDmz.getData(), hp);
            Gdx.app.log("Level4", "DMZ Hazard: kartu musuh [" + enemyCardInDmz.getData().name + "] HP->" + hp);
            spawnHazardEffect(enemyCardInDmz);
            if (hp <= 0) {
                destroyCardFromBoard(enemyCardInDmz, dmzLane, false);
                if (currentPhase == GamePhase.WIN || currentPhase == GamePhase.LOSE)
                    return;
            }
        }
    }

    // =================================================================
    // LEVEL 5: FORK BOMB PROTOCOL - Hancurkan semua kartu di 1 jalur acak
    // =================================================================
    private void triggerForkBombProtocol() {
        // Kumpulkan jalur yang ada kartunya
        Array<String> occupiedLanes = new Array<>();
        for (String lane : screen.boardLanes) {
            if (lane != null)
                occupiedLanes.add(lane);
        }
        if (occupiedLanes.size == 0)
            return;

        // Pilih jalur secara acak dari boardLanes yang terisi
        String targetLane = occupiedLanes.get(MathUtils.random(occupiedLanes.size - 1));

        Gdx.app.log("Level5", "FORK BOMB PROTOCOL! Jalur yang diserang: " + targetLane);

        // Notifikasi dramatis
        screen.uiManager.showNotification(
                "☠ FORK BOMB PROTOCOL! ☠\n" +
                        "O.M.E.G.A menembak JALUR: " + targetLane.toUpperCase() + "!\n" +
                        "SEMUA kartu di jalur tersebut HANCUR!");

        // Hancurkan kartu pemain di jalur tersebut
        final String lane = targetLane;
        CardActor playerCard = screen.activeCards.get(lane);
        if (playerCard != null) {
            spawnDeathLaserEffect(playerCard);
            playerCard.addAction(Actions.sequence(
                    Actions.delay(0.3f),
                    Actions.parallel(Actions.scaleTo(0, 0, 0.4f), Actions.fadeOut(0.4f)),
                    Actions.removeActor()));
            screen.activeCards.remove(lane);
            Gdx.app.log("Level5",
                    "Kartu pemain [" + playerCard.getData().name + "] di " + lane + " hancur oleh Fork Bomb!");
        }

        // Hancurkan kartu musuh di jalur tersebut
        CardActor enemyCard = screen.enemyActiveCards.get(lane);
        if (enemyCard != null) {
            spawnDeathLaserEffect(enemyCard);
            enemyCard.addAction(Actions.sequence(
                    Actions.delay(0.3f),
                    Actions.parallel(Actions.scaleTo(0, 0, 0.4f), Actions.fadeOut(0.4f)),
                    Actions.removeActor()));
            screen.enemyActiveCards.remove(lane);
            Gdx.app.log("Level5",
                    "Kartu musuh [" + enemyCard.getData().name + "] di " + lane + " hancur oleh Fork Bomb!");
        }

        // Flash layar merah/ungu sebagai tanda Death Laser
        spawnForkBombScreenFlash();
    }

    /** Hancurkan kartu dari board dengan animasi dan hapus dari activeCards */
    private void destroyCardFromBoard(CardActor card, String lane, boolean isPlayerCard) {
        if (card.getData().abilities != null) {
            for (com.NCFrontend.logic.CardAbility ability : card.getData().abilities) {
                ability.onDeath(card, screen);
            }
        }
        card.addAction(Actions.sequence(
                Actions.parallel(Actions.scaleTo(0, 0, 0.3f), Actions.fadeOut(0.3f)),
                Actions.removeActor()));
        if (isPlayerCard) {
            screen.activeCards.remove(lane);
        } else {
            screen.enemyActiveCards.remove(lane);
        }
    }

    /** Efek visual kecil untuk DMZ Hazard - percikan listrik oranye */
    private void spawnHazardEffect(CardActor card) {
        com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pix.setColor(1f, 0.5f, 0f, 1f); // Oranye
        pix.fill();
        com.badlogic.gdx.graphics.Texture hazTex = new com.badlogic.gdx.graphics.Texture(pix);
        pix.dispose();

        com.badlogic.gdx.scenes.scene2d.ui.Image spark = new com.badlogic.gdx.scenes.scene2d.ui.Image(hazTex);
        spark.setSize(80, 80);
        spark.setOrigin(40, 40);
        float cx = card.getX() + (card.getWidth() * card.getScaleX()) / 2f;
        float cy = card.getY() + (card.getHeight() * card.getScaleY()) / 2f;
        spark.setPosition(cx - 40, cy - 40);
        spark.setColor(1f, 0.5f, 0f, 0.9f);
        screen.stage.addActor(spark);
        spark.toFront();
        spark.addAction(Actions.sequence(
                Actions.parallel(
                        Actions.scaleTo(1.8f, 1.8f, 0.25f, Interpolation.pow2Out),
                        Actions.fadeOut(0.35f)),
                Actions.removeActor()));

        // Floating text "-1 HP"
        com.badlogic.gdx.graphics.g2d.BitmapFont f = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle ls = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
                f, new Color(1f, 0.5f, 0f, 1f));
        com.badlogic.gdx.scenes.scene2d.ui.Label lbl = new com.badlogic.gdx.scenes.scene2d.ui.Label("-1 HP", ls);
        lbl.setFontScale(1.8f);
        lbl.setPosition(cx - 20, cy + 40);
        screen.stage.addActor(lbl);
        lbl.toFront();
        lbl.addAction(Actions.sequence(
                Actions.parallel(
                        Actions.moveBy(0, 55, 0.7f, Interpolation.pow2Out),
                        Actions.fadeOut(0.7f)),
                Actions.removeActor()));
    }

    /** Efek visual dramatis untuk Fork Bomb Protocol - laser merah menyambar */
    private void spawnDeathLaserEffect(CardActor card) {
        com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pix.setColor(1f, 0f, 0f, 1f);
        pix.fill();
        com.badlogic.gdx.graphics.Texture lTex = new com.badlogic.gdx.graphics.Texture(pix);
        pix.dispose();

        float cx = card.getX() + (card.getWidth() * card.getScaleX()) / 2f;
        float cy = card.getY() + (card.getHeight() * card.getScaleY()) / 2f;

        // Laser horizontal
        com.badlogic.gdx.scenes.scene2d.ui.Image laser = new com.badlogic.gdx.scenes.scene2d.ui.Image(lTex);
        laser.setSize(screen.stage.getViewport().getWorldWidth(), 12);
        laser.setPosition(0, cy - 6);
        laser.setColor(1f, 0f, 0.2f, 0.9f);
        laser.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        screen.stage.addActor(laser);
        laser.toFront();
        laser.addAction(Actions.sequence(
                Actions.alpha(0.9f, 0.1f),
                Actions.delay(0.2f),
                Actions.fadeOut(0.25f),
                Actions.removeActor()));

        // Explosion circle
        com.badlogic.gdx.scenes.scene2d.ui.Image boom = new com.badlogic.gdx.scenes.scene2d.ui.Image(lTex);
        boom.setSize(160, 160);
        boom.setOrigin(80, 80);
        boom.setPosition(cx - 80, cy - 80);
        boom.setColor(1f, 0.1f, 0f, 0.8f);
        boom.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        screen.stage.addActor(boom);
        boom.toFront();
        boom.addAction(Actions.sequence(
                Actions.parallel(
                        Actions.scaleTo(2.5f, 2.5f, 0.35f, Interpolation.pow2Out),
                        Actions.fadeOut(0.4f)),
                Actions.removeActor()));

        // Floating text
        com.badlogic.gdx.graphics.g2d.BitmapFont f = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle ls = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
                f, Color.RED);
        com.badlogic.gdx.scenes.scene2d.ui.Label lbl = new com.badlogic.gdx.scenes.scene2d.ui.Label("DESTROYED!", ls);
        lbl.setFontScale(2.2f);
        lbl.setPosition(cx - 60, cy + 60);
        screen.stage.addActor(lbl);
        lbl.toFront();
        lbl.addAction(Actions.sequence(
                Actions.parallel(
                        Actions.moveBy(0, 70, 0.9f, Interpolation.pow2Out),
                        Actions.fadeOut(0.9f)),
                Actions.removeActor()));
    }

    /** Flash layar merah/ungu kilat saat Fork Bomb aktif */
    private void spawnForkBombScreenFlash() {
        com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pix.setColor(0.6f, 0f, 0.8f, 0f); // Ungu
        pix.fill();
        com.badlogic.gdx.graphics.Texture fTex = new com.badlogic.gdx.graphics.Texture(pix);
        pix.dispose();

        com.badlogic.gdx.scenes.scene2d.ui.Image flash = new com.badlogic.gdx.scenes.scene2d.ui.Image(fTex);
        flash.setSize(screen.stage.getViewport().getWorldWidth(), screen.stage.getViewport().getWorldHeight());
        flash.setPosition(0, 0);
        flash.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        screen.stage.addActor(flash);
        flash.toFront();
        flash.addAction(Actions.sequence(
                Actions.alpha(0.45f, 0.12f, Interpolation.fade),
                Actions.delay(0.1f),
                Actions.fadeOut(0.4f),
                Actions.removeActor()));
    }

    /** Spawn floating text peringatan DATA LEAK di atas kartu musuh di Dark Node */
    private void spawnDataLeakWarning(CardActor enemyCard) {
        com.badlogic.gdx.graphics.g2d.BitmapFont warnFont = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle warnStyle = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
                warnFont, Color.RED);
        com.badlogic.gdx.scenes.scene2d.ui.Label warnLabel = new com.badlogic.gdx.scenes.scene2d.ui.Label(
                "DATA LEAK! -2 HP", warnStyle);
        warnLabel.setFontScale(1.8f);

        float cx = enemyCard.getX() + (enemyCard.getWidth() * enemyCard.getScaleX()) / 2f;
        float cy = enemyCard.getY() + (enemyCard.getHeight() * enemyCard.getScaleY());
        warnLabel.setPosition(cx - warnLabel.getPrefWidth(), cy + 10);

        screen.stage.addActor(warnLabel);
        warnLabel.toFront();
        warnLabel.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence(
                com.badlogic.gdx.scenes.scene2d.actions.Actions.parallel(
                        com.badlogic.gdx.scenes.scene2d.actions.Actions.moveBy(0, 70, 1.0f,
                                com.badlogic.gdx.math.Interpolation.pow2Out),
                        com.badlogic.gdx.scenes.scene2d.actions.Actions.fadeOut(1.0f)),
                com.badlogic.gdx.scenes.scene2d.actions.Actions.removeActor()));
    }

    public void useRam(int amount) {
        if (screen.playerProfile.currentRam >= amount) {
            screen.playerProfile.currentRam -= amount;
            screen.uiManager.updateRamLabel(screen.playerProfile.currentRam, screen.playerProfile.maxRam);
        }
    }
}
