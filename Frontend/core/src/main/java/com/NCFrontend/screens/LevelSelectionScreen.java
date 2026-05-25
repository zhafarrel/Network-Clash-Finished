package com.NCFrontend.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.NCFrontend.managers.GachaPopup;
import com.NCFrontend.managers.SessionManager;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class LevelSelectionScreen extends ScreenAdapter {
    private Game game;
    private Stage stage;
    private String faction;

    private Texture bgTex;
    private Texture[] nodeTextures = new Texture[5];
    private Texture abortTex;
    private Texture compileTex;
    private Texture tooltipTex;
    private Texture gachaBtnTex; // Texture tombol gacha (programatik)

    private Image[] nodeImages = new Image[5];
    private int selectedLevelId = 1;

    // Panel Informasi Efek Spesial
    private Table tooltipBox;
    private Label tooltipLabel;

    public LevelSelectionScreen(Game game, String faction) {
        this.game = game;
        this.faction = faction;
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        initTextures();
        initUI();
    }

    private void initTextures() {
        // --- MEMBUAT TEKSTUR CADANGAN (KOTAK ABU-ABU) JIKA GAMBAR GAGAL DIMUAT ---
        Pixmap fallbackPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fallbackPix.setColor(Color.DARK_GRAY);
        fallbackPix.fill();
        Texture fallbackTex = new Texture(fallbackPix);
        fallbackPix.dispose();

        // Load textures based on the selected faction
        boolean isSysadmin = faction.equals("Sysadmin");

        // 1. Load Background
        try {
            bgTex = new Texture(Gdx.files
                    .internal("images/" + (isSysadmin ? "sys_levelselection_bg.png" : "omega_levelselection_bg.png")));
        } catch (Exception e) {
            Gdx.app.error("LevelSelection", "Gagal memuat background texture");
            bgTex = fallbackTex;
        }

        // 2. Load Abort Button
        try {
            abortTex = new Texture(Gdx.files
                    .internal("images/" + (isSysadmin ? "btn_sys_abort_mission.png" : "btn_omg_abort_mission.png")));
        } catch (Exception e) {
            Gdx.app.error("LevelSelection", "Gagal memuat abort button texture");
            abortTex = fallbackTex;
        }

        // 3. Load Compile Button
        try {
            compileTex = new Texture(Gdx.files
                    .internal("images/" + (isSysadmin ? "btn_sys_compile_deck.png" : "btn_omg_compile_deck.png")));
        } catch (Exception e) {
            Gdx.app.error("LevelSelection", "Gagal memuat compile button texture");
            compileTex = fallbackTex;
        }

        // 4. Load 5 Node Buttons
        for (int i = 0; i < 5; i++) {
            String nodePrefix = isSysadmin ? "btn_sys_" : "btn_omg_";
            String nodeFileName = "images/" + nodePrefix + "lvl_node" + (i + 1) + ".png";
            try {
                nodeTextures[i] = new Texture(Gdx.files.internal(nodeFileName));
            } catch (Exception e) {
                Gdx.app.error("LevelSelection", "Gagal memuat node texture: " + nodeFileName);
                nodeTextures[i] = fallbackTex;
            }
        }

        // --- TEKSTUR TOOLTIP (Kotak panel info) ---
        // Kamu bisa menyesuaikan warna ini agar sesuai dengan OMEGA nanti, tapi untuk
        // sekarang aku biarkan begini.
        Pixmap tooltipPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        tooltipPix.setColor(new Color(0f, 0f, 0f, 0.90f));
        tooltipPix.fill();
        tooltipTex = new Texture(tooltipPix);
        tooltipPix.dispose();

        // --- TEKSTUR TOMBOL GACHA ---
        String gachaPrefix = isSysadmin ? "btn_sys_" : "btn_omg_";
        String gachaFileName = "images/" + gachaPrefix + "gacha.png";
        try {
            gachaBtnTex = new Texture(Gdx.files.internal(gachaFileName));
        } catch (Exception e) {
            Gdx.app.error("LevelSelection", "Gagal memuat gacha button texture: " + gachaFileName);
            Pixmap gachaPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            gachaPix.setColor(new Color(0.42f, 0.05f, 0.72f, 1f));
            gachaPix.fill();
            gachaBtnTex = new Texture(gachaPix);
            gachaPix.dispose();
        }
    }

    private void initUI() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        Image bgImage = new Image(bgTex);
        bgImage.setSize(screenW, screenH);
        bgImage.getColor().a = 0f;
        bgImage.addAction(Actions.fadeIn(0.5f));
        stage.addActor(bgImage);

        // ==========================================================
        // SETUP PANEL INFORMASI
        // ==========================================================
        BitmapFont tooltipFont = new BitmapFont();
        tooltipFont.getData().setScale(1.1f);
        Label.LabelStyle tooltipStyle = new Label.LabelStyle(tooltipFont, Color.GOLD);
        tooltipLabel = new Label("", tooltipStyle);
        tooltipLabel.setWrap(true);

        tooltipBox = new Table();
        tooltipBox.setBackground(new TextureRegionDrawable(tooltipTex));
        tooltipBox.add(tooltipLabel).width(350).pad(15).padLeft(20).padRight(20);
        tooltipBox.pack();
        tooltipBox.setVisible(false);
        stage.addActor(tooltipBox);

        // --- BACA SAVE DATA ---
        Preferences prefs = Gdx.app.getPreferences("NetworkClashSaveData");
        String userId = SessionManager.getUserId();
        String maxLevelKey = "max_level_" + faction.toLowerCase() + (userId != null ? "_" + userId : "");
        int maxUnlockedLevel = prefs.getInteger(maxLevelKey, 1);

        selectedLevelId = maxUnlockedLevel;

        // Tampilkan info untuk level yang pertama kali terpilih (jika ada)
        showTooltipFor(selectedLevelId);

        Table roadmapTable = new Table();
        roadmapTable.setFillParent(true);

        for (int i = 0; i < 5; i++) {
            final int levelId = i + 1;
            final boolean isLocked = (levelId > maxUnlockedLevel);

            final Group nodeGroup = new Group();
            if (faction.equals("Sysadmin")) {
                nodeGroup.setSize(850, 175);
            } else {
                nodeGroup.setSize(800, 150);
            }
            nodeGroup.setOrigin(Align.center);

            final Image nodeImg = new Image(nodeTextures[i]);
            nodeImg.setSize(nodeGroup.getWidth(), nodeGroup.getHeight());
            nodeImages[i] = nodeImg;
            nodeGroup.addActor(nodeImg);

            String statusText;
            Color statusColor;
            if (levelId < maxUnlockedLevel) {
                statusText = "COMPLETED";
                statusColor = Color.GREEN;
            } else if (levelId == maxUnlockedLevel) {
                String level5Key = "level_5_completed_" + faction.toLowerCase() + (userId != null ? "_" + userId : "");
                boolean isLevel5Completed = (levelId == 5)
                        && prefs.getBoolean(level5Key, false);
                if (isLevel5Completed) {
                    statusText = "COMPLETED";
                    statusColor = Color.GREEN;
                } else {
                    statusText = "OPEN";
                    statusColor = Color.YELLOW;
                }
            } else {
                statusText = "LOCKED";
                statusColor = Color.RED;
            }
            BitmapFont font = new BitmapFont();
            font.getData().setScale(1.5f);
            Label statusLabel = new Label(statusText, new Label.LabelStyle(font, statusColor));

            if (faction.equals("Sysadmin")) {
                // POSISI TEKS UNTUK SYSADMIN
                // Ubah angka di bawah ini untuk mengatur posisi teks
                statusLabel.setPosition(340f, 67f);
            } else {
                // POSISI TEKS UNTUK OMEGA
                // Ubah angka di bawah ini untuk mengatur posisi teks
                statusLabel.setPosition(230f, 60f);
            }

            nodeGroup.addActor(statusLabel);

            if (isLocked) {
                nodeImg.setColor(Color.DARK_GRAY);
                statusLabel.getColor().a = 0.5f; // redupkan label jika locked
            } else if (levelId == selectedLevelId) {
                nodeImg.setColor(Color.WHITE);
            } else {
                nodeImg.setColor(Color.GRAY);
            }

            nodeGroup.getColor().a = 0f;
            nodeGroup.addAction(Actions.sequence(
                    Actions.delay(0.2f + (i * 0.15f)),
                    Actions.parallel(
                            Actions.fadeIn(0.4f),
                            Actions.moveBy(0, -10f, 0.4f, Interpolation.fade))));

            nodeGroup.addListener(new ClickListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (!isLocked) {
                        nodeGroup.addAction(Actions.scaleTo(0.95f, 0.95f, 0.05f));
                        return true;
                    }
                    return false;
                }

                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    if (!isLocked) {
                        nodeGroup.addAction(Actions.sequence(
                                Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                                Actions.run(() -> {
                                    selectedLevelId = levelId;
                                    updateNodeVisuals();
                                    showTooltipFor(selectedLevelId); // Tetapkan infonya permanen
                                })));
                    }
                    super.touchUp(event, x, y, pointer, button);
                }
            });

            // Sesuaikan width & height dengan ukuran PNG aslimu
            if (faction.equals("Sysadmin")) {
                // Ukuran & Jarak khusus SYSADMIN
                roadmapTable.add(nodeGroup).width(850).height(175).padBottom(15).row();
            } else {
                // Ukuran & Jarak khusus OMEGA (Silakan ganti angka-angka ini!)
                roadmapTable.add(nodeGroup).width(800).height(150).padBottom(20).row();
            }
        }
        stage.addActor(roadmapTable);

        // 3. TOMBOL BAWAH KIRI (ABORT MISSION)
        final Image btnAbort = new Image(abortTex);
        btnAbort.setOrigin(Align.center);

        if (faction.equals("Sysadmin")) {
            btnAbort.setPosition(40, 30);
        } else {
            // Posisi dan Ukuran OMEGA
            btnAbort.setSize(365, 75);
            btnAbort.setPosition(70, 20);
        }

        setupBottomButtonAnimation(btnAbort, () -> game.setScreen(new FactionSelectScreen(game)));
        stage.addActor(btnAbort);

        // 4. TOMBOL BAWAH KANAN (COMPILE DECK)
        final Image btnCompile = new Image(compileTex);
        btnCompile.setOrigin(Align.center);

        if (faction.equals("Sysadmin")) {
            // Posisi dan Ukuran SYSADMIN
            // btnCompile.setSize(300, 60);
            btnCompile.setPosition(screenW - 350 - 40, 30);
        } else {
            // Posisi dan Ukuran OMEGA
            btnCompile.setSize(365, 75);
            btnCompile.setPosition(screenW - 390 - 50, 20);
        }

        setupBottomButtonAnimation(btnCompile, () -> {
            game.setScreen(new DeckBuilderScreen(game, faction, selectedLevelId));
        });
        stage.addActor(btnCompile);

        // 5. TOMBOL TENGAH BAWAH (GACHA)
        final Image btnGacha = new Image(gachaBtnTex);
        btnGacha.setOrigin(Align.center);

        float gachaW;
        float gachaH;
        float gachaY;
        if (faction.equals("Sysadmin")) {
            gachaW = 280f;
            gachaH = 80f;
            gachaY = 20f;
        } else {
            gachaW = 280f;
            gachaH = 80f;
            gachaY = 20f;
        }
        btnGacha.setSize(gachaW, gachaH);
        btnGacha.setPosition((screenW - gachaW) / 2f, gachaY);

        setupBottomButtonAnimation(btnGacha, () -> {
            GachaPopup popup = new GachaPopup(stage, faction);
            popup.showCentered();
        });

        stage.addActor(btnGacha);
    }

    private void showTooltipFor(int id) {
        String effectText = getSpecialEffectText(id);

        if (!effectText.isEmpty()) {
            tooltipLabel.setText(effectText);
            tooltipBox.pack();
            tooltipBox.setPosition(Gdx.graphics.getWidth() - tooltipBox.getWidth() - 35,
                    Gdx.graphics.getHeight() - tooltipBox.getHeight() - 35);

            if (!tooltipBox.isVisible() || tooltipBox.getColor().a == 0f) {
                tooltipBox.getColor().a = 0f;
                tooltipBox.setVisible(true);
                tooltipBox.addAction(Actions.fadeIn(0.2f));
            }
        } else {
            if (tooltipBox.isVisible() && tooltipBox.getActions().size == 0) {
                tooltipBox.addAction(Actions.sequence(
                        Actions.fadeOut(0.15f),
                        Actions.visible(false)));
            }
        }
    }

    private void updateNodeVisuals() {
        for (int i = 0; i < 5; i++) {
            if (nodeImages[i] != null) {
                if (i + 1 == selectedLevelId) {
                    nodeImages[i].addAction(Actions.color(Color.WHITE, 0.2f));
                } else {
                    nodeImages[i].addAction(Actions.color(Color.GRAY, 0.2f));
                }
            }
        }
    }

    private void setupBottomButtonAnimation(final Image button, final Runnable onClickAction) {
        button.setScale(0f);
        button.addAction(Actions.sequence(
                Actions.delay(0.8f),
                Actions.scaleTo(1f, 1f, 0.4f, Interpolation.elasticOut)));

        button.addListener(new ClickListener() {
            // Animasi hover untuk tombol bawah (Abort/Compile) tetap dipertahankan
            // agar pemain tahu tombol tersebut bisa ditekan.
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer != -1)
                    return;
                button.addAction(Actions.scaleTo(1.05f, 1.05f, 0.1f));
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer != -1)
                    return;
                button.addAction(Actions.scaleTo(1.0f, 1.0f, 0.1f));
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int buttonId) {
                button.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                return true;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int buttonId) {
                button.addAction(Actions.sequence(
                        Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                        Actions.run(onClickAction)));
                super.touchUp(event, x, y, pointer, buttonId);
            }
        });
    }

    private String getSpecialEffectText(int levelId) {
        boolean isSysadmin = faction.equals("Sysadmin");
        switch (levelId) {
            case 3:
                if (isSysadmin) {
                    return "[!] EFEK SPESIAL: DATA LEAK [!]\n\n" +
                            "Jalur DMZ OFFLINE (maintenance).\n\n" +
                            "Jika jalur Dark Node tidak terjaga di akhir giliran, Sysadmin terkena -2 HP!";
                } else {
                    return "[!] EFEK SPESIAL: SHADOW PROTOCOL [!]\n\n" +
                            "Localhost TERKUNCI.\n\n" +
                            "Kartu OMEGA PERTAMA di jalur Dark Node mendapat STEALTH 1 giliran!";
                }
            case 4:
                if (isSysadmin) {
                    return "[!] EFEK SPESIAL: DMZ HAZARD [!]\n\n" +
                            "Semua kartu di jalur DMZ kehilangan -1 HP setiap akhir giliran!";
                } else {
                    return "[!] EFEK SPESIAL: THE HONEYPOT [!]\n\n" +
                            "Sysadmin mengunci 1 jalur acak. Kartu OMEGA di jalur itu terkena STUN saat turun!";
                }
            case 5:
                if (isSysadmin) {
                    return "[!] EFEK SPESIAL: FORK BOMB PROTOCOL [!]\n\n" +
                            "Setiap giliran ke-6, O.M.E.G.A menghancurkan SEMUA kartu di 1 jalur acak!";
                } else {
                    return "[!] EFEK SPESIAL: SYSTEM LOCKDOWN [!]\n\n" +
                            "Setiap giliran ke-5, The Warden membekukan 1 jalur acak. Kartu disana tak bisa menyerang!";
                }
            default:
                return "";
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
        if (bgTex != null)
            bgTex.dispose();
        if (abortTex != null)
            abortTex.dispose();
        if (compileTex != null)
            compileTex.dispose();
        if (tooltipTex != null)
            tooltipTex.dispose();
        if (gachaBtnTex != null)
            gachaBtnTex.dispose();
        for (Texture tex : nodeTextures) {
            if (tex != null)
                tex.dispose();
        }
    }
}
