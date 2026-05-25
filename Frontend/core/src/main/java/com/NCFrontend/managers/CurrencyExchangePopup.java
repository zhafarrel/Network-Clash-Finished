package com.NCFrontend.managers;

import com.NCFrontend.network.JigsawCoinManager;
import com.NCFrontend.network.ProfileSyncManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;

/**
 * CurrencyExchangePopup — Popup konversi antara Jigsaw Coin (JC) dan NetCoin.
 */
public class CurrencyExchangePopup {

    // =========================================================================
    // POSISI & UKURAN ELEMEN UI (Sesuaikan di sini untuk memindahkan tombol/teks)
    // =========================================================================
    public static final float POPUP_WIDTH = 1150f;
    public static final float POPUP_HEIGHT = 900f;

    // Tombol Keluar / Close Button (65x65)
    public static final float CLOSE_X = 1050f;
    public static final float CLOSE_Y = 805f;
    public static final float CLOSE_W = 65f;
    public static final float CLOSE_H = 65f;

    // Angka Saldo Kartu Kiri (Overlay JC / NetCoin)
    public static final float LEFT_BAL_X = 200f;
    public static final float LEFT_BAL_Y = 660f;
    public static final float LEFT_BAL_W = 250f;
    public static final float LEFT_BAL_H = 45f;

    // Angka Saldo Kartu Kanan (Overlay NetCoin / JC)
    public static final float RIGHT_BAL_X = 800f;
    public static final float RIGHT_BAL_Y = 660f;
    public static final float RIGHT_BAL_W = 250f;
    public static final float RIGHT_BAL_H = 45f;

    // Tab Kiri (JC to NetCoin) (275x75)
    public static final float TAB_LEFT_X = 300f;
    public static final float TAB_LEFT_Y = 515f;
    public static final float TAB_LEFT_W = 275f;
    public static final float TAB_LEFT_H = 75f;

    // Tab Kanan (NetCoin to JC) (275x75)
    public static final float TAB_RIGHT_X = 575f;
    public static final float TAB_RIGHT_Y = 515f;
    public static final float TAB_RIGHT_W = 275f;
    public static final float TAB_RIGHT_H = 75f;

    // Tombol Kurangi / Minus Button (100x100)
    public static final float BTN_MINUS_X = 270f;
    public static final float BTN_MINUS_Y = 360f;
    public static final float BTN_MINUS_W = 100f;
    public static final float BTN_MINUS_H = 100f;

    // Angka Jumlah Input / Amount Label
    public static final float AMOUNT_LABEL_X = 320f;
    public static final float AMOUNT_LABEL_Y = 360f;
    public static final float AMOUNT_LABEL_W = 500f;
    public static final float AMOUNT_LABEL_H = 100f;

    // Tombol Tambah / Plus Button (100x100)
    public static final float BTN_PLUS_X = 700f;
    public static final float BTN_PLUS_Y = 360f;
    public static final float BTN_PLUS_W = 100f;
    public static final float BTN_PLUS_H = 100f;

    // Dimensi Umum Tombol Cepat (-5, -10, -50, MAX) (100x50)
    public static final float QUICK_Y = 300f;
    public static final float QUICK_W = 100f;
    public static final float QUICK_H = 50f;

    // Koordinat X Tombol Cepat
    public static final float QUICK_M5_X = 345f;
    public static final float QUICK_M10_X = 465f;
    public static final float QUICK_M50_X = 585f;
    public static final float QUICK_MAX_X = 705f;

    // Angka Preview Hasil Konversi (Overlay)
    public static final float PREVIEW_LABEL_X = -90f;
    public static final float PREVIEW_LABEL_Y = 195f;
    public static final float PREVIEW_LABEL_W = 1150f;
    public static final float PREVIEW_LABEL_H = 45f;

    // Tombol CONVERT (1050x100)
    public static final float BTN_CONVERT_X = 50f;
    public static final float BTN_CONVERT_Y = 35f;
    public static final float BTN_CONVERT_W = 1050f;
    public static final float BTN_CONVERT_H = 100f;

    // Respons/Status dari Server
    public static final float STATUS_LABEL_X = 30f;
    public static final float STATUS_LABEL_Y = 20f;
    public static final float STATUS_LABEL_W = 1050f;
    public static final float STATUS_LABEL_H = 25f;

    // =========================================================================
    // KURS KONVERSI
    // =========================================================================
    public static final int JC_TO_NC_RATE = 100;
    public static final int NC_TO_JC_RATE = 100;

    private final Stage stage;
    private final Group rootGroup; // full-screen group (dim overlay + panel)

    // State
    private int jigsawBalance = -1; // -1 = belum dimuat dari API
    private int netCoinBalance;
    private boolean isJcToNc = true; // arah konversi saat ini
    private int amount = 1; // unit: jumlah JC (atau batches NC→JC)
    private boolean isBusy = false; // sedang menunggu respons API

    // UI Elements
    private Group panel;
    private Image bgImage;
    private Image btnClose;
    private Image tabLeft;
    private Image tabRight;
    private Image btnMinus;
    private Image btnPlus;
    private Image btnConvert;
    private Image btnM5, btnM10, btnM50, btnMax;

    private Label leftBalLabel;
    private Label rightBalLabel;
    private Label amountLabel;
    private Label previewLabel;
    private Label statusLabel;

    // Textures
    private Texture dimTex;
    private Texture bgJcToNc, bgNcToJc;
    private Texture btnEscTex, btnMinTex, btnPlusTex, btnConvertTex;
    private Texture btnM5Tex, btnM10Tex, btnM50Tex, btnMaxTex;
    private Texture btnJcToNcOn, btnJcToNcOff, btnNcToJcOn, btnNcToJcOff;

    // Fonts
    private BitmapFont fntBal, fntAmount, fntLabels, fntPreview;

    public CurrencyExchangePopup(Stage stage) {
        this.stage = stage;
        this.netCoinBalance = InGameCurrencyManager.getBalance();

        buildTextures();
        buildFonts();
        rootGroup = new Group();
        buildUI();
        loadJigsawBalance();
    }

    public void show() {
        float sw = stage.getWidth();
        float sh = stage.getHeight();
        rootGroup.setSize(sw, sh);
        rootGroup.getColor().a = 0f;
        stage.addActor(rootGroup);
        rootGroup.addAction(Actions.fadeIn(0.22f));
    }

    private void dismiss() {
        rootGroup.addAction(Actions.sequence(
                Actions.fadeOut(0.18f),
                Actions.run(() -> {
                    // Dispose Textures
                    if (bgJcToNc != null)
                        bgJcToNc.dispose();
                    if (bgNcToJc != null)
                        bgNcToJc.dispose();
                    if (btnEscTex != null)
                        btnEscTex.dispose();
                    if (btnMinTex != null)
                        btnMinTex.dispose();
                    if (btnPlusTex != null)
                        btnPlusTex.dispose();
                    if (btnConvertTex != null)
                        btnConvertTex.dispose();
                    if (btnM5Tex != null)
                        btnM5Tex.dispose();
                    if (btnM10Tex != null)
                        btnM10Tex.dispose();
                    if (btnM50Tex != null)
                        btnM50Tex.dispose();
                    if (btnMaxTex != null)
                        btnMaxTex.dispose();
                    if (btnJcToNcOn != null)
                        btnJcToNcOn.dispose();
                    if (btnJcToNcOff != null)
                        btnJcToNcOff.dispose();
                    if (btnNcToJcOn != null)
                        btnNcToJcOn.dispose();
                    if (btnNcToJcOff != null)
                        btnNcToJcOff.dispose();
                    if (dimTex != null)
                        dimTex.dispose();

                    // Dispose Fonts
                    if (fntBal != null)
                        fntBal.dispose();
                    if (fntAmount != null)
                        fntAmount.dispose();
                    if (fntLabels != null)
                        fntLabels.dispose();
                    if (fntPreview != null)
                        fntPreview.dispose();
                }),
                Actions.removeActor()));
    }

    private void buildTextures() {
        Pixmap fallbackPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fallbackPix.setColor(Color.DARK_GRAY);
        fallbackPix.fill();
        Texture fallbackTex = new Texture(fallbackPix);
        fallbackPix.dispose();

        dimTex = mkTex(new Color(0f, 0f, 0f, 0.86f));

        try {
            bgJcToNc = new Texture(Gdx.files.internal("images/bg_exc_jc_to_nc.png"));
        } catch (Exception e) {
            bgJcToNc = fallbackTex;
        }

        try {
            bgNcToJc = new Texture(Gdx.files.internal("images/bg_exc_nc_to_jc.png"));
        } catch (Exception e) {
            bgNcToJc = fallbackTex;
        }

        try {
            btnEscTex = new Texture(Gdx.files.internal("images/btn_esc_exc.png"));
        } catch (Exception e) {
            btnEscTex = fallbackTex;
        }

        try {
            btnMinTex = new Texture(Gdx.files.internal("images/btn_min_exc.png"));
        } catch (Exception e) {
            btnMinTex = fallbackTex;
        }

        try {
            btnPlusTex = new Texture(Gdx.files.internal("images/btn_plus_exc.png"));
        } catch (Exception e) {
            btnPlusTex = fallbackTex;
        }

        try {
            btnConvertTex = new Texture(Gdx.files.internal("images/btn_convert.png"));
        } catch (Exception e) {
            btnConvertTex = fallbackTex;
        }

        try {
            btnM5Tex = new Texture(Gdx.files.internal("images/btn_-5.png"));
        } catch (Exception e) {
            btnM5Tex = fallbackTex;
        }

        try {
            btnM10Tex = new Texture(Gdx.files.internal("images/btn_-10.png"));
        } catch (Exception e) {
            btnM10Tex = fallbackTex;
        }

        try {
            btnM50Tex = new Texture(Gdx.files.internal("images/btn_-50.png"));
        } catch (Exception e) {
            btnM50Tex = fallbackTex;
        }

        try {
            btnMaxTex = new Texture(Gdx.files.internal("images/btn_max.png"));
        } catch (Exception e) {
            btnMaxTex = fallbackTex;
        }

        try {
            btnJcToNcOn = new Texture(Gdx.files.internal("images/btn_jc_to_nc_on.png"));
        } catch (Exception e) {
            btnJcToNcOn = fallbackTex;
        }

        try {
            btnJcToNcOff = new Texture(Gdx.files.internal("images/btn_jc_to_nc_off.png"));
        } catch (Exception e) {
            btnJcToNcOff = fallbackTex;
        }

        try {
            btnNcToJcOn = new Texture(Gdx.files.internal("images/btn_nc_to_jc_on.png"));
        } catch (Exception e) {
            btnNcToJcOn = fallbackTex;
        }

        try {
            btnNcToJcOff = new Texture(Gdx.files.internal("images/btn_nc_to_jc_off.png"));
        } catch (Exception e) {
            btnNcToJcOff = fallbackTex;
        }
    }

    private Texture mkTex(Color c) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(c);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private void buildFonts() {
        try {
            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/cyber.otf"));
            FreeTypeFontParameter parameter = new FreeTypeFontParameter();

            // Balance Font (Size 26)
            parameter.size = 26;
            parameter.color = Color.WHITE;
            parameter.borderWidth = 1f;
            parameter.borderColor = Color.BLACK;
            fntBal = generator.generateFont(parameter);

            // Amount Font (Size 42)
            parameter.size = 42;
            parameter.borderWidth = 1.5f;
            fntAmount = generator.generateFont(parameter);

            // Label / Subtitle Font (Size 18)
            parameter.size = 18;
            parameter.borderWidth = 1f;
            fntLabels = generator.generateFont(parameter);

            // Large Preview Font (Size 34)
            parameter.size = 34;
            parameter.borderWidth = 1.2f;
            fntPreview = generator.generateFont(parameter);

            generator.dispose();
        } catch (Exception e) {
            fntBal = new BitmapFont();
            fntAmount = new BitmapFont();
            fntLabels = new BitmapFont();
            fntPreview = new BitmapFont();
            fntBal.getData().setScale(1.3f);
            fntAmount.getData().setScale(2.4f);
            fntLabels.getData().setScale(0.95f);
            fntPreview.getData().setScale(1.8f);
        }
    }

    private void buildUI() {
        float sw = stage.getWidth();
        float sh = stage.getHeight();
        float popW = POPUP_WIDTH;
        float popH = POPUP_HEIGHT;
        float popX = (sw - popW) / 2f;
        float popY = (sh - popH) / 2f;

        // ---- DIM OVERLAY (absorbs clicks outside popup) ----
        Image dimBg = new Image(dimTex);
        dimBg.setSize(sw, sh);
        dimBg.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent e, float x, float y, int ptr, int btn) {
                return true;
            }
        });
        rootGroup.addActor(dimBg);

        // ---- PANEL GROUP ----
        panel = new Group();
        panel.setSize(popW, popH);
        panel.setPosition(popX, popY);
        rootGroup.addActor(panel);

        // Background Image
        bgImage = new Image(bgJcToNc);
        bgImage.setBounds(0, 0, popW, popH);
        panel.addActor(bgImage);

        // Close Button
        btnClose = new Image(btnEscTex);
        btnClose.setBounds(CLOSE_X, CLOSE_Y, CLOSE_W, CLOSE_H);
        makeImageButton(btnClose, this::dismiss);
        panel.addActor(btnClose);

        // Balance Overlay Labels
        leftBalLabel = new Label("Memuat...", new Label.LabelStyle(fntBal, Color.WHITE));
        leftBalLabel.setBounds(LEFT_BAL_X, LEFT_BAL_Y, LEFT_BAL_W, LEFT_BAL_H);
        leftBalLabel.setAlignment(Align.left);
        panel.addActor(leftBalLabel);

        rightBalLabel = new Label("Memuat...", new Label.LabelStyle(fntBal, Color.WHITE));
        rightBalLabel.setBounds(RIGHT_BAL_X, RIGHT_BAL_Y, RIGHT_BAL_W, RIGHT_BAL_H);
        rightBalLabel.setAlignment(Align.left);
        panel.addActor(rightBalLabel);

        // Tabs
        tabLeft = new Image(btnJcToNcOn);
        tabLeft.setBounds(TAB_LEFT_X, TAB_LEFT_Y, TAB_LEFT_W, TAB_LEFT_H);
        makeImageButton(tabLeft, () -> {
            if (!isJcToNc) {
                isJcToNc = true;
                amount = 1;
                bgImage.setDrawable(new TextureRegionDrawable(bgJcToNc));
                updateTabs();
                updateBalances();
                updatePreview();
            }
        });
        panel.addActor(tabLeft);

        tabRight = new Image(btnNcToJcOff);
        tabRight.setBounds(TAB_RIGHT_X, TAB_RIGHT_Y, TAB_RIGHT_W, TAB_RIGHT_H);
        makeImageButton(tabRight, () -> {
            if (isJcToNc) {
                isJcToNc = false;
                amount = 1;
                bgImage.setDrawable(new TextureRegionDrawable(bgNcToJc));
                updateTabs();
                updateBalances();
                updatePreview();
            }
        });
        panel.addActor(tabRight);

        // Amount Selector Control
        btnMinus = new Image(btnMinTex);
        btnMinus.setBounds(BTN_MINUS_X, BTN_MINUS_Y, BTN_MINUS_W, BTN_MINUS_H);
        makeImageButton(btnMinus, () -> {
            if (amount > 1) {
                amount--;
                updatePreview();
            }
        });
        panel.addActor(btnMinus);

        amountLabel = new Label("1", new Label.LabelStyle(fntAmount, Color.WHITE));
        amountLabel.setBounds(AMOUNT_LABEL_X, AMOUNT_LABEL_Y, AMOUNT_LABEL_W, AMOUNT_LABEL_H);
        amountLabel.setAlignment(Align.center);
        panel.addActor(amountLabel);

        btnPlus = new Image(btnPlusTex);
        btnPlus.setBounds(BTN_PLUS_X, BTN_PLUS_Y, BTN_PLUS_W, BTN_PLUS_H);
        makeImageButton(btnPlus, () -> {
            amount++;
            clampAmount();
            updatePreview();
        });
        panel.addActor(btnPlus);

        // Quick adjust buttons (TAMBAH nilai konversi)
        btnM5 = new Image(btnM5Tex);
        btnM5.setBounds(QUICK_M5_X, QUICK_Y, QUICK_W, QUICK_H);
        makeImageButton(btnM5, () -> {
            amount += 5;
            clampAmount();
            updatePreview();
        });
        panel.addActor(btnM5);

        btnM10 = new Image(btnM10Tex);
        btnM10.setBounds(QUICK_M10_X, QUICK_Y, QUICK_W, QUICK_H);
        makeImageButton(btnM10, () -> {
            amount += 10;
            clampAmount();
            updatePreview();
        });
        panel.addActor(btnM10);

        btnM50 = new Image(btnM50Tex);
        btnM50.setBounds(QUICK_M50_X, QUICK_Y, QUICK_W, QUICK_H);
        makeImageButton(btnM50, () -> {
            amount += 50;
            clampAmount();
            updatePreview();
        });
        panel.addActor(btnM50);

        btnMax = new Image(btnMaxTex);
        btnMax.setBounds(QUICK_MAX_X, QUICK_Y, QUICK_W, QUICK_H);
        makeImageButton(btnMax, () -> {
            amount = calcMaxAmount();
            updatePreview();
        });
        panel.addActor(btnMax);

        // Preview Section
        previewLabel = new Label("", new Label.LabelStyle(fntPreview, Color.WHITE));
        previewLabel.setBounds(PREVIEW_LABEL_X, PREVIEW_LABEL_Y, PREVIEW_LABEL_W, PREVIEW_LABEL_H);
        previewLabel.setAlignment(Align.center);
        panel.addActor(previewLabel);

        // Convert Button
        btnConvert = new Image(btnConvertTex);
        btnConvert.setBounds(BTN_CONVERT_X, BTN_CONVERT_Y, BTN_CONVERT_W, BTN_CONVERT_H);
        makeImageButton(btnConvert, this::performConvert);
        panel.addActor(btnConvert);

        // Status Label
        statusLabel = new Label("", new Label.LabelStyle(fntLabels, Color.YELLOW));
        statusLabel.setBounds(STATUS_LABEL_X, STATUS_LABEL_Y, STATUS_LABEL_W, STATUS_LABEL_H);
        statusLabel.setAlignment(Align.center);
        statusLabel.setWrap(true);
        panel.addActor(statusLabel);

        updateTabs();
        updateBalances();
        updatePreview();
    }

    private void makeImageButton(final Image img, final Runnable onClick) {
        img.setOrigin(Align.center);
        img.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                super.enter(event, x, y, pointer, fromActor);
                if (pointer == -1) {
                    img.setColor(0.88f, 0.88f, 1f, 1f);
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                super.exit(event, x, y, pointer, toActor);
                if (pointer == -1) {
                    img.setColor(Color.WHITE);
                }
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                img.setScale(0.95f);
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                img.setScale(1.0f);
                super.touchUp(event, x, y, pointer, button);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                AudioManager.getInstance().playClick();
                if (onClick != null) {
                    onClick.run();
                }
            }
        });
    }

    private void updateTabs() {
        if (isJcToNc) {
            tabLeft.setDrawable(new TextureRegionDrawable(btnJcToNcOn));
            tabLeft.setTouchable(Touchable.disabled);
            tabRight.setDrawable(new TextureRegionDrawable(btnNcToJcOff));
            tabRight.setTouchable(Touchable.enabled);
        } else {
            tabLeft.setDrawable(new TextureRegionDrawable(btnJcToNcOff));
            tabLeft.setTouchable(Touchable.enabled);
            tabRight.setDrawable(new TextureRegionDrawable(btnNcToJcOn));
            tabRight.setTouchable(Touchable.disabled);
        }
    }

    private void updateBalances() {
        if (jigsawBalance < 0) {
            leftBalLabel.setText("-");
            leftBalLabel.setColor(Color.LIGHT_GRAY);
        } else {
            leftBalLabel.setText(String.valueOf(jigsawBalance));
            leftBalLabel.setColor(new Color(1.0f, 0.82f, 0.0f, 1f));
        }
        rightBalLabel.setText(String.valueOf(netCoinBalance));
        rightBalLabel.setColor(new Color(0.2f, 0.9f, 0.4f, 1f));
    }

    private void loadJigsawBalance() {
        String userId = SessionManager.getUserId();
        if (userId == null) {
            setStatus(Color.RED, "Login dulu untuk melihat saldo!");
            return;
        }
        JigsawCoinManager.getBalance(userId, new JigsawCoinManager.BalanceCallback() {
            @Override
            public void onSuccess(int balance) {
                jigsawBalance = balance;
                updateBalances();
                updatePreview();
            }

            @Override
            public void onFailed(String err) {
                statusLabel.setText("Gagal memuat saldo JC: " + err);
                statusLabel.setColor(Color.RED);
            }
        });
    }

    private void updatePreview() {
        amountLabel.setText(String.valueOf(amount));
        if (isJcToNc) {
            int receive = amount * JC_TO_NC_RATE;
            previewLabel.setText(String.valueOf(receive));
            previewLabel.setColor(new Color(0.2f, 0.9f, 0.4f, 1f));
        } else {
            previewLabel.setText(String.valueOf(amount));
            previewLabel.setColor(new Color(1.0f, 0.82f, 0.0f, 1f));
        }
    }

    private int calcMaxAmount() {
        if (isJcToNc) {
            return jigsawBalance > 0 ? jigsawBalance : 1;
        } else {
            int max = netCoinBalance / NC_TO_JC_RATE;
            return Math.max(1, max);
        }
    }

    private void clampAmount() {
        int max = calcMaxAmount();
        if (amount > max)
            amount = max;
        if (amount < 1)
            amount = 1;
    }

    private void performConvert() {
        if (isBusy)
            return;
        String userId = SessionManager.getUserId();
        if (userId == null) {
            setStatus(Color.RED, "Harus login untuk melakukan konversi!");
            return;
        }

        if (isJcToNc) {
            convertJcToNc(userId);
        } else {
            convertNcToJc(userId);
        }
    }

    private void convertJcToNc(String userId) {
        if (jigsawBalance < amount) {
            setStatus(Color.RED, "Jigsaw Coin tidak cukup! Punya: " + jigsawBalance + " JC, butuh: " + amount + " JC");
            return;
        }
        final int jcSpend = amount;
        final int ncReceive = jcSpend * JC_TO_NC_RATE;

        setBusy(true);
        setStatus(Color.YELLOW, "Memproses: " + jcSpend + " JC → " + ncReceive + " NetCoin...");

        String refId = "exchange_jc2nc_" + System.currentTimeMillis();
        JigsawCoinManager.deductCoins(userId, jcSpend, refId, new JigsawCoinManager.TransactionCallback() {
            @Override
            public void onSuccess(int newJcBal) {
                InGameCurrencyManager.addCoins(ncReceive);
                ProfileSyncManager.syncProfileToBackend();
                jigsawBalance = newJcBal;
                netCoinBalance = InGameCurrencyManager.getBalance();
                updateBalances();
                amount = 1;
                updatePreview();
                setStatus(new Color(0.2f, 0.9f, 0.4f, 1f),
                        "✔  Berhasil! Kamu mendapat +" + ncReceive + " NetCoin.");
                flashLabel(rightBalLabel);
                setBusy(false);
            }

            @Override
            public void onFailed(String err) {
                setStatus(Color.RED, "✘  Gagal: " + err);
                setBusy(false);
            }
        });
    }

    private void convertNcToJc(String userId) {
        final int jcReceive = amount;
        final int ncCost = jcReceive * NC_TO_JC_RATE;

        if (netCoinBalance < ncCost) {
            setStatus(Color.RED,
                    "NetCoin tidak cukup! Punya: " + netCoinBalance + " | Butuh: " + ncCost);
            return;
        }

        if (!InGameCurrencyManager.spendCoins(ncCost)) {
            setStatus(Color.RED, "NetCoin tidak cukup!");
            return;
        }
        netCoinBalance = InGameCurrencyManager.getBalance();
        updateBalances();

        setBusy(true);
        setStatus(Color.YELLOW, "Memproses: " + ncCost + " NetCoin → " + jcReceive + " JC...");

        String refId = "exchange_nc2jc_" + System.currentTimeMillis();
        JigsawCoinManager.addCoins(userId, jcReceive, refId, new JigsawCoinManager.TransactionCallback() {
            @Override
            public void onSuccess(int newJcBal) {
                jigsawBalance = newJcBal;
                updateBalances();
                amount = 1;
                updatePreview();
                setStatus(new Color(1.0f, 0.82f, 0.0f, 1f),
                        "✔  Berhasil! Kamu mendapat +" + jcReceive + " JC.");
                flashLabel(leftBalLabel);
                ProfileSyncManager.syncProfileToBackend();
                setBusy(false);
            }

            @Override
            public void onFailed(String err) {
                InGameCurrencyManager.addCoins(ncCost);
                netCoinBalance = InGameCurrencyManager.getBalance();
                updateBalances();
                setStatus(Color.RED, "✘  Gagal (NetCoin dikembalikan): " + err);
                setBusy(false);
            }
        });
    }

    private void setBusy(boolean busy) {
        isBusy = busy;
        btnConvert.setTouchable(busy ? Touchable.disabled : Touchable.enabled);
        btnMinus.setTouchable(busy ? Touchable.disabled : Touchable.enabled);
        btnPlus.setTouchable(busy ? Touchable.disabled : Touchable.enabled);
        btnConvert.setColor(busy ? Color.GRAY : Color.WHITE);
    }

    private void setStatus(Color color, String message) {
        statusLabel.setColor(color);
        statusLabel.setText(message);
    }

    private void flashLabel(Label lbl) {
        lbl.clearActions();
        lbl.addAction(Actions.sequence(
                Actions.color(Color.WHITE, 0.08f),
                Actions.color(lbl.getColor(), 0.4f)));
    }
}
