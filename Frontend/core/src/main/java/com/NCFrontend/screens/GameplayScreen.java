package com.NCFrontend.screens;

import com.NCFrontend.ai.BotController;
import com.NCFrontend.logic.CardFactory;
import com.NCFrontend.managers.AudioManager;
import com.NCFrontend.managers.EnemyAIManager;
import com.NCFrontend.network.ApiClient;
import com.NCFrontend.ui.CardActor;
import com.NCFrontend.managers.GamePhaseManager;
import com.NCFrontend.managers.UIManager;
import com.NCFrontend.managers.CardInteractionHandler;
import com.NCFrontend.models.PlayerData;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

public class GameplayScreen extends ScreenAdapter {

    public Game game;
    public Stage stage;
    public int levelId;
    public Array<String> playerDeckIds;

    public Array<CardActor> deck = new Array<>();
    public Array<CardActor> hand = new Array<>();
    public ObjectMap<String, CardActor> activeCards = new ObjectMap<>();
    public final int MAX_HAND_SIZE = 7;
    public CardActor dummyDeckVisual;

    public enum GameState {
        RUNNING, PAUSED
    }

    public GameState gameState = GameState.RUNNING;
    private boolean isInitialized = false;

    public String[] boardLanes = new String[4];
    public int placedLanesCount = 0;
    public float startCamX;
    public float startCamY;

    // --- SISTEM JALUR (LANES) ---
    public Array<String> activeLanes = new Array<>();
    public Array<String> lockedLanes = new Array<>();

    public String boardFileName;

    // --- LEVEL MECHANIC: TURN COUNTER (for Level 5 Fork Bomb) ---
    public int turnCounter = 0;

    // --- OMEGA LEVEL MECHANICS ---
    public String honeypotLane = null; // Level 4 OMEGA: jalur jebakan yang dipilih AI
    public String lockdownLane = null; // Level 5 OMEGA: jalur yang dibekukan giliran ini
    public boolean shadowProtocolUsed = false; // Level 3 OMEGA: stealth hanya untuk kartu pertama

    public PlayerData playerProfile;
    public Array<CardActor> enemyDeck = new Array<>();
    public Array<CardActor> enemyHand = new Array<>();
    public ObjectMap<String, CardActor> enemyActiveCards = new ObjectMap<>();
    public PlayerData enemyProfile;

    public GamePhaseManager phaseManager;
    public UIManager uiManager;
    public CardInteractionHandler interactionHandler;
    public EnemyAIManager enemyAI; // Digunakan hanya untuk getAIDeckForLevel()
    public BotController botController; // Digunakan untuk eksekusi giliran musuh

    private OrthographicCamera camera;
    private Group boardGroup;
    private float centerX;
    private float centerY;

    public GameplayScreen(Game game, String chosenFaction, int levelId, Array<String> playerDeckIds) {
        this.game = game;
        this.levelId = levelId;
        this.playerDeckIds = playerDeckIds;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        String enemyFaction = chosenFaction.equals("Sysadmin") ? "OMEGA" : "Sysadmin";
        // HP naik 10 setiap level: Level 1=20, 2=30, 3=40, 4=50, 5=60
        int startHp = 20 + (levelId - 1) * 10;
        playerProfile = new PlayerData("Pemain 1", chosenFaction, startHp);
        enemyProfile = new PlayerData("AI Musuh", enemyFaction, startHp);

        // LOGIKA PENENTUAN GAMBAR BOARD BERDASARKAN FAKSI
        if (chosenFaction.equalsIgnoreCase("Sysadmin")) {
            this.boardFileName = "images/board_sysadmin.png";
        } else if (chosenFaction.equalsIgnoreCase("OMEGA")) {
            this.boardFileName = "images/board_omega.png";
        } else {
            this.boardFileName = "images/board.png";
        }

        setupLanesBasedOnLevel();

        phaseManager = new GamePhaseManager(this);
        uiManager = new UIManager(this);
        interactionHandler = new CardInteractionHandler(this);
        enemyAI = new EnemyAIManager(this); // Tetap dipakai untuk deck building
        botController = new BotController(this); // AI aktif untuk giliran musuh
    }

    private void setupLanesBasedOnLevel() {
        String faction = playerProfile != null ? playerProfile.faction : "Sysadmin";
        boolean isOmega = faction.equalsIgnoreCase("OMEGA");

        if (!isOmega) {
            // ===== SYSADMIN LEVELS =====
            if (levelId == 1) {
                activeLanes.add("Localhost");
                activeLanes.add("DMZ");
                lockedLanes.add("Cloud Storage");
                lockedLanes.add("Dark Node");
            } else if (levelId == 2) {
                activeLanes.add("Localhost");
                activeLanes.add("Cloud Storage");
                activeLanes.add("DMZ");
                lockedLanes.add("Dark Node");
            } else if (levelId == 3) {
                activeLanes.add("Localhost");
                activeLanes.add("Cloud Storage");
                activeLanes.add("Dark Node");
                lockedLanes.add("DMZ");
            } else {
                // Level 4 & 5: semua jalur terbuka
                activeLanes.add("Localhost");
                activeLanes.add("Cloud Storage");
                activeLanes.add("DMZ");
                activeLanes.add("Dark Node");
            }
        } else {
            // ===== OMEGA LEVELS =====
            if (levelId == 1) {
                // Localhost, DMZ aktif
                activeLanes.add("Localhost");
                activeLanes.add("DMZ");
                lockedLanes.add("Cloud Storage");
                lockedLanes.add("Dark Node");
            } else if (levelId == 2) {
                // Localhost, DMZ, Cloud Storage aktif
                activeLanes.add("Localhost");
                activeLanes.add("DMZ");
                activeLanes.add("Cloud Storage");
                lockedLanes.add("Dark Node");
            } else if (levelId == 3) {
                // DMZ, Cloud Storage, Dark Node aktif (Localhost terkunci)
                activeLanes.add("DMZ");
                activeLanes.add("Cloud Storage");
                activeLanes.add("Dark Node");
                lockedLanes.add("Localhost");
            } else {
                // Level 4 & 5: semua jalur terbuka
                activeLanes.add("Localhost");
                activeLanes.add("DMZ");
                activeLanes.add("Cloud Storage");
                activeLanes.add("Dark Node");
            }
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        // Putar BGM sesuai faction pemain
        AudioManager.getInstance().playGameplayBgm(playerProfile.faction);

        camera = (OrthographicCamera) stage.getCamera();
        startCamX = camera.position.x;
        startCamY = camera.position.y;
        centerX = startCamX;
        centerY = startCamY;

        boardGroup = new Group();
        boardGroup.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.addActor(boardGroup);

        try {
            Texture bgTex = new Texture(Gdx.files.internal(this.boardFileName));
            Image background = new Image(bgTex);
            background.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            boardGroup.addActor(background);
        } catch (Exception e) {
            Gdx.app.error("GameplayScreen", "GAGAL MEMUAT: " + boardFileName + ". Menggunakan gambar cadangan!", e);
            try {
                Texture fallbackTex = new Texture(Gdx.files.internal("images/board.png"));
                Image fallbackBg = new Image(fallbackTex);
                fallbackBg.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
                boardGroup.addActor(fallbackBg);
            } catch (Exception ex) {
            }
        }

        boardGroup.setPosition(0, 0);
        interactionHandler.setupZonesAndButtons();
        uiManager.setupUI();

        ApiClient.fetchAllCards(new ApiClient.FetchCardsCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
                Gson gson = new Gson();
                JsonArray cardArray = null;

                try {
                    com.google.gson.JsonObject root = com.google.gson.JsonParser.parseString(jsonResponse)
                            .getAsJsonObject();
                    if (root.has("data"))
                        cardArray = root.getAsJsonArray("data");
                } catch (Exception e) {
                    try {
                        cardArray = gson.fromJson(jsonResponse, JsonArray.class);
                    } catch (Exception ex) {
                    }
                }

                if (cardArray != null && cardArray.size() > 0) {
                    dummyDeckVisual = CardFactory.createVisualCard(cardArray.get(0).toString());
                    dummyDeckVisual.isFaceUp = false;
                    dummyDeckVisual.setScale(0.5f);
                    dummyDeckVisual.setPosition(50, 350);
                    stage.addActor(dummyDeckVisual);

                    for (JsonElement element : cardArray) {
                        CardActor visualCard = CardFactory.createVisualCard(element.toString());
                        if (visualCard == null || visualCard.getData() == null)
                            continue;
                        visualCard.setVisible(false);
                        visualCard.isFaceUp = false;
                        visualCard.setScale(0.5f);

                        // ============================================================
                        // FILTER + DUPLIKAT: Hitung berapa kali kartu ini ada di deck
                        // (mendukung kartu duplikat hasil gacha)
                        // ============================================================
                        String cid = visualCard.getData().id != null ? visualCard.getData().id : "";
                        int wantedCount = 0;
                        for (int k = 0; k < playerDeckIds.size; k++) {
                            if (cid.equals(playerDeckIds.get(k)))
                                wantedCount++;
                        }

                        if (wantedCount > 0) {
                            // Kopi pertama: pakai CardActor yang sudah dibuat
                            visualCard.setPosition(50, 350);
                            deck.add(visualCard);
                            interactionHandler.registerCard(visualCard);
                            stage.addActor(visualCard);

                            // Kopi ke-2, ke-3, dst: buat CardActor baru dari JSON yang sama
                            for (int k = 1; k < wantedCount; k++) {
                                CardActor dupCard = CardFactory.createVisualCard(element.toString());
                                if (dupCard != null) {
                                    dupCard.setVisible(false);
                                    dupCard.isFaceUp = false;
                                    dupCard.setScale(0.5f);
                                    dupCard.setPosition(50, 350);
                                    deck.add(dupCard);
                                    interactionHandler.registerCard(dupCard);
                                    stage.addActor(dupCard);
                                }
                            }
                        }
                    }

                    // --- BANGUN DECK MUSUH SESUAI getAIDeckForLevel ---
                    Array<String> aiDeckNames = enemyAI.getAIDeckForLevel(levelId, enemyProfile.faction);

                    // Siapkan pool kartu cadangan jika nama spesifik belum ada di API
                    Array<JsonElement> availableEnemyCards = new Array<>();
                    for (JsonElement element : cardArray) {
                        com.google.gson.JsonObject obj = element.getAsJsonObject();
                        if (obj.has("faction")
                                && obj.get("faction").getAsString().equalsIgnoreCase(enemyProfile.faction)) {
                            availableEnemyCards.add(element);
                        }
                    }

                    for (String aiCardName : aiDeckNames) {
                        boolean found = false;
                        for (JsonElement element : cardArray) {
                            com.google.gson.JsonObject obj = element.getAsJsonObject();
                            if (obj.has("name") && obj.get("name").getAsString().equalsIgnoreCase(aiCardName)) {
                                CardActor aiCard = CardFactory.createVisualCard(element.toString());
                                aiCard.setVisible(false);
                                aiCard.isFaceUp = false;
                                aiCard.setScale(0.5f);
                                aiCard.setPosition(1500, 800);
                                enemyDeck.add(aiCard);
                                stage.addActor(aiCard);
                                found = true;
                                break; // Lanjut ke kartu berikutnya di aiDeckNames
                            }
                        }

                        // JIKA KARTU SPESIFIK TIDAK DITEMUKAN DI DATABASE, AMBIL ACAK DARI FAKSINYA
                        if (!found && availableEnemyCards.size > 0) {
                            JsonElement randomCard = availableEnemyCards.random();
                            CardActor aiCard = CardFactory.createVisualCard(randomCard.toString());
                            aiCard.setVisible(false);
                            aiCard.isFaceUp = false;
                            aiCard.setScale(0.5f);
                            aiCard.setPosition(1500, 800);
                            enemyDeck.add(aiCard);
                            stage.addActor(aiCard);
                            Gdx.app.log("Gameplay", "Fallback: Menggunakan " + aiCard.getData().name + " karena "
                                    + aiCardName + " tidak ada di API");
                        }
                    }
                    Gdx.app.log("Gameplay", "Enemy Deck terisi: " + enemyDeck.size + " kartu.");

                    // FALLBACK JIKA API TIDAK MENGEMBALIKAN KARTU MUSUH (KOSONG DI DB)
                    if (enemyDeck.size == 0) {
                        Gdx.app.log("Gameplay", "WARNING: Kartu musuh tidak ditemukan di API! Menggunakan fallback...");
                        for (int i = 0; i < 10; i++) {
                            com.NCFrontend.models.ProgramData dummyData = new com.NCFrontend.models.ProgramData(
                                    "FALLBACK MALWARE " + i, 1, 3, 10, "MALWARE", "Basic attack malware.");
                            dummyData.faction = enemyProfile.faction;

                            Texture tex;
                            try {
                                tex = new Texture(Gdx.files.internal("images/CardBack.png"));
                            } catch (Exception e) {
                                com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(210, 300,
                                        com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
                                pix.setColor(com.badlogic.gdx.graphics.Color.RED);
                                pix.fill();
                                tex = new Texture(pix);
                                pix.dispose();
                            }
                            CardActor fallbackCard = new CardActor(dummyData, tex);
                            fallbackCard.isFaceUp = false;
                            fallbackCard.setScale(0.5f);
                            fallbackCard.setPosition(Gdx.graphics.getWidth() - 200, Gdx.graphics.getHeight() + 100);
                            stage.addActor(fallbackCard);
                            interactionHandler.registerCard(fallbackCard);
                            enemyDeck.add(fallbackCard);
                        }
                    }
                    enemyDeck.shuffle();
                    smoothOpeningHand();

                    // Draw initial hand for enemy
                    for (int i = 0; i < 5; i++) {
                        if (enemyDeck.size > 0 && enemyHand.size < MAX_HAND_SIZE) {
                            CardActor drawn = enemyDeck.pop();
                            drawn.isFaceUp = false;
                            enemyHand.add(drawn);
                        }
                    }

                    playCinematicIntro();
                    isInitialized = true;
                }
            }

            @Override
            public void onError(Throwable t) {
                Gdx.app.error("Game", "Koneksi Backend Gagal!");
            }
        });
    }

    private void playCinematicIntro() {
        phaseManager.currentPhase = GamePhaseManager.GamePhase.LANE_SETUP;
        spawnLaneCards();
        showLevelIntroNotification();
    }

    /** Tampilkan notifikasi aturan spesial di awal Level 3-5 (kedua faksi) */
    private void showLevelIntroNotification() {
        boolean isOmega = playerProfile != null && playerProfile.faction.equalsIgnoreCase("OMEGA");
        final float delay = 1.5f;

        if (!isOmega) {
            // ===== SYSADMIN =====
            if (levelId == 3) {
                stage.addAction(Actions.sequence(Actions.delay(delay), Actions.run(() -> uiManager.showNotification(
                        "⚠ DATA LEAK AKTIF! ⚠\n" +
                                "Jika jalur Dark Node tidak terjaga,\n" +
                                "Sysadmin terkena -2 HP setiap giliran!"))));
            } else if (levelId == 4) {
                stage.addAction(Actions.sequence(Actions.delay(delay), Actions.run(() -> uiManager.showNotification(
                        "⚠ DMZ HAZARD AKTIF! ⚠\n" +
                                "Semua kartu di jalur DMZ kehilangan\n" +
                                "-1 HP setiap akhir giliran!"))));
            } else if (levelId == 5) {
                stage.addAction(Actions.sequence(Actions.delay(delay), Actions.run(() -> uiManager.showNotification(
                        "☠ FORK BOMB PROTOCOL AKTIF! ☠\n" +
                                "Setiap Giliran ke-6, O.M.E.G.A\n" +
                                "menghancurkan SEMUA kartu di 1 jalur acak!"))));
            }
        } else {
            // ===== OMEGA =====
            if (levelId == 3) {
                stage.addAction(Actions.sequence(Actions.delay(delay), Actions.run(() -> uiManager.showNotification(
                        "✦ SHADOW PROTOCOL AKTIF! ✦\n" +
                                "Kartu OMEGA PERTAMA di jalur Dark Node\n" +
                                "mendapat STEALTH: tidak bisa diserang 1 giliran!"))));
            } else if (levelId == 4) {
                stage.addAction(Actions.sequence(Actions.delay(delay), Actions.run(() -> uiManager.showNotification(
                        "⚠ THE HONEYPOT AKTIF! ⚠\n" +
                                "AI telah menjebak 1 jalur secara acak!\n" +
                                "Kartu yang masuk ke sana langsung di-STUN!"))));
            } else if (levelId == 5) {
                stage.addAction(Actions.sequence(Actions.delay(delay), Actions.run(() -> uiManager.showNotification(
                        "☠ SYSTEM LOCKDOWN AKTIF! ☠\n" +
                                "Setiap Giliran ke-5, The Warden membekukan\n" +
                                "1 jalur: kartu di sana tidak bisa menyerang!"))));
            }
        }
    }

    public void drawCard() {
        if (deck.size > 0 && hand.size < MAX_HAND_SIZE) {
            CardActor card = deck.pop();
            card.setVisible(true);
            card.isFaceUp = true;
            hand.add(card);
            updateHandPositions();
            uiManager.updateDeckCount(deck.size);
        }
    }

    public void updateHandPositions() {
        float screenWidth = Gdx.graphics.getWidth();
        float handScale = 1.0f;
        float cardWidth = 210 * handScale;
        float spacing = -40;
        float totalWidth = (hand.size * cardWidth) + ((hand.size - 1) * spacing);
        float startX = (screenWidth - totalWidth) / 2f;

        for (int i = 0; i < hand.size; i++) {
            CardActor card = hand.get(i);
            float targetX = startX + (i * (cardWidth + spacing));
            float targetY = -10;
            card.setUserObject(new Vector2(targetX, targetY));
            card.clearActions();
            card.addAction(Actions.moveTo(targetX, targetY, 0.3f, Interpolation.pow3Out));
            card.addAction(Actions.scaleTo(handScale, handScale, 0.3f));
        }
        refreshHandZIndex();
    }

    public void refreshHandZIndex() {
        for (CardActor c : hand)
            c.toFront();
    }

    /** Tempatkan kartu pemain di slot board (default: kartu pemain). */
    public void placeCardInSlot(CardActor card, String zoneName, Actor dropZone) {
        placeCardInSlot(card, zoneName, dropZone, false);
    }

    /**
     * Tempatkan kartu di slot board. Jika isEnemy=true, masuk ke enemyActiveCards.
     */
    public void placeCardInSlot(CardActor card, String zoneName, Actor dropZone, boolean isEnemy) {
        card.clearActions();
        card.setScale(0.55f);

        // Kartu di-scale dari origin (titik tengah). Posisi setPosition adalah pojok
        // kiri bawah.
        // Visual center X = posX + originX, Visual center Y = posY + originY (tidak
        // berubah oleh scale)
        // Agar visual center tepat di tengah drop zone:
        // posX + card.getWidth()/2 = dropZone.getX() + dropZone.getWidth()/2
        float targetX = dropZone.getX() + (dropZone.getWidth() - card.getWidth()) / 2f;
        if (isEnemy) {
            targetX += 20f; // Menyesuaikan dengan offset +20f dari gambar lane musuh
        }

        float targetY;
        if (isEnemy) {
            // Sisi musuh: letakkan persis di tengah kotak lane musuh (yang posisinya di Y +
            // 300f dari dropZone player)
            float enemyLaneH = 195f;
            targetY = dropZone.getY() + 300f + (enemyLaneH - card.getHeight()) / 2f;
        } else {
            // Sisi player: tengahkan secara vertikal di dalam drop zone
            targetY = dropZone.getY() + (dropZone.getHeight() - card.getHeight()) / 2f;
        }

        card.setPosition(targetX, targetY);

        if (isEnemy) {
            card.setVisible(true);
            card.isEnemyCard = true;
            enemyActiveCards.put(zoneName, card);
            // Daftarkan enemy card untuk inspect (right-click popup)
            interactionHandler.setupEnemyInspect(card);
        } else {
            activeCards.put(zoneName, card);
            AudioManager.getInstance().playCardReplaced();
        }
    }

    public void spawnLaneCards() {
        // HANYA SPAWN KARTU UNTUK JALUR YANG AKTIF DI LEVEL INI!
        for (String laneName : activeLanes) {
            com.NCFrontend.models.ProgramData laneData = new com.NCFrontend.models.ProgramData(laneName, 0, 0, 0,
                    "LANE", "");
            String prefix = laneName.replace(" ", "");
            String suffix = playerProfile.faction.equalsIgnoreCase("OMEGA") ? "_Malw.png" : "_Prog.png";

            Texture tex;
            try {
                tex = new Texture(Gdx.files.internal("images/" + prefix + suffix));
            } catch (Exception e) {
                // Fallback jika gambar spesifik belum ada
                Gdx.app.error("Gameplay", "Gagal memuat: " + prefix + suffix);
                com.badlogic.gdx.graphics.Pixmap pix = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
                pix.setColor(0.5f, 0.5f, 0.5f, 1f);
                pix.fill();
                tex = new Texture(pix);
                pix.dispose();
            }

            CardActor laneCard = new CardActor(laneData, tex);
            laneCard.isFaceUp = true;
            hand.add(laneCard);
            stage.addActor(laneCard);
            interactionHandler.registerCard(laneCard);
        }
        updateHandPositions();
    }

    private void smoothOpeningHand() {
        Array<CardActor> cost1 = new Array<>(), cost2 = new Array<>(), expensive = new Array<>();
        for (CardActor c : deck) {
            int cost = c.getData().ramCost;
            if (cost <= 1)
                cost1.add(c);
            else if (cost == 2)
                cost2.add(c);
            else
                expensive.add(c);
        }
        cost1.shuffle();
        cost2.shuffle();
        expensive.shuffle();
        Array<CardActor> newDeck = new Array<>();
        for (int i = 0; i < 2; i++) {
            if (cost1.size > 0)
                newDeck.add(cost1.pop());
            if (cost2.size > 0)
                newDeck.add(cost2.pop());
        }
        newDeck.addAll(cost1);
        newDeck.addAll(cost2);
        newDeck.addAll(expensive);
        newDeck.reverse();
        deck.clear();
        deck.addAll(newDeck);
    }

    private int getPlayableCardCount(Array<CardActor> list) {
        int count = 0;
        for (CardActor c : list) {
            if (c.getData() != null && !"LANE".equalsIgnoreCase(c.getData().type)) {
                count++;
            }
        }
        return count;
    }

    public void checkGameOver() {
        if (!isInitialized)
            return;

        if (playerProfile.hp <= 0) {
            game.setScreen(new MatchResultScreen(game, false, playerProfile.faction, levelId));
            return;
        } else if (enemyProfile.hp <= 0) {
            game.setScreen(new MatchResultScreen(game, true, playerProfile.faction, levelId));
            return;
        }

        if (playerProfile.faction.equalsIgnoreCase("Sysadmin")) {
            if (getPlayableCardCount(deck) == 0 && getPlayableCardCount(hand) == 0 && activeCards.size == 0) {
                game.setScreen(new MatchResultScreen(game, false, playerProfile.faction, levelId));
                return;
            }
        }
        if (enemyProfile.faction.equalsIgnoreCase("Sysadmin")) {
            if (getPlayableCardCount(enemyDeck) == 0 && getPlayableCardCount(enemyHand) == 0 && enemyActiveCards.size == 0) {
                game.setScreen(new MatchResultScreen(game, true, playerProfile.faction, levelId));
                return;
            }
        }
    }

    public void openSettings() {
        // 1. Ubah state menjadi PAUSED agar logika game tidak jalan di latar belakang
        gameState = GameState.PAUSED;
        // 2. Tampilkan SettingsPopup
        new com.NCFrontend.managers.SettingsPopup(stage, () -> {
            // Ketika SettingsPopup ditutup, buka kembali Pause Menu
            if (uiManager != null) {
                uiManager.togglePauseMenu();
            }
        }).show();
    }

    @Override
    public void render(float delta) {
        // --- MEMANGGIL FITUR PAUSE MENU (Dengan Tombol Animasi PNG Terpisah) ---
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
            if (uiManager != null) {
                uiManager.togglePauseMenu(); // Ini akan memanggil toggle animasi kita di UIManager
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
        checkGameOver();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (uiManager != null) {
            uiManager.dispose();
        }
    }
}
