package com.NCFrontend.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.NCFrontend.managers.AudioManager;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.Touchable;

public class FactionSelectScreen extends ScreenAdapter {
    private Game game;
    private Stage stage;

    private Texture leftTex;
    private Texture rightTex;
    private Texture titleTex;
    private Texture backTex;

    private final Color COLOR_IDLE = new Color(0.5f, 0.5f, 0.5f, 1f);
    private final Color COLOR_HOVER = new Color(1f, 1f, 1f, 1f);
    private final Color COLOR_DIMMED = new Color(0.2f, 0.2f, 0.2f, 1f);

    // --- SISTEM PENGUNCI ---
    // false = Pemain belum bisa klik/hover karena animasi judul masih berjalan
    private boolean canSelectFaction = false;

    public FactionSelectScreen(Game game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());

        initTextures();
        initUI();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    private void initTextures() {
        try { leftTex = new Texture(Gdx.files.internal("images/faction_left.png")); }
        catch (Exception e) { Gdx.app.error("FactionScreen", "Gambar kiri tidak ditemukan!"); }

        try { rightTex = new Texture(Gdx.files.internal("images/faction_right.png")); }
        catch (Exception e) { Gdx.app.error("FactionScreen", "Gambar kanan tidak ditemukan!"); }

        try { titleTex = new Texture(Gdx.files.internal("images/title_select_faction.png")); }
        catch (Exception e) { Gdx.app.error("FactionScreen", "Gambar title tidak ditemukan!"); }

        try { backTex = new Texture(Gdx.files.internal("images/btn_fac_back.png")); }
        catch (Exception e) { Gdx.app.error("FactionScreen", "Gambar tombol back tidak ditemukan!"); }
    }

    private void initUI() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        float halfW = screenW / 2f;

        // ==========================================
        // LAYER 1: BACKGROUND GROUP (GAMBAR FAKSI)
        // ==========================================
        Group bgGroup = new Group();
        bgGroup.setSize(screenW, screenH);
        stage.addActor(bgGroup);

        final Image imgLeft = new Image(leftTex);
        imgLeft.setSize(halfW, screenH);
        imgLeft.setPosition(0, 0);
        imgLeft.setColor(COLOR_IDLE);
        imgLeft.setOrigin(Align.center);

        final Image imgRight = new Image(rightTex);
        imgRight.setSize(halfW, screenH);
        imgRight.setPosition(halfW, 0);
        imgRight.setColor(COLOR_IDLE);
        imgRight.setOrigin(Align.center);

        bgGroup.addActor(imgLeft);
        bgGroup.addActor(imgRight);

        // ==========================================
        // LOGIKA HOVER (SYSADMIN / KIRI)
        // ==========================================
        imgLeft.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                // KUNCI: Jangan merespon jika animasi belum selesai
                if (!canSelectFaction || pointer != -1) return;

                imgLeft.toFront();
                imgLeft.addAction(Actions.parallel(
                    Actions.scaleTo(1.05f, 1.05f, 0.2f, Interpolation.smooth),
                    Actions.color(COLOR_HOVER, 0.2f)
                ));
                imgRight.addAction(Actions.parallel(
                    Actions.scaleTo(0.98f, 0.98f, 0.2f, Interpolation.smooth),
                    Actions.color(COLOR_DIMMED, 0.2f)
                ));
            }
            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (!canSelectFaction || pointer != -1) return;

                imgLeft.addAction(Actions.parallel(
                    Actions.scaleTo(1f, 1f, 0.2f, Interpolation.smooth), Actions.color(COLOR_IDLE, 0.2f)
                ));
                imgRight.addAction(Actions.parallel(
                    Actions.scaleTo(1f, 1f, 0.2f, Interpolation.smooth), Actions.color(COLOR_IDLE, 0.2f)
                ));
            }
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // KUNCI: Jangan bisa diklik jika belum boleh memilih
                if (!canSelectFaction) return;

                Gdx.app.log("Faction", "Memilih Sysadmin!");
                AudioManager.getInstance().playClick();
                AudioManager.getInstance().playGameplayBgm("Sysadmin");
                game.setScreen(new LevelSelectionScreen(game, "Sysadmin"));
            }
        });

        // ==========================================
        // LOGIKA HOVER (O.M.E.G.A / KANAN)
        // ==========================================
        imgRight.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (!canSelectFaction || pointer != -1) return;

                imgRight.toFront();
                imgRight.addAction(Actions.parallel(
                    Actions.scaleTo(1.05f, 1.05f, 0.2f, Interpolation.smooth),
                    Actions.color(COLOR_HOVER, 0.2f)
                ));
                imgLeft.addAction(Actions.parallel(
                    Actions.scaleTo(0.98f, 0.98f, 0.2f, Interpolation.smooth),
                    Actions.color(COLOR_DIMMED, 0.2f)
                ));
            }
            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (!canSelectFaction || pointer != -1) return;

                imgRight.addAction(Actions.parallel(
                    Actions.scaleTo(1f, 1f, 0.2f, Interpolation.smooth), Actions.color(COLOR_IDLE, 0.2f)
                ));
                imgLeft.addAction(Actions.parallel(
                    Actions.scaleTo(1f, 1f, 0.2f, Interpolation.smooth), Actions.color(COLOR_IDLE, 0.2f)
                ));
            }
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!canSelectFaction) return;

                Gdx.app.log("Faction", "Memilih OMEGA!");
                AudioManager.getInstance().playClick();
                AudioManager.getInstance().playGameplayBgm("OMEGA");
                game.setScreen(new LevelSelectionScreen(game, "OMEGA"));
            }
        });

        // ==========================================
        // LAYER 2: UI GROUP (SELALU DI ATAS)
        // ==========================================
        Group uiGroup = new Group();
        uiGroup.setSize(screenW, screenH);
        uiGroup.setTouchable(Touchable.childrenOnly);
        stage.addActor(uiGroup);

        // --- 1. GAMBAR JUDUL SINEMATIK ---
        if (titleTex != null) {
            Image titleImg = new Image(titleTex);
            titleImg.setOrigin(Align.center);

            // 1. Set posisi awal tepat di tengah layar
            float startX = (screenW - titleImg.getWidth()) / 2f;
            float startY = (screenH - titleImg.getHeight()) / 2f;
            titleImg.setPosition(startX, startY);

            // 2. Siapkan target posisi (ke atas) dan target skala (mengecil)
            float targetScale = 0.65f; // Mengecil jadi 65%
            float targetY = screenH - titleImg.getHeight() - 40f; // Jarak 40 pixel dari atas layar

            // 3. Rangkai Koreografi Animasinya
            titleImg.addAction(Actions.sequence(
                Actions.delay(1.2f), // A. Diam di tengah selama 1.2 detik agar bisa dibaca
                Actions.parallel(
                    // B. Bergerak ke atas dan mengecil secara bersamaan (berlangsung selama 1 detik)
                    Actions.moveTo(startX, targetY, 1.0f, Interpolation.pow2Out),
                    Actions.scaleTo(targetScale, targetScale, 1.0f, Interpolation.pow2Out)
                ),
                Actions.run(() -> {
                    // C. Setelah animasi selesai, buka kunci agar pemain bisa memilih faksi!
                    canSelectFaction = true;

                    // Deteksi posisi kursor saat ini untuk langsung memicu efek hover
                    com.badlogic.gdx.math.Vector2 tempCoords = new com.badlogic.gdx.math.Vector2(Gdx.input.getX(), Gdx.input.getY());
                    stage.screenToStageCoordinates(tempCoords);

                    float stageW = stage.getWidth();
                    float stageH = stage.getHeight();

                    // Pastikan kursor berada di dalam area stage game
                    if (tempCoords.x >= 0 && tempCoords.x <= stageW &&
                        tempCoords.y >= 0 && tempCoords.y <= stageH) {
                        if (tempCoords.x < stageW / 2f) {
                            imgLeft.toFront();
                            imgLeft.addAction(Actions.parallel(
                                Actions.scaleTo(1.05f, 1.05f, 0.2f, Interpolation.smooth),
                                Actions.color(COLOR_HOVER, 0.2f)
                            ));
                            imgRight.addAction(Actions.parallel(
                                Actions.scaleTo(0.98f, 0.98f, 0.2f, Interpolation.smooth),
                                Actions.color(COLOR_DIMMED, 0.2f)
                            ));
                        } else {
                            imgRight.toFront();
                            imgRight.addAction(Actions.parallel(
                                Actions.scaleTo(1.05f, 1.05f, 0.2f, Interpolation.smooth),
                                Actions.color(COLOR_HOVER, 0.2f)
                            ));
                            imgLeft.addAction(Actions.parallel(
                                Actions.scaleTo(0.98f, 0.98f, 0.2f, Interpolation.smooth),
                                Actions.color(COLOR_DIMMED, 0.2f)
                            ));
                        }
                    }
                }),
                // D. Mulai efek floating tipis di atas sana selamanya
                Actions.forever(Actions.sequence(
                    Actions.moveBy(0, 5, 1.5f, Interpolation.sine),
                    Actions.moveBy(0, -5, 1.5f, Interpolation.sine)
                ))
            ));

            uiGroup.addActor(titleImg);
        } else {
            // Failsafe jika gambar gagal diload, langsung buka kuncinya agar game tidak macet
            canSelectFaction = true;
        }

        // --- 2. TOMBOL BACK DI KIRI BAWAH ---
        if (backTex != null) {
            final Image btnBack = new Image(backTex);
            btnBack.setOrigin(Align.center);
            btnBack.setPosition(40, 30);

            btnBack.addListener(new ClickListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    if (pointer == -1) btnBack.addAction(Actions.scaleTo(1.05f, 1.05f, 0.1f));
                }
                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    if (pointer == -1) btnBack.addAction(Actions.scaleTo(1.0f, 1.0f, 0.1f));
                }
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int buttonId) {
                    btnBack.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                    return true;
                }
                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int buttonId) {
                    btnBack.addAction(Actions.sequence(
                        Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                        Actions.run(() -> game.setScreen(new MainMenuScreen(game)))
                    ));
                    super.touchUp(event, x, y, pointer, buttonId);
                }
            });
            uiGroup.addActor(btnBack);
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
        if (leftTex != null) leftTex.dispose();
        if (rightTex != null) rightTex.dispose();
        if (titleTex != null) titleTex.dispose();
        if (backTex != null) backTex.dispose();
    }
}
