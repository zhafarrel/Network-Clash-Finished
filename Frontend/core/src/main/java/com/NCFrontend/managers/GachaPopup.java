package com.NCFrontend.managers;

import com.NCFrontend.logic.GachaPool;
import com.NCFrontend.logic.GachaPool.GachaResult;
import com.NCFrontend.logic.CardFactory;
import com.NCFrontend.managers.AudioManager;
import com.NCFrontend.network.ProfileSyncManager;
import com.NCFrontend.managers.InGameCurrencyManager;
import com.NCFrontend.ui.CardActor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

/**
 * GachaPopup — Overlay popup UI untuk fitur Gacha.
 *
 * MODE SAAT INI: UNLIMITED BALANCE (bypass Jigsaw Coin API).
 * Ketika API sudah terhubung, cukup ubah USE_UNLIMITED_MODE = false
 * dan aktifkan kembali blok kode loadBalance() dan performPull() yang
 * memanggil JigsawCoinManager.
 */
public class GachaPopup extends Table {

    // =====================================================================
    // FLAG MODE (dipertahankan untuk referensi, tidak lagi dipakai aktif)
    // =====================================================================
    /**
     * @deprecated Sistem koin sekarang menggunakan InGameCurrencyManager (NetCoin).
     *             Jigsaw Coin API digunakan di tempat terpisah untuk konversi
     *             eksternal.
     */
    @SuppressWarnings("unused")
    private static final boolean USE_UNLIMITED_MODE = false;

    // =====================================================================
    // BIAYA GACHA
    // =====================================================================
    public static final int COST_SINGLE = 100;
    public static final int COST_MULTI = 900;

    // =====================================================================
    // WARNA RARITY
    // =====================================================================
    /** SSR — Emas berkilau */
    private static final Color COLOR_SSR = new Color(1.0f, 0.82f, 0.0f, 1f);
    /** SR — Ungu terang */
    private static final Color COLOR_SR = new Color(0.78f, 0.35f, 1.0f, 1f);
    /** R — Biru langit */
    private static final Color COLOR_R = new Color(0.25f, 0.65f, 1.0f, 1f);
    /** C — Abu-abu perak */
    private static final Color COLOR_C = new Color(0.72f, 0.72f, 0.72f, 1f);

    // Warna border background per rarity
    private static final Color BG_SSR = new Color(0.25f, 0.18f, 0.0f, 1f);
    private static final Color BG_SR = new Color(0.15f, 0.05f, 0.25f, 1f);
    private static final Color BG_R = new Color(0.05f, 0.10f, 0.22f, 1f);
    private static final Color BG_C = new Color(0.12f, 0.12f, 0.12f, 1f);

    // =====================================================================
    // FIELDS
    // =====================================================================
    private final Stage parentStage;
    private final String faction;

    private Label balanceLabel;
    private Label statusLabel;
    private TextButton btnPull1x;
    private TextButton btnPull10x;
    private Table cardRevealTable;

    private boolean isPulling = false;

    private Skin skin;
    private Texture dimOverlayTex;
    private Texture panelBgTex;

    private java.util.Map<String, String> cardDataMap = new java.util.HashMap<>();

    // =====================================================================
    // KONSTRUKTOR
    // =====================================================================
    public GachaPopup(Stage parentStage, String faction) {
        this.parentStage = parentStage;
        this.faction = faction;

        fetchCardData();
        buildTextures();
        buildSkin();
        buildUI();
        animateIn();
        initBalance();
    }

    private void fetchCardData() {
        com.NCFrontend.network.ApiClient.fetchAllCards(new com.NCFrontend.network.ApiClient.FetchCardsCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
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
                    for (com.google.gson.JsonElement element : cardArray) {
                        try {
                            com.google.gson.JsonObject obj = element.getAsJsonObject();
                            if (obj.has("id")) {
                                cardDataMap.put(obj.get("id").getAsString(), obj.toString());
                            }
                        } catch (Exception e) {
                        }
                    }
                }
            }

            @Override
            public void onError(Throwable t) {
                Gdx.app.log("GachaPopup", "Gagal load card data: " + t.getMessage());
            }
        });
    }

    // =====================================================================
    // BUILD TEXTURES
    // =====================================================================
    private void buildTextures() {
        Pixmap dimPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        dimPix.setColor(new Color(0f, 0f, 0f, 0.82f));
        dimPix.fill();
        dimOverlayTex = new Texture(dimPix);
        dimPix.dispose();

        Pixmap panelPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        panelPix.setColor(new Color(0.05f, 0.03f, 0.12f, 0.97f));
        panelPix.fill();
        panelBgTex = new Texture(panelPix);
        panelPix.dispose();
    }

    // =====================================================================
    // BUILD SKIN
    // =====================================================================
    private void buildSkin() {
        skin = new Skin();

        com.badlogic.gdx.graphics.g2d.BitmapFont fontDefault = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        fontDefault.getData().setScale(1.15f);
        skin.add("default", fontDefault);

        com.badlogic.gdx.graphics.g2d.BitmapFont fontTitle = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        fontTitle.getData().setScale(1.7f);
        skin.add("title", fontTitle);

        com.badlogic.gdx.graphics.g2d.BitmapFont fontSmall = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        fontSmall.getData().setScale(0.9f);
        skin.add("small", fontSmall);

        com.badlogic.gdx.graphics.g2d.BitmapFont fontRarity = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        fontRarity.getData().setScale(1.0f);
        skin.add("rarity", fontRarity);

        java.util.function.Function<Color, TextureRegionDrawable> mkDrw = color -> {
            Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            p.setColor(color);
            p.fill();
            TextureRegionDrawable d = new TextureRegionDrawable(new Texture(p));
            p.dispose();
            return d;
        };

        // Label styles
        skin.add("default", new Label.LabelStyle(fontDefault, Color.WHITE));
        skin.add("title", new Label.LabelStyle(fontTitle, new Color(0.82f, 0.52f, 1.0f, 1f)));
        skin.add("small", new Label.LabelStyle(fontSmall, Color.LIGHT_GRAY));
        skin.add("balance", new Label.LabelStyle(fontTitle, COLOR_SSR));
        skin.add("status", new Label.LabelStyle(fontDefault, Color.YELLOW));
        skin.add("rarity", new Label.LabelStyle(fontRarity, Color.WHITE));
        skin.add("unlimited", new Label.LabelStyle(fontTitle, new Color(0.4f, 1.0f, 0.6f, 1f)));

        // Button style — pull (ungu)
        TextButton.TextButtonStyle tbs = new TextButton.TextButtonStyle();
        tbs.font = fontDefault;
        tbs.fontColor = Color.WHITE;
        tbs.up = mkDrw.apply(new Color(0.32f, 0.08f, 0.60f, 1f));
        tbs.over = mkDrw.apply(new Color(0.50f, 0.18f, 0.88f, 1f));
        tbs.down = mkDrw.apply(new Color(0.18f, 0.03f, 0.40f, 1f));
        tbs.disabled = mkDrw.apply(new Color(0.28f, 0.28f, 0.28f, 1f));
        skin.add("default", tbs);

        // Button style — close (merah)
        TextButton.TextButtonStyle closeTbs = new TextButton.TextButtonStyle();
        closeTbs.font = fontDefault;
        closeTbs.fontColor = Color.WHITE;
        closeTbs.up = mkDrw.apply(new Color(0.50f, 0.07f, 0.07f, 1f));
        closeTbs.over = mkDrw.apply(new Color(0.72f, 0.14f, 0.14f, 1f));
        closeTbs.down = mkDrw.apply(new Color(0.30f, 0.03f, 0.03f, 1f));
        skin.add("close", closeTbs);
    }

    // =====================================================================
    // BUILD UI
    // =====================================================================
    private void buildUI() {
        float sw = parentStage.getWidth();
        float sh = parentStage.getHeight();

        // Popup hampir full-screen agar kartu punya ruang cukup
        float panelW = sw * 0.97f;
        float panelH = sh * 0.96f;

        setBackground(new TextureRegionDrawable(panelBgTex));
        setSize(panelW, panelH);
        setOrigin(Align.center);
        pad(18);
        defaults().space(6);

        // ---- Baris 1: Title + Close ----
        Label titleLabel = new Label("[ GACHA TERMINAL ]", skin, "title");
        TextButton closeBtn = new TextButton("  TUTUP  ", skin, "close");
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                dismiss();
            }
        });
        Table topRow = new Table();
        topRow.add(titleLabel).expandX().left();

        topRow.add(closeBtn).right().padLeft(6);
        add(topRow).fillX().row();

        // ---- Baris 2: Rates info ----
        Label ratesLabel = new Label(
                "SSR 3%  |  SR 15%  |  R 42%  |  C 40%   [ 10x dijamin min. 1x SR ]",
                skin, "small");
        ratesLabel.setAlignment(Align.center);
        add(ratesLabel).fillX().padTop(2).row();

        // ---- Baris 3: Saldo ----
        Label coinIcon = new Label("JIGSAW COINS :", skin, "small");
        balanceLabel = new Label("Memuat...", skin, "balance");
        Table balanceRow = new Table();
        balanceRow.add(coinIcon).left().padRight(8);
        balanceRow.add(balanceLabel).left();
        add(balanceRow).left().padTop(4).row();

        addSeparator();

        // ---- Baris 4: Tombol Pull ----
        btnPull1x = new TextButton(
                "  PULL  1x      [ " + COST_SINGLE + " koin ]  ",
                skin);
        btnPull10x = new TextButton(
                "  PULL 10x     [ " + COST_MULTI + " koin ]  DISKON 10% + GARANSI SR  ",
                skin);

        btnPull1x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!isPulling) {
                    AudioManager.getInstance().playGachaButton();
                    performPull(1);
                }
            }
        });
        btnPull10x.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!isPulling) {
                    AudioManager.getInstance().playGachaButton();
                    performPull(10);
                }
            }
        });

        Table pullRow = new Table();
        pullRow.add(btnPull1x).expandX().fillX().padRight(10).height(55);
        pullRow.add(btnPull10x).expandX().fillX().height(55);
        add(pullRow).fillX().padTop(4).row();

        // ---- Baris 5: Status ----
        statusLabel = new Label("", skin, "status");
        statusLabel.setWrap(true);
        statusLabel.setAlignment(Align.center);
        add(statusLabel).fillX().padTop(4).row();

        addSeparator();

        // ---- Baris 6: Area Hasil Pull ----
        Label resultTitle = new Label("HASIL PULL :", skin, "small");
        add(resultTitle).left().row();

        cardRevealTable = new Table();
        cardRevealTable.top().center();
        ScrollPane scrollPane = new ScrollPane(cardRevealTable);
        scrollPane.setFadeScrollBars(true);
        scrollPane.setScrollingDisabled(true, false); // hanya scroll vertikal
        scrollPane.setClamp(true);
        add(scrollPane).expand().fill().padTop(4);
    }

    private void addSeparator() {
        Pixmap sepPix = new Pixmap(1, 2, Pixmap.Format.RGBA8888);
        sepPix.setColor(new Color(0.48f, 0.18f, 0.75f, 0.6f));
        sepPix.fill();
        Image sep = new Image(new Texture(sepPix));
        sepPix.dispose();
        add(sep).fillX().height(2).padTop(7).padBottom(7).row();
    }

    // =====================================================================
    // INISIALISASI SALDO (NetCoin — in-game currency lokal)
    // =====================================================================
    private void initBalance() {
        int balance = InGameCurrencyManager.getBalance();
        balanceLabel.setText(balance + " NetCoin");
        setButtonsEnabled(true);
        statusLabel.setText("1x = " + COST_SINGLE + " | 10x = " + COST_MULTI + " NetCoin");
    }

    /** Dipanggil hanya saat USE_UNLIMITED_MODE = false */
    private void loadBalanceFromApi() {
        String userId = SessionManager.getUserId();
        if (userId == null) {
            balanceLabel.setText("Login dulu!");
            setButtonsEnabled(false);
            statusLabel.setText("Kamu harus login untuk menggunakan gacha.");
            return;
        }
        balanceLabel.setText("Memuat...");
        com.NCFrontend.network.JigsawCoinManager.getBalance(userId,
                new com.NCFrontend.network.JigsawCoinManager.BalanceCallback() {
                    @Override
                    public void onSuccess(int balance) {
                        balanceLabel.setText(balance + " koin");
                        setButtonsEnabled(true);
                        statusLabel.setText("");
                    }

                    @Override
                    public void onFailed(String err) {
                        balanceLabel.setText("Error");
                        statusLabel.setText("Gagal memuat saldo: " + err);
                        setButtonsEnabled(false);
                    }
                });
    }

    // =====================================================================
    // LOGIKA PULL
    // =====================================================================
    private void performPull(int count) {
        int cost = (count == 1) ? COST_SINGLE : COST_MULTI;

        // Cek dan potong saldo NetCoin sebelum pull
        if (!InGameCurrencyManager.spendCoins(cost)) {
            int have = InGameCurrencyManager.getBalance();
            statusLabel.setText("NetCoin tidak cukup! Butuh " + cost + ", punya " + have + ".");
            statusLabel.setColor(Color.RED);
            return;
        }

        // Update tampilan saldo
        balanceLabel.setText(InGameCurrencyManager.getBalance() + " NetCoin");
        doPullAndReveal(count);
    }

    /** Pull langsung — mode unlimited */
    private void doPullAndReveal(int count) {
        isPulling = true;
        setButtonsEnabled(false);

        Array<GachaResult> results;

        // ================================================================
        // STARTER PACK: Pull 10x pertama dijamin LocalHost/DMZ/Wildcard
        // ================================================================
        boolean isFirstPullDone = GachaCollectionManager.isFirstPullDone(faction);
        Gdx.app.log("GachaDebug", "=== PULL DEBUG ===");
        Gdx.app.log("GachaDebug", "Faction: " + faction + " | Count: " + count + " | isFirstPullDone: " + isFirstPullDone);
        Gdx.app.log("GachaDebug", "UserID: " + com.NCFrontend.managers.SessionManager.getUserId());

        if (count == 10 && !isFirstPullDone) {
            Gdx.app.log("GachaDebug", ">>> MODE: STARTER PACK (pullStarterCards)");
            statusLabel.setText("✨ STARTER PACK!");
            statusLabel.setColor(new Color(0.4f, 1.0f, 0.6f, 1f));
            results = GachaPool.pullStarterCards(faction);
            GachaCollectionManager.markFirstPullDone(faction);
        } else {
            Gdx.app.log("GachaDebug", ">>> MODE: NORMAL PULL (pullCards)");
            statusLabel.setText("Menarik " + count + " kartu...");
            statusLabel.setColor(Color.LIGHT_GRAY);
            results = GachaPool.pullCards(faction, count);
        }

        Gdx.app.log("GachaDebug", "Kartu yang didapat (" + results.size + "):");
        for (GachaResult r : results) {
            Gdx.app.log("GachaDebug", "  -> " + r.cardId + " [" + r.rarity + "]");
        }
        Gdx.app.log("GachaDebug", "==================");

        Array<String> cardIds = new Array<>();
        for (GachaResult r : results)
            cardIds.add(r.cardId);
        GachaCollectionManager.addCards(faction, cardIds);

        // Sync coins and collection changes back to local backend
        ProfileSyncManager.syncProfileToBackend();

        revealCards(results);
        isPulling = false;
        setButtonsEnabled(true);
    }

    /** Pull via API — mode normal */
    private void performPullWithApi(int count) {
        String userId = SessionManager.getUserId();
        if (userId == null) {
            statusLabel.setText("Login dulu untuk gacha!");
            return;
        }

        int cost = (count == 1) ? COST_SINGLE : COST_MULTI;
        isPulling = true;
        setButtonsEnabled(false);
        statusLabel.setText("Memproses transaksi...");

        String refId = "gacha_" + count + "x_" + System.currentTimeMillis();
        com.NCFrontend.network.JigsawCoinManager.deductCoins(userId, cost, refId,
                new com.NCFrontend.network.JigsawCoinManager.TransactionCallback() {
                    @Override
                    public void onSuccess(int newBalance) {
                        balanceLabel.setText(newBalance + " koin");
                        doPullAndReveal(count);
                    }

                    @Override
                    public void onFailed(String err) {
                        statusLabel.setText("Transaksi gagal: " + err);
                        isPulling = false;
                        setButtonsEnabled(true);
                        loadBalanceFromApi();
                    }
                });
    }

    // =====================================================================
    // ANIMASI REVEAL KARTU — FLIP DRAMATIS
    // Fase 1: Semua kartu muncul face-down sekaligus (pop-in)
    // Fase 2: Setiap kartu dibalik satu per satu (squish → swap → expand)
    // =====================================================================
    private void revealCards(Array<GachaResult> results) {
        cardRevealTable.clearChildren();
        statusLabel.setText("Menunggu reveal...");
        statusLabel.setColor(Color.LIGHT_GRAY);

        final float CARD_W = 175f; // diperbesar lagi dari 140
        final float CARD_H = 230f; // diperbesar lagi dari 185
        final float APPEAR_STAGGER = 0.06f; // jeda antar kartu muncul face-down (60ms)
        final float APPEAR_DUR = 0.30f; // durasi pop-in tiap kartu
        final float FLIP_WAIT = 0.55f; // jeda setelah semua muncul, sebelum flip pertama
        final float FLIP_STAGGER = 0.38f; // jeda antar flip tiap kartu
        final float FLIP_HALF = 0.15f; // durasi setengah flip (squish atau expand)

        int totalCards = results.size;
        int cols = Math.min(totalCards, 5);
        int currentCol = 0;
        int countSSR = 0;
        int countSR = 0;

        // --- Muat Backside texture sekali ---
        Texture backsideTex;
        try {
            backsideTex = new Texture(Gdx.files.internal("images/Backside.png"));
        } catch (Exception e) {
            // Fallback: kotak ungu gelap
            Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            p.setColor(new Color(0.12f, 0.06f, 0.28f, 1f));
            p.fill();
            backsideTex = new Texture(p);
            p.dispose();
        }
        final Texture finalBackside = backsideTex;

        for (int i = 0; i < totalCards; i++) {
            final GachaResult result = results.get(i);

            if (result.rarity.equals(GachaPool.RARITY_SSR))
                countSSR++;
            else if (result.rarity.equals(GachaPool.RARITY_SR))
                countSR++;

            // Warna dan background sesuai rarity
            final Color rarityColor;
            final Color bgColor;
            switch (result.rarity) {
                case GachaPool.RARITY_SSR:
                    rarityColor = COLOR_SSR;
                    bgColor = BG_SSR;
                    break;
                case GachaPool.RARITY_SR:
                    rarityColor = COLOR_SR;
                    bgColor = BG_SR;
                    break;
                case GachaPool.RARITY_R:
                    rarityColor = COLOR_R;
                    bgColor = BG_R;
                    break;
                default:
                    rarityColor = COLOR_C;
                    bgColor = BG_C;
                    break;
            }

            // Muat CardActor penuh menggunakan CardFactory dengan json text
            String jsonDef = cardDataMap.get(result.cardId);
            if (jsonDef == null) {
                jsonDef = "{\"id\":\"" + result.cardId + "\",\"name\":\""
                        + result.cardId.replace("_", " ").toUpperCase() + "\",\"type\":\"PROGRAM\",\"faction\":\""
                        + faction + "\",\"ramCost\":1,\"description\":\"Missing description\"}";
            }
            final CardActor visualCard = CardFactory.createVisualCard(jsonDef);
            visualCard.isFaceUp = false; // mulai telungkup
            // CardActor berukuran 210x300. Kita sesuaikan scale-nya agar muat ke kotak
            // 175x230
            float scaleX = CARD_W / visualCard.getWidth();
            float scaleY = CARD_H / visualCard.getHeight();
            visualCard.setOrigin(0, 0);
            visualCard.setScale(scaleX, scaleY);
            visualCard.setPosition(0, 0);

            // --- Group untuk animasi flip (scaleX) ---
            final Group cardGroup = new Group();
            cardGroup.setTransform(true);
            cardGroup.setSize(CARD_W, CARD_H);
            cardGroup.setOrigin(CARD_W / 2f, CARD_H / 2f);

            cardGroup.addActor(visualCard);

            // Tambahkan event klik kanan untuk zoom popup
            cardGroup.addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (button == com.badlogic.gdx.Input.Buttons.RIGHT && visualCard.isFaceUp) {
                        showZoomedCard(result.cardId);
                        return true;
                    }
                    return false;
                }
            });

            // --- Label rarity: DI LUAR group agar tidak ikut terpencet flip ---
            final Label rarityLabel = new Label(result.rarity, skin, "rarity");
            rarityLabel.setColor(rarityColor);
            rarityLabel.setAlignment(Align.center);
            rarityLabel.setVisible(false); // tampil setelah flip

            // Background cell sesuai rarity
            Pixmap bgPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            bgPix.setColor(bgColor);
            bgPix.fill();
            Texture bgTex = new Texture(bgPix);
            bgPix.dispose();

            // Slot kartu: group (flip) + label rarity di bawah
            Table cardSlot = new Table();
            cardSlot.setBackground(new TextureRegionDrawable(bgTex));
            cardSlot.pad(4);
            cardSlot.add(cardGroup).size(CARD_W, CARD_H).row();
            cardSlot.add(rarityLabel).fillX().padTop(4).row();

            // -------------------------------------------------------
            // TIMING ANIMASI
            // cardAppearDelay = kapan kartu ini pop-in face-down
            // cardFlipDelay = kapan kartu ini mulai dibalik
            // waitBeforeFlip = delay di dalam sequence (setelah pop-in selesai)
            // -------------------------------------------------------
            float cardAppearDelay = i * APPEAR_STAGGER;
            float cardFlipDelay = FLIP_WAIT + i * FLIP_STAGGER;
            float waitBeforeFlip = Math.max(0f, cardFlipDelay - cardAppearDelay - APPEAR_DUR);

            // Mulai invisible & kecil
            cardGroup.setScale(0f);
            cardGroup.getColor().a = 0f;

            // SEQUENCE: pop-in → tunggu → flip
            cardGroup.addAction(Actions.sequence(
                    // FASE 1: Muncul face-down (elastis)
                    Actions.delay(cardAppearDelay),
                    Actions.parallel(
                            Actions.fadeIn(0.22f),
                            Actions.scaleTo(1f, 1f, APPEAR_DUR, Interpolation.elasticOut)),

                    // Tunggu giliran flip
                    Actions.delay(waitBeforeFlip),

                    // FASE 2A: Squish ke 0.001 (bukan 0f! — mencegah transform matrix singular
                    // yang merusak SpriteBatch render pipeline dan menghilangkan teks)
                    Actions.scaleTo(0.001f, 1f, FLIP_HALF, Interpolation.pow2In),

                    // MID-FLIP: Tukar ke gambar depan + SFX flip
                    Actions.run(() -> {
                        visualCard.isFaceUp = true;
                        rarityLabel.setVisible(true);
                        AudioManager.getInstance().playGachaFlip();
                    }),

                    // FASE 2B: Expand kembali ke ukuran normal (setengah flip kedua)
                    Actions.scaleTo(1f, 1f, FLIP_HALF, Interpolation.pow2Out)));

            // EFEK KHUSUS SSR: flash emas berulang setelah flip selesai
            if (result.rarity.equals(GachaPool.RARITY_SSR)) {
                float flashDelay = cardAppearDelay + APPEAR_DUR + waitBeforeFlip
                        + FLIP_HALF * 2f + 0.05f;
                cardGroup.addAction(Actions.sequence(
                        Actions.delay(flashDelay),
                        Actions.repeat(5, Actions.sequence(
                                Actions.color(new Color(1f, 0.90f, 0.15f, 1f), 0.09f),
                                Actions.color(Color.WHITE, 0.10f)))));
            }

            cardRevealTable.add(cardSlot).pad(5).size(CARD_W + 12f, CARD_H + 32f);

            currentCol++;
            if (currentCol >= cols) {
                currentCol = 0;
                cardRevealTable.row();
            }
        }

        // --- Status muncul setelah flip terakhir selesai ---
        final int fSSR = countSSR, fSR = countSR, fTotal = totalCards;
        float lastFlipAppearDelay = (totalCards - 1) * APPEAR_STAGGER;
        float lastFlipWaitBeforeFlip = Math.max(0f,
                FLIP_WAIT + (totalCards - 1) * FLIP_STAGGER - lastFlipAppearDelay - APPEAR_DUR);
        float allDone = lastFlipAppearDelay + APPEAR_DUR
                + lastFlipWaitBeforeFlip + FLIP_HALF * 2f + 0.2f;

        statusLabel.clearActions();
        statusLabel.addAction(Actions.sequence(
                Actions.delay(allDone),
                Actions.run(() -> {
                    StringBuilder msg = new StringBuilder("Selamat! Mendapat ").append(fTotal).append(" kartu");
                    if (fSSR > 0)
                        msg.append(" — ").append(fSSR).append("x \uD83C\uDF1F SSR");
                    else if (fSR > 0)
                        msg.append(" — ").append(fSR).append("x \u2B50 SR");
                    msg.append("!");
                    statusLabel.setText(msg.toString());
                    statusLabel.setColor(fSSR > 0 ? COLOR_SSR : fSR > 0 ? COLOR_SR : Color.WHITE);
                })));
    }

    // =====================================================================
    // HELPERS
    // =====================================================================
    private void setButtonsEnabled(boolean enabled) {
        btnPull1x.setDisabled(!enabled);
        btnPull10x.setDisabled(!enabled);
    }

    // =====================================================================
    // ZOOM KARTU (KLIK KANAN)
    // =====================================================================
    private void showZoomedCard(String cardId) {
        final Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);

        Pixmap bgPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        bgPix.setColor(new Color(0, 0, 0, 0.85f));
        bgPix.fill();
        Texture bgTex = new Texture(bgPix);
        bgPix.dispose();
        overlay.setBackground(new TextureRegionDrawable(bgTex));

        String jsonDef = cardDataMap.get(cardId);
        if (jsonDef == null) {
            jsonDef = "{\"id\":\"" + cardId + "\",\"name\":\"" + cardId.replace("_", " ").toUpperCase()
                    + "\",\"type\":\"PROGRAM\",\"faction\":\"" + faction
                    + "\",\"ramCost\":1,\"description\":\"Missing description\"}";
        }
        CardActor zoomedCard = CardFactory.createVisualCard(jsonDef);
        zoomedCard.isFaceUp = true;
        // The natural size is 210x300. Scale it up by 2f = 420x600
        float scale = 2.0f;
        zoomedCard.setOrigin(zoomedCard.getWidth() / 2f, zoomedCard.getHeight() / 2f);
        zoomedCard.setScale(scale);

        Container<CardActor> container = new Container<>(zoomedCard);
        container.prefSize(zoomedCard.getWidth() * scale, zoomedCard.getHeight() * scale);

        overlay.add(container).center();

        overlay.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                overlay.remove();
            }
        });

        if (getStage() != null) {
            getStage().addActor(overlay);
        } else if (getParent() != null && getParent().getStage() != null) {
            getParent().getStage().addActor(overlay);
        }
    }

    private void animateIn() {
        setScale(0.85f);
        getColor().a = 0f;
        addAction(Actions.parallel(
                Actions.fadeIn(0.25f),
                Actions.scaleTo(1f, 1f, 0.38f, Interpolation.swingOut)));
    }

    private void dismiss() {
        addAction(Actions.sequence(
                Actions.parallel(
                        Actions.fadeOut(0.2f),
                        Actions.scaleTo(0.85f, 0.85f, 0.2f, Interpolation.pow2In)),
                Actions.removeActor()));
    }

    public void showCentered() {
        float sw = parentStage.getWidth();
        float sh = parentStage.getHeight();

        final Image dimOverlay = new Image(dimOverlayTex);
        dimOverlay.setSize(sw, sh);
        dimOverlay.getColor().a = 0f;
        dimOverlay.addAction(Actions.fadeIn(0.2f));
        dimOverlay.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                dimOverlay.remove();
                dismiss();
                return true;
            }
        });

        parentStage.addActor(dimOverlay);
        setPosition((sw - getWidth()) / 2f, (sh - getHeight()) / 2f);
        parentStage.addActor(this);
    }
}
