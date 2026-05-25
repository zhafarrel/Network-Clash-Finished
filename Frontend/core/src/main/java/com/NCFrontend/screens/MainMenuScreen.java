package com.NCFrontend.screens;

import com.NCFrontend.managers.SessionManager;
import com.NCFrontend.managers.AuthPopup;
import com.NCFrontend.managers.AudioManager;
import com.NCFrontend.managers.CurrencyExchangePopup;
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
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.NCFrontend.managers.AudioManager;

public class MainMenuScreen extends ScreenAdapter {
    private Game game;
    private Stage stage;

    // --- TEKSTUR UTAMA ---
    private Texture bgTex;
    private Texture logoTex;
    private Texture playTex;
    private Texture settingsTex;
    private Texture quitTex;

    // --- TEKSTUR AUTHENTIKASI ---
    private Texture authTex;
    private Texture logoutTex;

    // --- TEKSTUR EXCHANGE (programmatic) ---
    private Texture exchangeTex;

    // --- TEKSTUR POPUP SETTINGS ---
    private Texture popupBgTex;
    private Texture popupApplyBtnTex;

    // --- VARIABEL STATE ---
    private int logoClickCount = 0;
    private boolean isSettingsOpen = false;
    private Preferences prefs;

    public MainMenuScreen(Game game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());

        initTextures();
        initUI();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        AudioManager.getInstance().playMenuBgm();
    }

    private void initTextures() {
        Pixmap fallbackPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fallbackPix.setColor(Color.DARK_GRAY);
        fallbackPix.fill();
        Texture fallbackTex = new Texture(fallbackPix);
        fallbackPix.dispose();

        // Load Tekstur Main Menu
        try {
            bgTex = new Texture(Gdx.files.internal("images/mainmenu_bg.png"));
        } catch (Exception e) {
            bgTex = fallbackTex;
        }
        try {
            logoTex = new Texture(Gdx.files.internal("images/logo_network_clash.png"));
        } catch (Exception e) {
            logoTex = fallbackTex;
        }
        try {
            playTex = new Texture(Gdx.files.internal("images/btn_main_play.png"));
        } catch (Exception e) {
            playTex = fallbackTex;
        }
        try {
            settingsTex = new Texture(Gdx.files.internal("images/btn_main_settings.png"));
        } catch (Exception e) {
            settingsTex = fallbackTex;
        }
        try {
            quitTex = new Texture(Gdx.files.internal("images/btn_main_quit.png"));
        } catch (Exception e) {
            quitTex = fallbackTex;
        }

        // Load Tekstur Auth (Fallback akan digunakan jika file belum ada)
        try {
            authTex = new Texture(Gdx.files.internal("images/btn_main_auth.png"));
        } catch (Exception e) {
            authTex = fallbackTex;
        }
        try {
            logoutTex = new Texture(Gdx.files.internal("images/btn_main_logout.png"));
        } catch (Exception e) {
            logoutTex = fallbackTex;
        }

        // Load Tekstur Exchange
        try {
            exchangeTex = new Texture(Gdx.files.internal("images/btn_main_exchange.png"));
        } catch (Exception e) {
            exchangeTex = fallbackTex;
        }

        // Load Tekstur Popup Settings
        try {
            popupBgTex = new Texture(Gdx.files.internal("images/popup_settings_bg.png"));
        } catch (Exception e) {
            popupBgTex = fallbackTex;
            Gdx.app.error("Settings", "Gambar popup_settings_bg.png tidak ditemukan!");
        }

        try {
            popupApplyBtnTex = new Texture(Gdx.files.internal("images/btn_settings_apply.png"));
        } catch (Exception e) {
            popupApplyBtnTex = fallbackTex;
            Gdx.app.error("Settings", "Gambar btn_settings_apply.png tidak ditemukan!");
        }
    }

    private void initUI() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        // 1. Background Animasi Masuk
        Image bgImage = new Image(bgTex);
        bgImage.setSize(screenW, screenH);
        bgImage.getColor().a = 0f;
        bgImage.addAction(Actions.fadeIn(1.5f, Interpolation.fade));
        stage.addActor(bgImage);

        // 2. Tabel Pusat
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        mainTable.setRound(false);
        mainTable.center().padTop(50);

        // 3. Animasi Logo
        final Image logoImg = new Image(logoTex);
        logoImg.setOrigin(Align.center);
        logoImg.getColor().a = 0f;
        logoImg.addAction(Actions.sequence(
                Actions.delay(0.2f),
                Actions.fadeIn(1.5f, Interpolation.fade),
                Actions.run(() -> startIdleHologram(logoImg))));

        logoImg.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (isSettingsOpen)
                    return false;

                logoClickCount++;
                logoImg.clearActions();
                logoImg.setRotation(0f);
                logoImg.getColor().a = 1f;

                boolean isShakeMode = (logoClickCount / 5) % 2 == 0;
                if (isShakeMode) {
                    logoImg.addAction(Actions.sequence(
                            Actions.moveBy(15, 0, 0.03f), Actions.moveBy(-30, 0, 0.03f),
                            Actions.moveBy(30, 0, 0.03f), Actions.moveBy(-15, 0, 0.03f),
                            Actions.moveBy(8, 0, 0.03f), Actions.moveBy(-16, 0, 0.03f), Actions.moveBy(8, 0, 0.03f),
                            Actions.run(() -> startIdleHologram(logoImg))));
                } else {
                    logoImg.addAction(Actions.sequence(
                            Actions.rotateBy(15f, 0.06f, Interpolation.smooth),
                            Actions.rotateBy(-30f, 0.12f, Interpolation.smooth),
                            Actions.rotateBy(30f, 0.12f, Interpolation.smooth),
                            Actions.rotateBy(-15f, 0.06f, Interpolation.smooth),
                            Actions.run(() -> startIdleHologram(logoImg))));
                }
                return true;
            }
        });

        mainTable.add(logoImg).padBottom(80).row();

        // ==========================================================
        // 4. LOGIKA KONDISIONAL TOMBOL MENU (BERDASARKAN LOGIN)
        // ==========================================================
        if (SessionManager.isLoggedIn()) {
            // --- JIKA SUDAH LOGIN ---
            Image btnPlay = new Image(playTex);
            btnPlay.setOrigin(Align.center);
            setupMainButtonAnimation(btnPlay, 0.4f, () -> game.setScreen(new FactionSelectScreen(game)));

            // Tombol EXCHANGE menggunakan gambar PNG
            Image btnExchange = new Image(exchangeTex);
            btnExchange.setOrigin(Align.center);
            setupMainButtonAnimation(btnExchange, 0.5f, () -> new CurrencyExchangePopup(stage).show());

            Image btnSettings = new Image(settingsTex);
            btnSettings.setOrigin(Align.center);
            setupMainButtonAnimation(btnSettings, 0.65f, () -> openSettingsPopup());

            Image btnLogout = new Image(logoutTex);
            btnLogout.setOrigin(Align.center);
            setupMainButtonAnimation(btnLogout, 0.8f, () -> {
                SessionManager.logout();
                game.setScreen(new MainMenuScreen(game));
            });

            Image btnQuit = new Image(quitTex);
            btnQuit.setOrigin(Align.center);
            setupMainButtonAnimation(btnQuit, 0.95f, () -> Gdx.app.exit());

            // Susun tombol mode Login
            mainTable.add(btnPlay).width(350).height(80).padBottom(20).row();
            mainTable.add(btnExchange).width(350).height(80).padBottom(20).row();
            mainTable.add(btnSettings).width(350).height(80).padBottom(20).row();
            mainTable.add(btnLogout).width(350).height(80).padBottom(20).row();
            mainTable.add(btnQuit).width(350).height(80).row();

        } else {
            // --- JIKA BELUM LOGIN ---
            Image btnAuth = new Image(authTex);
            btnAuth.setOrigin(Align.center);
            setupMainButtonAnimation(btnAuth, 0.4f, () -> new AuthPopup(game, stage).showCentered());

            Image btnSettings = new Image(settingsTex);
            btnSettings.setOrigin(Align.center);
            setupMainButtonAnimation(btnSettings, 0.6f, () -> openSettingsPopup());

            Image btnQuit = new Image(quitTex);
            btnQuit.setOrigin(Align.center);
            setupMainButtonAnimation(btnQuit, 0.8f, () -> Gdx.app.exit());

            // Susun tombol mode Guest
            mainTable.add(btnAuth).width(350).height(80).padBottom(20).row();
            mainTable.add(btnSettings).width(350).height(80).padBottom(20).row();
            mainTable.add(btnQuit).width(350).height(80).row();
        }

        stage.addActor(mainTable);
    }

    // ==========================================================
    // LOGIKA PEMBUATAN POPUP SETTINGS
    // ==========================================================
    private void openSettingsPopup() {
        if (isSettingsOpen)
            return;
        isSettingsOpen = true;

        new com.NCFrontend.managers.SettingsPopup(stage, () -> isSettingsOpen = false).show();
    }

    // ==========================================================
    // LOGIKA ANIMASI & INPUT KONTROL
    // ==========================================================
    private void startIdleHologram(Actor logo) {
        logo.clearActions();
        Action floatAnim = Actions.forever(Actions.sequence(
                Actions.moveBy(10, 0, 1.5f, Interpolation.sine),
                Actions.moveBy(-20, 0, 3.0f, Interpolation.sine),
                Actions.moveBy(10, 0, 1.5f, Interpolation.sine)));
        Action flickerAnim = Actions.forever(Actions.sequence(
                Actions.alpha(0.85f, 0.1f), Actions.alpha(1.0f, 0.1f), Actions.delay(2f),
                Actions.alpha(0.9f, 0.05f), Actions.alpha(1.0f, 0.05f), Actions.delay(3f)));
        logo.addAction(Actions.parallel(floatAnim, flickerAnim));
    }

    private void setupMainButtonAnimation(final Image button, float delay, final Runnable onClickAction) {
        button.setScale(0f);
        button.addAction(Actions.sequence(
                Actions.delay(delay),
                Actions.scaleTo(1f, 1f, 0.5f, Interpolation.swingOut)));

        button.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (isSettingsOpen || pointer != -1)
                    return;
                button.addAction(Actions.scaleTo(1.15f, 1.15f, 0.15f, Interpolation.smooth));
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer != -1)
                    return;
                button.addAction(Actions.scaleTo(1.0f, 1.0f, 0.15f, Interpolation.smooth));
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int buttonId) {
                if (isSettingsOpen)
                    return false;
                button.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                AudioManager.getInstance().playClick();
                return true;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int buttonId) {
                if (isSettingsOpen)
                    return;
                button.addAction(Actions.sequence(
                        Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                        Actions.run(onClickAction)));
                super.touchUp(event, x, y, pointer, buttonId);
            }
        });
    }

    /**
     * Versi setupMainButtonAnimation untuk Stack (dipakai tombol EXCHANGE).
     * Stack tidak meng-extend Image, jadi perlu listener terpisah.
     */
    private void setupStackButtonAnimation(final Stack stack, float delay, final Runnable onClickAction) {
        stack.setScale(0f);
        stack.addAction(Actions.sequence(
                Actions.delay(delay),
                Actions.scaleTo(1f, 1f, 0.5f, Interpolation.swingOut)));

        stack.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (isSettingsOpen || pointer != -1)
                    return;
                stack.addAction(Actions.scaleTo(1.15f, 1.15f, 0.15f, Interpolation.smooth));
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer != -1)
                    return;
                stack.addAction(Actions.scaleTo(1.0f, 1.0f, 0.15f, Interpolation.smooth));
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int buttonId) {
                if (isSettingsOpen)
                    return false;
                stack.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                AudioManager.getInstance().playClick();
                return true;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int buttonId) {
                if (isSettingsOpen)
                    return;
                stack.addAction(Actions.sequence(
                        Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                        Actions.run(onClickAction)));
                super.touchUp(event, x, y, pointer, buttonId);
            }
        });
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
        if (logoTex != null)
            logoTex.dispose();
        if (playTex != null)
            playTex.dispose();
        if (settingsTex != null)
            settingsTex.dispose();
        if (quitTex != null)
            quitTex.dispose();
        if (authTex != null)
            authTex.dispose();
        if (logoutTex != null)
            logoutTex.dispose();
        if (exchangeTex != null)
            exchangeTex.dispose();
        if (popupBgTex != null)
            popupBgTex.dispose();
        if (popupApplyBtnTex != null)
            popupApplyBtnTex.dispose();
        AudioManager.getInstance().stopBgm();
    }
}
