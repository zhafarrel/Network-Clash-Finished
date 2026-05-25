package com.NCFrontend.managers;

import com.NCFrontend.logic.CardAbility;
import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.NCFrontend.models.BaseCard;
import com.NCFrontend.models.ScriptData;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;

public class CardInteractionHandler {
    private GameplayScreen screen;
    private DragAndDrop dragAndDrop;

    public CardInteractionHandler(GameplayScreen screen) {
        this.screen = screen;
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.setTapSquareSize(10);
    }

    public void setupZonesAndButtons() {
        boolean isOmega = screen.playerProfile != null &&
                screen.playerProfile.faction.equalsIgnoreCase("OMEGA");

        if (!isOmega) {
            // ===== SYSADMIN ZONE SETUP =====
            // Slot 0: Localhost — selalu aktif untuk Sysadmin
            createDropZone("Slot 0", 625, 480, 160, 230);

            if (screen.levelId == 3) {
                // LEVEL 3: DMZ (Slot 1) dikunci untuk maintenance
                createLockedZone(800, 480, 160, 230, "MAINTENANCE");
                createDropZone("Slot 2", 990, 480, 160, 230);
                createDropZone("Slot 3", 1175, 480, 160, 230);
            } else {
                createDropZone("Slot 1", 800, 480, 160, 230);
                if (screen.levelId >= 2) {
                    createDropZone("Slot 2", 990, 480, 160, 230);
                } else {
                    createLockedZone(990, 480, 160, 230, "LOCKED");
                }
                if (screen.levelId >= 4) {
                    createDropZone("Slot 3", 1175, 480, 160, 230);
                } else {
                    createLockedZone(1175, 480, 160, 230, "LOCKED");
                }
            }
        } else {
            // ===== OMEGA ZONE SETUP =====
            if (screen.levelId == 3) {
                // Level 3: Localhost (Slot 0) terkunci, DMZ, Cloud, Dark Node terbuka
                createLockedZone(625, 480, 160, 230, "BLOCKED");
                createDropZone("Slot 1", 800, 480, 160, 230); // DMZ
                createDropZone("Slot 2", 990, 480, 160, 230); // Cloud Storage
                createDropZone("Slot 3", 1175, 480, 160, 230); // Dark Node
            } else if (screen.levelId == 1) {
                // Level 1: Localhost, DMZ aktif
                createDropZone("Slot 0", 625, 480, 160, 230); // Localhost
                createDropZone("Slot 1", 800, 480, 160, 230); // DMZ
                createLockedZone(990, 480, 160, 230, "LOCKED"); // Cloud Storage
                createLockedZone(1175, 480, 160, 230, "LOCKED"); // Dark Node
            } else if (screen.levelId == 2) {
                // Level 2: Localhost, DMZ, Cloud Storage aktif
                createDropZone("Slot 0", 625, 480, 160, 230); // Localhost
                createDropZone("Slot 1", 800, 480, 160, 230); // DMZ
                createDropZone("Slot 2", 990, 480, 160, 230); // Cloud Storage
                createLockedZone(1175, 480, 160, 230, "LOCKED"); // Dark Node
            } else {
                // Level 4 & 5: semua terbuka
                createDropZone("Slot 0", 625, 480, 160, 230);
                createDropZone("Slot 1", 800, 480, 160, 230);
                createDropZone("Slot 2", 990, 480, 160, 230);
                createDropZone("Slot 3", 1175, 480, 160, 230);
            }
        }
    }

    private void createLockedZone(float x, float y, float width, float height, String lockText) {
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap((int) width, (int) height,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        // Warna berbeda: KUNING/ORANYE untuk MAINTENANCE, MERAH untuk LOCKED biasa
        boolean isMaintenance = "MAINTENANCE".equals(lockText);
        pixmap.setColor(isMaintenance ? new Color(1f, 0.6f, 0f, 0.3f) : new Color(1, 0, 0, 0.3f));
        pixmap.fill();
        Image dropZone = new Image(new Texture(pixmap));
        pixmap.dispose();
        dropZone.setPosition(x, y);
        screen.stage.addActor(dropZone);

        com.badlogic.gdx.graphics.g2d.BitmapFont font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        font.getData().setScale(isMaintenance ? 1.0f : 1.5f);
        Color labelColor = isMaintenance ? Color.ORANGE : Color.RED;
        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle style = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
                font, labelColor);
        com.badlogic.gdx.scenes.scene2d.ui.Label lockedLabel = new com.badlogic.gdx.scenes.scene2d.ui.Label(lockText,
                style);

        lockedLabel.setPosition(
                dropZone.getX() + (dropZone.getWidth() - lockedLabel.getWidth()) / 2f,
                dropZone.getY() + (dropZone.getHeight() - lockedLabel.getHeight()) / 2f);
        screen.stage.addActor(lockedLabel);

        // Label keterangan ekstra untuk maintenance
        if (isMaintenance) {
            com.badlogic.gdx.graphics.g2d.BitmapFont smallFont = new com.badlogic.gdx.graphics.g2d.BitmapFont();
            smallFont.getData().setScale(0.8f);
            com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle smallStyle = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
                    smallFont, Color.YELLOW);
            com.badlogic.gdx.scenes.scene2d.ui.Label subLabel = new com.badlogic.gdx.scenes.scene2d.ui.Label(
                    "DMZ OFFLINE", smallStyle);
            subLabel.setPosition(
                    dropZone.getX() + (dropZone.getWidth() - subLabel.getWidth()) / 2f,
                    dropZone.getY() + (dropZone.getHeight() - lockedLabel.getHeight()) / 2f - 20f);
            screen.stage.addActor(subLabel);
        }
    }

    public void registerCard(CardActor visualCard) {
        setupHoverEffect(visualCard);

        dragAndDrop.addSource(new DragAndDrop.Source(visualCard) {
            @Override
            public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
                // 1. CEK FASE YANG DIIZINKAN (Bisa Main atau Setup)
                boolean isPlayerMain = screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.PLAYER_MAIN;
                boolean isLaneSetup = screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.LANE_SETUP;

                // Jika bukan kedua fase itu, atau kartu tidak ada di tangan, batalkan drag!
                if (!(isPlayerMain || isLaneSetup) || !screen.hand.contains(visualCard, true))
                    return null;

                // 2. CEK RAM (Hanya Berlaku saat PLAYER_MAIN)
                if (isPlayerMain && screen.playerProfile.currentRam < visualCard.getData().ramCost) {
                    visualCard.addAction(Actions.sequence(
                            Actions.moveBy(15, 0, 0.05f),
                            Actions.moveBy(-30, 0, 0.05f),
                            Actions.moveBy(15, 0, 0.05f)));
                    return null;
                }

                // 3. MULAI DRAG
                // Nonaktifkan touchable pada kartu yang sudah ditaruh agar dropzone di bawahnya terdeteksi
                for (CardActor card : screen.activeCards.values()) {
                    card.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
                }

                DragAndDrop.Payload payload = new DragAndDrop.Payload();
                payload.setObject(visualCard);
                payload.setDragActor(visualCard);
                visualCard.setScale(1.0f);
                visualCard.toFront();
                return payload;
            }

            @Override
            public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload,
                    DragAndDrop.Target target) {
                // Aktifkan kembali touchable pada kartu yang sudah ditaruh
                for (CardActor card : screen.activeCards.values()) {
                    card.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
                }

                if (target == null) {
                    Vector2 origin = (Vector2) visualCard.getUserObject();
                    visualCard.clearActions();
                    visualCard.addAction(Actions.parallel(
                            Actions.scaleTo(1.0f, 1.0f, 0.2f), // DIUBAH KE 0.8f
                            Actions.moveTo(origin.x, origin.y, 0.2f, Interpolation.pow3Out),
                            Actions.rotateTo(0, 0.2f)));
                    screen.refreshHandZIndex();
                }
            }
        });
    }

    public void setupEnemyInspect(CardActor card) {
        card.addListener(new com.badlogic.gdx.scenes.scene2d.utils.ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (card.isFaceUp) {
                    screen.uiManager.showCardDetail(card);
                }
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (button == com.badlogic.gdx.Input.Buttons.RIGHT || button == com.badlogic.gdx.Input.Buttons.LEFT) {
                    if (card.isFaceUp) {
                        screen.uiManager.showCardDetail(card);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private int getSlotIndexFromName(String zoneName) {
        if (zoneName.equals("Slot 0"))
            return 0;
        if (zoneName.equals("Slot 1"))
            return 1;
        if (zoneName.equals("Slot 2"))
            return 2;
        if (zoneName.equals("Slot 3"))
            return 3;
        return -1;
    }

    private void setupHoverEffect(CardActor card) {
        card.addListener(new InputListener() {

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                // CEK FASE YANG DIIZINKAN UNTUK HOVER
                boolean validPhase = screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.PLAYER_MAIN ||
                        screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.LANE_SETUP;

                if (!screen.uiManager.isDialogOpen && pointer == -1 && screen.hand.contains(card, true) && validPhase) {
                    card.toFront();
                    card.clearActions();
                    Vector2 origin = (Vector2) card.getUserObject();
                    card.addAction(Actions.parallel(
                            Actions.scaleTo(1.25f, 1.25f, 0.15f, Interpolation.smooth), // DIUBAH KE 1.05f
                            Actions.moveTo(origin.x, origin.y + 40, 0.15f, Interpolation.smooth)));
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (!screen.uiManager.isDialogOpen && pointer == -1 && screen.hand.contains(card, true)) {
                    card.clearActions();
                    Vector2 origin = (Vector2) card.getUserObject();
                    card.addAction(Actions.parallel(
                            Actions.scaleTo(1.0f, 1.0f, 0.15f, Interpolation.smooth), // DIUBAH KE 0.8f
                            Actions.moveTo(origin.x, origin.y, 0.15f, Interpolation.smooth)));
                    screen.refreshHandZIndex();
                }
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (button == com.badlogic.gdx.Input.Buttons.RIGHT) {
                    screen.uiManager.showCardDetail(card);
                    return true;
                }

                if (button == com.badlogic.gdx.Input.Buttons.LEFT) {
                    if (screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.PLAYER_MAIN
                            && !screen.hand.contains(card, true)
                            && !card.isFlooped) {

                        boolean hasExecute = card.getData().description != null
                                && card.getData().description.toUpperCase().contains("EXECUTE");

                        if (hasExecute && !card.isSilenced && y < 150) {
                            int ramCost = com.NCFrontend.logic.GachaPool.getExecuteRamCost(card.getData().id);
                            if (screen.playerProfile.currentRam < ramCost) {
                                screen.uiManager.showNotification("TIDAK CUKUP RAM UNTUK EXECUTE! BUTUH " + ramCost + " RAM.");
                                return true;
                            }
                            
                            screen.phaseManager.useRam(ramCost);

                            // --- MEMICU SKILL EXECUTE (FLOOP) ---
                            card.isFlooped = true;

                            // MUNCULKAN POPUP NOTIFIKASI
                            screen.uiManager.showNotification("SYSADMIN EXECUTE:\n" + card.getData().description + "\n[-" + ramCost + " RAM]");
                            card.addAction(Actions.rotateTo(-90, 0.4f, Interpolation.smooth));

                            // Eksekusi semua skill tipe Floop di kartu ini
                            if (card.getData().abilities != null) {
                                for (com.NCFrontend.logic.CardAbility ability : card.getData().abilities) {
                                    ability.onFloop(card, screen);
                                }
                            }
                            return true;
                        } else if (y >= 150) {
                            screen.uiManager.showCardDetail(card);
                            return true;
                        }
                    }
                }
                return false;
            }
        });
    }

    private void createDropZone(String zoneName, float x, float y, float width, float height) {
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap((int) width, (int) height,
                com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0, 1, 0, 0.3f));
        pixmap.fill();
        Image dropZone = new Image(new Texture(pixmap));
        pixmap.dispose();
        dropZone.setName(zoneName); // PENTING: agar bisa di-findActor(zoneName)
        dropZone.setPosition(x, y);
        screen.stage.addActor(dropZone);

        dragAndDrop.addTarget(new DragAndDrop.Target(dropZone) {

            @Override
            public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
                CardActor card = (CardActor) payload.getObject();
                com.NCFrontend.models.BaseCard cardData = card.getData();

                // Izinkan drag hijau semua saat Setup
                if (screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.LANE_SETUP) {
                    getActor().setColor(new Color(0, 1, 0, 0.6f));
                    return true;
                }

                if (cardData instanceof com.NCFrontend.models.ScriptData) {
                    getActor().setColor(new Color(0, 1, 1, 0.6f));
                    return true;
                }

                int slotIdx = getSlotIndexFromName(zoneName);
                String actualLaneName = (slotIdx != -1 && screen.boardLanes[slotIdx] != null)
                        ? screen.boardLanes[slotIdx]
                        : zoneName;

                String cardLane = null;
                try {
                    cardLane = (String) cardData.getClass().getField("validLane").get(cardData);
                } catch (Exception e) {
                }

                if (cardLane == null || cardLane.equalsIgnoreCase("ANY_LANE")
                        || actualLaneName.equalsIgnoreCase(cardLane)) {
                    if (screen.boardLanes[slotIdx] != null) {
                        getActor().getColor().a = 0f; // Tetap transparan jika lane sudah di-deploy
                    } else {
                        getActor().setColor(new Color(0, 1, 0, 0.6f));
                    }
                    return true;
                }

                if (screen.boardLanes[slotIdx] != null) {
                    getActor().getColor().a = 0f; // Tetap transparan
                } else {
                    getActor().setColor(new Color(1, 0, 0, 0.6f));
                }
                return false;
            }

            @Override
            public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
                int slotIdx = getSlotIndexFromName(zoneName);
                if (slotIdx != -1 && screen.boardLanes[slotIdx] != null) {
                    getActor().getColor().a = 0f; // Sembunyikan jika lane sudah dideploy
                } else {
                    getActor().setColor(new Color(0, 1, 0, 0.3f));
                }
            }

            @Override
            public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
                CardActor newCard = (CardActor) payload.getObject();
                com.NCFrontend.models.BaseCard cardData = newCard.getData();

                // ==========================================
                // FASE 1: PENYUSUNAN JALUR
                // ==========================================
                if (screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.LANE_SETUP) {
                    if (cardData instanceof com.NCFrontend.models.ProgramData) {
                        com.NCFrontend.models.ProgramData pData = (com.NCFrontend.models.ProgramData) cardData;

                        if (pData.faction != null && pData.faction.equals("LANE")) {
                            int slotIndex = getSlotIndexFromName(zoneName);

                            if (slotIndex != -1 && screen.boardLanes[slotIndex] == null) {
                                // 1. Kunci posisi jalur di array global
                                screen.boardLanes[slotIndex] = cardData.name;
                                screen.placedLanesCount++;

                                // 2. Buang dari tangan agar posisi kartu lain merapat
                                screen.hand.removeValue(newCard, true);
                                screen.updateHandPositions();
                                dragAndDrop.removeSource(source); // Matikan drag kartu ini

                                // 3. EFEK KARTU MENGHILANG (Seperti Script)
                                newCard.clearActions();
                                newCard.addAction(Actions.sequence(
                                        Actions.parallel(Actions.scaleTo(0.1f, 0.1f, 0.3f), Actions.fadeOut(0.3f)),
                                        Actions.removeActor()));

                                // 4. GANTI GAMBAR DROPZONE DENGAN GAMBAR LANE (PLAYER & ENEMY)
                                String laneImageName = "lane_dmz.png";
                                if (cardData.name.equalsIgnoreCase("Localhost"))
                                    laneImageName = "lane_local.png";
                                else if (cardData.name.equalsIgnoreCase("Cloud Storage"))
                                    laneImageName = "lane_cloud.png";
                                else if (cardData.name.equalsIgnoreCase("Dark Node"))
                                    laneImageName = "lane_dark.png";
                                else if (cardData.name.equalsIgnoreCase("DMZ"))
                                    laneImageName = "lane_dmz.png";

                                try {
                                    com.badlogic.gdx.graphics.Texture laneTex = new com.badlogic.gdx.graphics.Texture(
                                            com.badlogic.gdx.Gdx.files.internal("images/" + laneImageName));

                                    // Player Side Lane Image (sedikit diperbesar dari ukuran asli 160x230)
                                    float playerLaneW = 180f; // Diperbesar sedikit
                                    float playerLaneH = 260f;
                                    com.badlogic.gdx.scenes.scene2d.ui.Image playerLane = new com.badlogic.gdx.scenes.scene2d.ui.Image(
                                            laneTex);
                                    playerLane.setSize(playerLaneW, playerLaneH);

                                    // Posisikan tepat di tengah koordinat DropZone yang lama
                                    float playerLaneX = getActor().getX() - (playerLaneW - getActor().getWidth()) / 2f;
                                    float playerLaneY = getActor().getY() - (playerLaneH - getActor().getHeight()) / 2f;
                                    playerLane.setPosition(playerLaneX, playerLaneY);

                                    playerLane.getColor().a = 0f;
                                    playerLane.addAction(Actions.fadeIn(0.5f));
                                    playerLane.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled); // PENTING: Jangan halangi touch DropZone!
                                    screen.stage.addActor(playerLane);
                                    playerLane.setZIndex(1); // Pastikan lane dirender di atas boardGroup tapi di bawah kartu!

                                    // Spawna Enemy Side Lane Image (sedikit dikecilkan)
                                    float enemyLaneW = 140f; // Dikecilkan sedikit
                                    float enemyLaneH = 195f;
                                    com.badlogic.gdx.scenes.scene2d.ui.Image enemyLane = new com.badlogic.gdx.scenes.scene2d.ui.Image(
                                            laneTex);
                                    enemyLane.setSize(enemyLaneW, enemyLaneH);

                                    // Posisikan di kotak musuh. Asumsi jarak Y ke kotak musuh adalah sekitar 255.
                                    float enemyLaneX = (getActor().getX() + (getActor().getWidth() - enemyLaneW) / 2f)
                                            + 20f;
                                    float enemyLaneY = getActor().getY() + 300f;
                                    enemyLane.setPosition(enemyLaneX, enemyLaneY);

                                    enemyLane.getColor().a = 0f;
                                    enemyLane.addAction(Actions.fadeIn(0.5f));
                                    enemyLane.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled); // PENTING!
                                    screen.stage.addActor(enemyLane);
                                    enemyLane.setZIndex(1); // Pastikan lane dirender di atas boardGroup tapi di bawah kartu!

                                    // Jadikan dropzone asli (yang warnanya hijau) transparan sepenuhnya
                                    // BUKAN setVisible(false) agar masih bisa jadi target drag-and-drop
                                    getActor().getColor().a = 0f;
                                } catch (Exception e) {
                                    com.badlogic.gdx.Gdx.app.log("Game", "Gagal load gambar lane " + laneImageName);
                                }

                                // 5. Jika selesai 4 jalur, MULAI GAME dengan sedikit JEDA ANIMASI
                                if (screen.placedLanesCount == screen.activeLanes.size) {
                                    com.badlogic.gdx.Gdx.app.log("Game",
                                            "Semua jalur telah disetup! Memulai permainan...");

                                    // HAPUS CameraAction di sini, cukup beri jeda 0.5 detik lalu mulai giliran!
                                    screen.stage.addAction(Actions.sequence(
                                            Actions.delay(0.5f),
                                            Actions.run(new Runnable() {
                                                @Override
                                                public void run() {
                                                    screen.phaseManager.startPlayerTurn();
                                                }
                                            })));
                                }
                            }
                        }
                    }
                    return;
                }
                // ==========================================

                // ==========================================
                // FASE 2: PERMAINAN ASLI (PROGRAM/SCRIPT)
                // ==========================================

                // Terjemahkan nama Slot menjadi nama Jalur Asli!
                int slotIdx = getSlotIndexFromName(zoneName);
                String actualLaneName = (slotIdx != -1 && screen.boardLanes[slotIdx] != null)
                        ? screen.boardLanes[slotIdx]
                        : zoneName;

                if (cardData instanceof com.NCFrontend.models.ScriptData) {
                    screen.uiManager.showNotification("SCRIPT AKTIF:\n" + cardData.description);
                    screen.phaseManager.useRam(cardData.ramCost);
                    screen.hand.removeValue(newCard, true);
                    screen.updateHandPositions();

                    if (cardData.abilities != null) {
                        for (com.NCFrontend.logic.CardAbility ability : cardData.abilities)
                            ability.onPlayScript(newCard, actualLaneName, screen);
                    }

                    newCard.addAction(Actions.sequence(
                            Actions.parallel(Actions.scaleTo(0.1f, 0.1f, 0.3f), Actions.fadeOut(0.3f)),
                            Actions.removeActor()));
                    return;
                }

                CardActor existingCard = screen.activeCards.get(actualLaneName);

                if (existingCard != null) {
                    screen.uiManager.showReplaceDialog(existingCard, newCard, actualLaneName, getActor());
                } else {
                    screen.phaseManager.useRam(cardData.ramCost);
                    screen.hand.removeValue(newCard, true);
                    screen.updateHandPositions();

                    newCard.isOnBoard = true;
                    screen.placeCardInSlot(newCard, actualLaneName, getActor());

                    // ==============================================
                    // LEVEL 3 OMEGA: SHADOW PROTOCOL
                    // Kartu PERTAMA yang diletakkan di Dark Node mendapat Stealth 1 giliran
                    // ==============================================
                    boolean isOmega = screen.playerProfile != null &&
                            screen.playerProfile.faction.equalsIgnoreCase("OMEGA");
                    if (isOmega && screen.levelId == 3 &&
                            !screen.shadowProtocolUsed &&
                            "Dark Node".equalsIgnoreCase(actualLaneName)) {
                        screen.shadowProtocolUsed = true;
                        newCard.isStealthed = true;
                        screen.uiManager.showNotification(
                                "✦ SHADOW PROTOCOL! ✦\n" +
                                        newCard.getData().name + " bersembunyi di kegelapan!\n" +
                                        "Tidak bisa diserang selama 1 giliran!");
                        Gdx.app.log("Level3-OMEGA", "Shadow Protocol aktif pada: " + newCard.getData().name);
                    }

                    // ==============================================
                    // LEVEL 4 OMEGA: THE HONEYPOT — stun kartu yang masuk ke jalur jebakan
                    // ==============================================
                    if (isOmega && screen.levelId == 4 &&
                            screen.honeypotLane != null &&
                            screen.honeypotLane.equalsIgnoreCase(actualLaneName)) {
                        newCard.isStunned = true;
                        screen.uiManager.showNotification(
                                "⚠ HONEYPOT! ⚠\n" +
                                        newCard.getData().name + " terjebak di jalur palsu!\n" +
                                        "Kartu ini di-STUN dan tidak bisa menyerang!");
                        Gdx.app.log("Level4-OMEGA",
                                "Honeypot menjebak: " + newCard.getData().name + " di " + actualLaneName);
                    }

                    com.badlogic.gdx.utils.Array<CardActor> alliesToNotify = screen.activeCards.values().toArray();
                    for (CardActor ally : alliesToNotify) {
                        if (ally.getData().abilities != null) {
                            for (com.NCFrontend.logic.CardAbility ability : ally.getData().abilities)
                                ability.onCardDeployed(ally, newCard, actualLaneName, screen);
                        }
                    }

                    com.badlogic.gdx.utils.Array<CardActor> enemiesToNotify = screen.enemyActiveCards.values()
                            .toArray();
                    for (CardActor enemy : enemiesToNotify) {
                        if (enemy.getData().abilities != null) {
                            for (com.NCFrontend.logic.CardAbility ability : enemy.getData().abilities)
                                ability.onCardDeployed(enemy, newCard, actualLaneName, screen);
                        }
                    }
                }
            }
        });
    }
}
