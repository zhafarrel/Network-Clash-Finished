package com.NCFrontend.screens;

import com.NCFrontend.network.ApiClient;
import com.NCFrontend.network.ProfileSyncManager;
import com.NCFrontend.logic.CardFactory;
import com.NCFrontend.managers.GachaCollectionManager;
import com.NCFrontend.managers.SessionManager;
import com.NCFrontend.ui.CardActor;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class DeckBuilderScreen extends ScreenAdapter {
    private Game game;
    private Stage stage;
    private String selectedFaction;

    private Table collectionTable;
    private Group deckPanelGroup;
    private Label counterLabel;

    private Array<CardActor> collectionCards;
    /** ID kartu di deck — menggunakan Array<String> agar mendukung kartu duplikat.
     *  Contoh: ["prog_01", "prog_01", "malw_03"] artinya prog_01 ada 2 kopi di deck. */
    private Array<String> deckCardIds;
    /** Jumlah salinan tiap kartu yang DIMILIKI pemain (dari gacha). */
    private ObjectMap<String, Integer> ownedCounts = new ObjectMap<>();
    private ObjectMap<String, Texture> textureCache = new ObjectMap<>();
    /** Map dari cardId ke CardActor untuk penggunaan di panel deck kanan. */
    private ObjectMap<String, CardActor> cardActorMap = new ObjectMap<>();

    private final int MAX_DECK_SIZE;
    private boolean isDialogOpen = false;

    private int currentPage = 0;
    private final int CARDS_PER_PAGE = 15;
    private TextButton btnPrevPage;
    private TextButton btnNextPage;
    private Label pageLabel;

    private BitmapFont font;
    private TextButton.TextButtonStyle btnStyleVisible;
    private TextButton.TextButtonStyle btnStyleTransparent;

    private Texture mainBgTex;
    private Texture btnTex;
    private int currentLevelId;

    public DeckBuilderScreen(Game game, String selectedFaction, int levelId) {
        this.game = game;
        this.selectedFaction = selectedFaction;
        this.currentLevelId = levelId;
        this.MAX_DECK_SIZE = 10 + (levelId - 1) * 2; // Level 1 = 10, Level 5 = 18
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        collectionCards = new Array<>();
        deckCardIds = new Array<>();

        initTexturesAndStyles();
        setupUI();
    }

    private Texture getCardTexture(String id) {
        if (textureCache.containsKey(id)) {
            return textureCache.get(id);
        }
        Texture tex;
        try {
            tex = new Texture(Gdx.files.internal("images/" + id + ".png"));
        } catch (Exception e) {
            tex = new Texture(Gdx.files.internal("libgdx.png"));
        }
        textureCache.put(id, tex);
        return tex;
    }

    @Override
    public void show() {
        Gdx.app.log("DeckBuilder", "Mengambil data kartu...");

        ApiClient.fetchAllCards(new ApiClient.FetchCardsCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
                Gdx.app.postRunnable(() -> {
                    com.google.gson.Gson gson = new com.google.gson.Gson();
                    com.google.gson.JsonArray cardArray = null;

                    try {
                        com.google.gson.JsonObject root = com.google.gson.JsonParser.parseString(jsonResponse)
                            .getAsJsonObject();
                        if (root.has("data"))
                            cardArray = root.getAsJsonArray("data");
                    } catch (Exception e) {
                        try {
                            cardArray = gson.fromJson(jsonResponse, com.google.gson.JsonArray.class);
                        } catch (Exception ex) {
                        }
                    }

                    if (cardArray != null) {
                        // Ambil daftar kartu yang sudah dimiliki pemain (dari hasil gacha)
                        // Akun baru = koleksi kosong = tidak ada kartu di DeckBuilder
                        Array<String> ownedCardIds = GachaCollectionManager.getCollection(selectedFaction);
                        Gdx.app.log("DeckBuilder", "Kartu dimiliki (" + selectedFaction + "): " + ownedCardIds.size);

                        // Bangun ownedCounts: berapa salinan tiap kartu yang dimiliki
                        ownedCounts.clear();
                        for (String oid : ownedCardIds) {
                            ownedCounts.put(oid, ownedCounts.get(oid, 0) + 1);
                        }

                        for (com.google.gson.JsonElement element : cardArray) {
                            try {
                                final CardActor card = CardFactory.createVisualCard(element.toString());

                                if (card != null && card.getData() != null) {
                                    String cardFaction = card.getData().faction;

                                    if (cardFaction != null && cardFaction.equalsIgnoreCase(selectedFaction)) {

                                        // ============================================================
                                        //  FILTER KEPEMILIKAN: hanya tampilkan kartu yang sudah
                                        //  didapat dari gacha. Akun baru = koleksi kosong = 0 kartu.
                                        // ============================================================
                                        String cardId = card.getData().id != null ? card.getData().id : "";
                                        if (!ownedCardIds.contains(cardId, false)) {
                                            continue; // pemain belum punya kartu ini
                                        }

                                        Array<String> bannedCards = new Array<>();

                                        if (selectedFaction.equalsIgnoreCase("Sysadmin")) {
                                            Array<String> sysLocalhost = new Array<>(new String[] { "FIREWALL GOLEM",
                                                "ANTI-VIRUS PALADIN", "KERNEL GUARDIAN", "MUTEX LOCK" });
                                            Array<String> sysCloud = new Array<>(new String[] { "DATA MINER",
                                                "LOAD BALANCER", "BACKUP SERVER", "INTERRUPT HANDLER" });
                                            Array<String> sysDarkNode = new Array<>(new String[] { "HONEYPOT DECOY",
                                                "SANDBOX ENVIRONMENT", "TRACEROUTE SENTINEL", "THREAT HUNTER" });
                                            Array<String> sysDMZ = new Array<>(new String[] { "INTRUSION DETECTION SYSTEM",
                                                "REVERSE PROXY SHIELD", "WEB APP FIREWALL", "PORT SCANNER" });

                                            if (currentLevelId == 1) {
                                                bannedCards.addAll(sysCloud);
                                                bannedCards.addAll(sysDarkNode);
                                            } else if (currentLevelId == 2) {
                                                bannedCards.addAll(sysDarkNode);
                                            } else if (currentLevelId == 3) {
                                                bannedCards.addAll(sysDMZ);
                                            }

                                        } else if (selectedFaction.equalsIgnoreCase("OMEGA")) {
                                            Array<String> omegaCloud = new Array<>(new String[] { "SPYWARE WASP",
                                                "CRYPTO-JACKER", "DATA EXFILTRATOR", "SHADOW INSTANCE"});
                                            Array<String> omegaDarkNode = new Array<>(new String[] { "RANSOMWARE BEAST",
                                                "TROJAN KNIGHT", "C2 SERVER", "POLYMORPHIC VIRUS" });
                                            Array<String> omegaLocalhost = new Array<>(new String[] { "ROOTKIT WORM",
                                                "BOOT SECTOR VIRUS", "LOGIC BOMB", "PRIVILEGE ESCALATOR" });
                                            Array<String> omegaDMZ = new Array<>(new String[] { "DDOS SWARM",
                                                "SQLI PAYLOAD", "CROSS-SITE SCRIPTER", "PING OF DEATH" });

                                            if (currentLevelId == 1) {
                                                bannedCards.addAll(omegaCloud);
                                                bannedCards.addAll(omegaDarkNode);
                                            } else if (currentLevelId == 2) {
                                                bannedCards.addAll(omegaDarkNode);
                                            } else if (currentLevelId == 3) {
                                                bannedCards.addAll(omegaLocalhost);
                                            }
                                        }

                                        String cardName = card.getData().name != null
                                            ? card.getData().name.toUpperCase() : "";

                                        if (bannedCards.contains(cardName, false)) {
                                            continue;
                                        }

                                        card.isFaceUp = true;
                                        card.setScale(1f);
                                        card.setOrigin(card.getWidth() / 2f, card.getHeight() / 2f);

                                        getCardTexture(card.getData().id);
                                        // Simpan ke map agar bisa dipakai di panel deck kanan
                                        if (card.getData().id != null) {
                                            cardActorMap.put(card.getData().id, card);
                                        }

                                        card.addListener(new ClickListener() {
                                            @Override
                                            public boolean touchDown(InputEvent event, float x, float y, int pointer,
                                                                     int button) {
                                                if (button == Input.Buttons.RIGHT && !isDialogOpen) {
                                                    showCardDetail(card);
                                                    return true;
                                                }
                                                return super.touchDown(event, x, y, pointer, button);
                                            }

                                            @Override
                                            public void clicked(InputEvent event, float x, float y) {
                                                if (isDialogOpen || event.getButton() == Input.Buttons.RIGHT)
                                                    return;

                                                String cid = card.getData().id != null ? card.getData().id : "";
                                                int inDeck = getDeckCount(cid);
                                                int owned  = getOwnedCount(cid);

                                                if (inDeck < owned) {
                                                    // Masih ada salinan yang bisa ditambahkan
                                                    if (deckCardIds.size < MAX_DECK_SIZE) {
                                                        deckCardIds.add(cid);
                                                        updateGrids();
                                                    } else {
                                                        Gdx.app.log("DeckBuilder", "DECK PENUH!");
                                                    }
                                                } else {
                                                    // Semua salinan sudah di deck — klik lagi untuk hapus 1 kopi
                                                    deckCardIds.removeValue(cid, false);
                                                    updateGrids();
                                                }
                                            }
                                        });

                                        collectionCards.add(card);
                                    }
                                }
                            } catch (Exception e) {
                                Gdx.app.log("DeckBuilder", "Error memproses kartu: " + e.getMessage());
                            }
                        }
                    }
                    loadDeckFromPrefs();
                    updateGrids();
                });
            }

            @Override
            public void onError(Throwable t) {
                Gdx.app.error("DeckBuilder", "Gagal mengambil kartu: " + t.getMessage());
            }
        });
    }

    private void initTexturesAndStyles() {
        font = new BitmapFont();
        font.getData().setScale(1.5f);

        try {
            mainBgTex = new Texture(Gdx.files.internal("images/deck_panel_bg.png"));
        } catch (Exception e) {
            Pixmap bgPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            bgPix.setColor(new Color(0.05f, 0.05f, 0.05f, 1f));
            bgPix.fill();
            mainBgTex = new Texture(bgPix);
            bgPix.dispose();
        }

        Pixmap btnPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        btnPix.setColor(new Color(0.2f, 0.2f, 0.2f, 0f)); // Transparan untuk hitbox
        btnPix.fill();
        btnTex = new Texture(btnPix);
        btnPix.dispose();

        // Style 1: Untuk Tombol Prev & Next (Teks Terlihat)
        btnStyleVisible = new TextButton.TextButtonStyle();
        btnStyleVisible.font = font;
        btnStyleVisible.fontColor = Color.CYAN;
        btnStyleVisible.downFontColor = Color.GREEN;
        btnStyleVisible.disabledFontColor = Color.DARK_GRAY;
        btnStyleVisible.up = new TextureRegionDrawable(btnTex);

        // Style 2: Untuk Tombol Back & Compile (Teks Dihapus karena ada di PNG)
        btnStyleTransparent = new TextButton.TextButtonStyle();
        btnStyleTransparent.font = font;
        btnStyleTransparent.fontColor = Color.CLEAR;
        btnStyleTransparent.up = new TextureRegionDrawable(btnTex);
    }

    private void setupUI() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        // 1. BACKGROUND FULL SCREEN
        Image fullBackground = new Image(mainBgTex);
        fullBackground.setSize(screenW, screenH);
        stage.addActor(fullBackground);

        // 2. KELOMPOK DECK KANAN (Tembus pandang agar tombol bisa diklik)
        deckPanelGroup = new Group();
        deckPanelGroup.setSize(screenW, screenH);
        deckPanelGroup.setPosition(0, 0);
        deckPanelGroup.setTouchable(Touchable.childrenOnly);
        stage.addActor(deckPanelGroup);

        // --- LABEL JUMLAH KARTU ---
        counterLabel = new Label("Cards: 0 / " + MAX_DECK_SIZE, new Label.LabelStyle(font, Color.CYAN));
        // Ganti 0.88f (88% layar) jika kurang ke kanan/kiri, dan 0.94f jika kurang naik/turun
        counterLabel.setPosition(screenW * 0.9f, screenH * 0.96f);
        stage.addActor(counterLabel);

        // --- KOLEKSI KARTU KIRI (Di dalam Tabel agar rapi) ---
        collectionTable = new Table();
        collectionTable.setSize(screenW * 0.53f, screenH * 0.78f);
        collectionTable.setPosition(screenW * 0.02f, screenH * 0.12f);
        stage.addActor(collectionTable);

        // ==========================================================
        //  PAGINATION (SUDAH DIPADATKAN DAN DIGESER KE KANAN)
        // ==========================================================
        btnPrevPage = new TextButton("< PREV PAGE", btnStyleVisible);
        // Digeser ke 0.16f (16% layar dari kiri), aman dari tombol Back
        btnPrevPage.setBounds(screenW * 0.24f, screenH * 0.03f, 140, 50);
        stage.addActor(btnPrevPage);

        pageLabel = new Label("Page 1 / 1", new Label.LabelStyle(font, Color.WHITE));
        pageLabel.setBounds(screenW * 0.335f, screenH * 0.03f, 120, 50);
        pageLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        stage.addActor(pageLabel);

        btnNextPage = new TextButton("NEXT PAGE >", btnStyleVisible);
        btnNextPage.setBounds(screenW * 0.415f, screenH * 0.03f, 140, 50);
        stage.addActor(btnNextPage);

        // ==========================================================
        //  HITBOX TOMBOL MENU (BACK & COMPILE)
        // ==========================================================
        TextButton btnBack = new TextButton("", btnStyleTransparent);
        // 0.02f = Pojok kiri banget. Sesuaikan agar pas dengan PNG-mu
        btnBack.setBounds(screenW * 0.02f, screenH * 0.02f, 250, 60);
        stage.addActor(btnBack);

        TextButton btnSave = new TextButton("", btnStyleTransparent);
        // 0.83f = Pojok kanan banget. Sesuaikan agar pas dengan PNG-mu
        btnSave.setBounds(screenW * 0.83f, screenH * 0.02f, 250, 60);
        stage.addActor(btnSave);

        // --- LISTENERS ---
        btnPrevPage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!btnPrevPage.isDisabled()) {
                    currentPage--;
                    updateGrids();
                }
            }
        });

        btnNextPage.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!btnNextPage.isDisabled()) {
                    currentPage++;
                    updateGrids();
                }
            }
        });

        btnSave.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (deckCardIds.size == MAX_DECK_SIZE) {
                    saveDeckToPrefs();
                    // deckCardIds sudah berisi ID-id kartu (termasuk duplikat) siap dikirim ke GameplayScreen
                    game.setScreen(new GameplayScreen(game, selectedFaction, currentLevelId, deckCardIds));
                } else {
                    Gdx.app.log("DeckBuilder", "Gagal! Deck belum mencapai " + MAX_DECK_SIZE + " kartu. (" + deckCardIds.size + "/" + MAX_DECK_SIZE + ")");
                }
            }
        });

        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new LevelSelectionScreen(game, selectedFaction));
            }
        });
    }

    private void updateGrids() {
        collectionTable.clearChildren();
        deckPanelGroup.clearChildren();
        collectionTable.top().center().padTop(10);

        int maxPage = Math.max(0, (int) Math.ceil((float) collectionCards.size / CARDS_PER_PAGE) - 1);
        if (currentPage > maxPage) currentPage = maxPage;

        int startIndex = currentPage * CARDS_PER_PAGE;
        int endIndex = Math.min(startIndex + CARDS_PER_PAGE, collectionCards.size);

        pageLabel.setText("Page " + (currentPage + 1) + " / " + (maxPage + 1));
        btnPrevPage.setDisabled(currentPage == 0);
        btnNextPage.setDisabled(currentPage >= maxPage);

        int cols = 5;
        int currentCol = 0;
        float collScale = 0.78f;

        for (int i = startIndex; i < endIndex; i++) {
            final CardActor realCard = collectionCards.get(i);
            float cellWidth = realCard.getWidth() * collScale;
            float cellHeight = realCard.getHeight() * collScale;

            String cid    = realCard.getData().id != null ? realCard.getData().id : "";
            int inDeck    = getDeckCount(cid);
            int owned     = getOwnedCount(cid);
            // Semua salinan sudah di deck → tampilkan sebagai ghost
            boolean allInDeck = (inDeck >= owned && owned > 0);

            if (allInDeck) {
                // --- GHOST: semua salinan ada di deck ---
                Texture tex = getCardTexture(cid);
                Image ghostImage = new Image(tex);
                ghostImage.setColor(1f, 1f, 1f, 0.30f);

                Container<Image> wrapper = new Container<>(ghostImage);
                wrapper.setTransform(true);
                wrapper.size(realCard.getWidth(), realCard.getHeight());
                wrapper.setOrigin(wrapper.getPrefWidth() / 2f, wrapper.getPrefHeight() / 2f);
                wrapper.setScale(collScale);

                ghostImage.addListener(new ClickListener() {
                    @Override
                    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                        if (button == Input.Buttons.RIGHT && !isDialogOpen) {
                            showCardDetail(realCard); return true;
                        }
                        return super.touchDown(event, x, y, pointer, button);
                    }
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (isDialogOpen || event.getButton() == Input.Buttons.RIGHT) return;
                        // Hapus 1 salinan dari deck
                        deckCardIds.removeValue(cid, false);
                        updateGrids();
                    }
                });

                // Badge jumlah salinan di deck
                Label badge = new Label(inDeck + "/" + owned + " di deck",
                    new Label.LabelStyle(font, Color.YELLOW));
                badge.setFontScale(0.6f);

                Table cardEntry = new Table();
                cardEntry.add(wrapper).size(cellWidth, cellHeight).row();
                cardEntry.add(badge).center().padTop(2).row();
                collectionTable.add(cardEntry).pad(8).padBottom(4);

            } else {
                // --- AKTIF: masih ada salinan yang bisa ditambahkan ---
                Container<CardActor> wrapper = new Container<>(realCard);
                wrapper.setTransform(true);
                wrapper.size(realCard.getWidth(), realCard.getHeight());
                wrapper.setOrigin(wrapper.getPrefWidth() / 2f, wrapper.getPrefHeight() / 2f);
                wrapper.setScale(collScale);

                // Badge: tampilkan hanya jika sudah ada sebagian di deck
                Table cardEntry = new Table();
                cardEntry.add(wrapper).size(cellWidth, cellHeight).row();
                if (inDeck > 0) {
                    // Sebagian sudah di deck, sebagian masih available
                    Label badge = new Label(inDeck + "/" + owned + " di deck",
                        new Label.LabelStyle(font, Color.CYAN));
                    badge.setFontScale(0.6f);
                    cardEntry.add(badge).center().padTop(2).row();
                } else if (owned > 1) {
                    // Punya duplikat tapi belum ada di deck — tampilkan jumlah salinan
                    Label badge = new Label("x" + owned + " salinan",
                        new Label.LabelStyle(font, Color.LIGHT_GRAY));
                    badge.setFontScale(0.55f);
                    cardEntry.add(badge).center().padTop(2).row();
                }
                collectionTable.add(cardEntry).pad(8).padBottom(4);
            }

            currentCol++;
            if (currentCol >= cols) {
                currentCol = 0;
                collectionTable.row();
            }
        }

        // ==========================================================
        //  UPDATE LABEL COUNTER DECK KANAN ATAS
        // ==========================================================
        counterLabel.setText("Cards: " + deckCardIds.size + " / " + MAX_DECK_SIZE);
        counterLabel.getStyle().fontColor = (deckCardIds.size == MAX_DECK_SIZE) ? Color.GREEN : Color.CYAN;

        // ==========================================================
        //  KOORDINAT KARTU DECK KANAN
        // ==========================================================
        float deckScale = 0.76f;
        int gridCols = 5;

        float startX = Gdx.graphics.getWidth() * 0.59f;
        float startY = Gdx.graphics.getHeight() * 0.81f;

        float gapX = 210f * deckScale;
        float gapY = 300f * deckScale;

        // Deck panel: render tiap ID di deckCardIds sebagai CardActor penuh
        // agar semua tulisan (nama, stat, deskripsi) terlihat
        for (int i = 0; i < deckCardIds.size; i++) {
            final String cardId = deckCardIds.get(i);
            final int deckIdx  = i;

            int col = i % gridCols;
            int row = i / gridCols;

            float targetX = startX + (col * gapX);
            float targetY = startY - (row * gapY);

            // Ambil CardActor dari map; fallback ke Image jika belum dimuat
            CardActor srcActor = cardActorMap.get(cardId);
            if (srcActor != null) {
                // Buat CardActor baru dengan data yang sama agar tidak konflik posisi
                CardActor deckCard = new CardActor(srcActor.getData(), srcActor.illustrationTexture);
                deckCard.isFaceUp = true;
                deckCard.setOrigin(deckCard.getWidth() / 2f, deckCard.getHeight() / 2f);

                Container<CardActor> wrapper = new Container<>(deckCard);
                wrapper.setTransform(true);
                wrapper.size(deckCard.getWidth(), deckCard.getHeight());
                wrapper.setOrigin(deckCard.getWidth() / 2f, deckCard.getHeight() / 2f);
                wrapper.setScale(deckScale);
                wrapper.setPosition(targetX, targetY);

                // Klik kartu di panel deck → hapus 1 kopi dari deck
                wrapper.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (deckIdx < deckCardIds.size) {
                            deckCardIds.removeIndex(deckIdx);
                            updateGrids();
                        }
                    }
                });

                deckPanelGroup.addActor(wrapper);
            } else {
                // Fallback: tampilkan Image biasa jika CardActor belum tersedia
                Texture tex = getCardTexture(cardId);
                Image cardImage = new Image(tex);

                cardImage.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (deckIdx < deckCardIds.size) {
                            deckCardIds.removeIndex(deckIdx);
                            updateGrids();
                        }
                    }
                });

                Container<Image> wrapper = new Container<>(cardImage);
                wrapper.setTransform(true);
                wrapper.size(tex.getWidth(), tex.getHeight());
                wrapper.setOrigin(tex.getWidth() / 2f, tex.getHeight() / 2f);
                wrapper.setScale(deckScale);
                wrapper.setPosition(targetX, targetY);
                deckPanelGroup.addActor(wrapper);
            }
        }
    }

    // =====================================================================
    //  HELPER: Hitung jumlah kopi kartu di deck & di koleksi pemain
    // =====================================================================

    /** Hitung berapa kopi cardId yang sudah ada di deck. */
    private int getDeckCount(String cardId) {
        int count = 0;
        for (int i = 0; i < deckCardIds.size; i++) {
            if (cardId.equals(deckCardIds.get(i))) count++;
        }
        return count;
    }

    /** Hitung berapa kopi cardId yang dimiliki pemain (dari gacha). */
    private int getOwnedCount(String cardId) {
        return ownedCounts.get(cardId, 0);
    }

    private void showCardDetail(CardActor originalCard) {
        if (isDialogOpen) return;
        isDialogOpen = true;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0, 0, 0, 0.85f));
        pixmap.fill();
        final Texture dimTex = new Texture(pixmap);
        pixmap.dispose();

        Image dimBackground = new Image(dimTex);
        dimBackground.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        Texture cachedTex = getCardTexture(originalCard.getData().id);
        CardActor popupCard = new CardActor(originalCard.getData(), cachedTex);
        popupCard.isFaceUp = true;

        float zoomFactor = 1.8f;
        popupCard.setScale(zoomFactor);
        float scaledWidth = popupCard.getWidth() * zoomFactor;
        float scaledHeight = popupCard.getHeight() * zoomFactor;

        popupCard.setPosition(
            (Gdx.graphics.getWidth() - scaledWidth) / 1.75f,
            (Gdx.graphics.getHeight() - scaledHeight) / 1.25f);

        Label closeLabel = new Label("[ KLIK DIMANA SAJA UNTUK TUTUP ]", new Label.LabelStyle(font, Color.LIGHT_GRAY));
        float scaledYPosOfCardBottom = (Gdx.graphics.getHeight() - scaledHeight) / 2f;
        closeLabel.setPosition(
            (Gdx.graphics.getWidth() - closeLabel.getWidth()) / 2f,
            scaledYPosOfCardBottom - 40);

        final Group popupGroup = new Group();
        popupGroup.addActor(dimBackground);
        popupGroup.addActor(popupCard);
        popupGroup.addActor(closeLabel);

        dimBackground.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                popupGroup.remove();
                isDialogOpen = false;
                dimTex.dispose();
                return true;
            }
        });

        stage.addActor(popupGroup);
    }

    private void saveDeckToPrefs() {
        Preferences prefs = Gdx.app.getPreferences("NetworkClashSaveData");
        String userId = SessionManager.getUserId();
        String deckKey = "deck_" + selectedFaction.toLowerCase() + (userId != null ? "_" + userId : "");
        StringBuilder sb = new StringBuilder();
        for (String id : deckCardIds) {
            if (sb.length() > 0) sb.append(",");
            sb.append(id);
        }
        prefs.putString(deckKey, sb.toString());
        prefs.flush();
        ProfileSyncManager.syncProfileToBackend();
    }

    private void loadDeckFromPrefs() {
        Preferences prefs = Gdx.app.getPreferences("NetworkClashSaveData");
        String userId = SessionManager.getUserId();
        String factionStr = selectedFaction.toLowerCase();
        
        String lastLevelKey = "last_level_" + factionStr + (userId != null ? "_" + userId : "");
        int lastLevel = prefs.getInteger(lastLevelKey, -1);
        
        String deckKey = "deck_" + factionStr + (userId != null ? "_" + userId : "");
        
        if (lastLevel != currentLevelId) {
            // Level baru (atau level lain), bersihkan deck (hand)
            deckCardIds.clear();
            prefs.putInteger(lastLevelKey, currentLevelId);
            prefs.putString(deckKey, "");
            prefs.flush();
            ProfileSyncManager.syncProfileToBackend();
            return;
        }

        String storedDeck = prefs.getString(deckKey, "");
        deckCardIds.clear();
        if (!storedDeck.isEmpty()) {
            for (String id : storedDeck.split(",")) {
                String trimmed = id.trim();
                if (!trimmed.isEmpty()) {
                    int currentDeckCount = 0;
                    for (String dId : deckCardIds) {
                        if (dId.equals(trimmed)) currentDeckCount++;
                    }
                    if (currentDeckCount < getOwnedCount(trimmed)) {
                        deckCardIds.add(trimmed);
                    }
                }
            }
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (font != null) font.dispose();
        if (mainBgTex != null) mainBgTex.dispose();
        if (btnTex != null) btnTex.dispose();

        for (Texture tex : textureCache.values()) {
            tex.dispose();
        }
        textureCache.clear();
    }
}
