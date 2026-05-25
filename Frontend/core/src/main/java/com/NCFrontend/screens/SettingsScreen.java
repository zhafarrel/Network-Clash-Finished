package com.NCFrontend.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.NCFrontend.managers.AudioManager;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class SettingsScreen extends ScreenAdapter {
    private Game game;
    private Stage stage;
    private Preferences prefs;
    private Screen previousScreen; // <--- MENYIMPAN SCREEN SEBELUMNYA

    private BitmapFont font;
    private BitmapFont titleFont;

    private Texture bgTex;
    private Texture backTex;
    private TextureRegionDrawable transparentDrawable;

    private boolean isBgmEnabled;
    private boolean isSfxEnabled;
    private boolean isFullscreen;
    private float bgmVolume;
    private float sfxVolume;

    private Slider.SliderStyle sliderStyle;

    // UPDATE CONSTRUCTOR: Menerima Screen asal
    public SettingsScreen(Game game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen; // <--- SIMPAN REFERENSI
        this.stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        prefs = Gdx.app.getPreferences("NetworkClashSettings");
        isBgmEnabled = prefs.getBoolean("bgm_enabled", true);
        isSfxEnabled = prefs.getBoolean("sfx_enabled", true);
        bgmVolume = prefs.getFloat("bgm_volume", 0.6f);
        sfxVolume = prefs.getFloat("sfx_volume", 1.0f);
        isFullscreen = prefs.getBoolean("fullscreen", true);

        initTextures();
        initUI();
    }

    private void initTextures() {
        Pixmap fallbackPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fallbackPix.setColor(new Color(0.05f, 0.05f, 0.05f, 1f));
        fallbackPix.fill();
        Texture fallbackTex = new Texture(fallbackPix);

        try { bgTex = new Texture(Gdx.files.internal("images/mainmenu_bg.png")); }
        catch (Exception e) { bgTex = fallbackTex; }

        try { backTex = new Texture(Gdx.files.internal("images/btn_fac_back.png")); }
        catch (Exception e) {
            fallbackPix.setColor(Color.DARK_GRAY);
            fallbackPix.fill();
            backTex = new Texture(fallbackPix);
        }

        Pixmap transPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        transPix.setColor(Color.CLEAR);
        transPix.fill();
        transparentDrawable = new TextureRegionDrawable(new Texture(transPix));
        transPix.dispose();

        Pixmap bgPix = new Pixmap(300, 10, Pixmap.Format.RGBA8888);
        bgPix.setColor(Color.DARK_GRAY);
        bgPix.fill();
        TextureRegionDrawable bgDraw = new TextureRegionDrawable(new Texture(bgPix));
        bgPix.dispose();

        Pixmap knobPix = new Pixmap(15, 30, Pixmap.Format.RGBA8888);
        knobPix.setColor(Color.CYAN);
        knobPix.fill();
        TextureRegionDrawable knobDraw = new TextureRegionDrawable(new Texture(knobPix));
        knobPix.dispose();

        sliderStyle = new Slider.SliderStyle(bgDraw, knobDraw);

        fallbackPix.dispose();
    }

    private void initUI() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        font = new BitmapFont();
        font.getData().setScale(1.5f);
        titleFont = new BitmapFont();
        titleFont.getData().setScale(2.5f);

        Image bgImage = new Image(bgTex);
        bgImage.setSize(screenW, screenH);
        bgImage.getColor().a = 0f;
        bgImage.addAction(Actions.fadeIn(0.5f));
        stage.addActor(bgImage);

        Table rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();

        Label titleLabel = new Label("SYSTEM CONFIGURATION", new Label.LabelStyle(titleFont, Color.CYAN));
        titleLabel.getColor().a = 0f;
        titleLabel.addAction(Actions.sequence(Actions.delay(0.2f), Actions.fadeIn(0.5f)));
        rootTable.add(titleLabel).colspan(3).padBottom(60).row();

        createSliderRow(rootTable, "BGM VOLUME :", bgmVolume, "bgm_volume");
        createSliderRow(rootTable, "SFX VOLUME :", sfxVolume, "sfx_volume");

        createSettingRow(rootTable, "DISPLAY MODE :", isFullscreen, () -> {
            isFullscreen = !isFullscreen;
            prefs.putBoolean("fullscreen", isFullscreen);
            prefs.flush();

            if (isFullscreen) {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            } else {
                Gdx.graphics.setWindowedMode(1280, 720);
            }
            return isFullscreen;
        });

        stage.addActor(rootTable);

        // --- TOMBOL KEMBALI DINAMIS ---
        Image btnBack = new Image(backTex);
        btnBack.setSize(200, 60);
        btnBack.setOrigin(Align.center);
        btnBack.setPosition(40, 30);
        btnBack.setScale(0f);
        btnBack.addAction(Actions.sequence(
            Actions.delay(0.5f),
            Actions.scaleTo(1f, 1f, 0.5f, Interpolation.swingOut)
        ));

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
                AudioManager.getInstance().playClick();
                btnBack.addAction(Actions.sequence(
                    Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                    Actions.run(() -> {
                        // LOGIKA DINAMIS: Kembali ke screen asal yang memanggilnya
                        if (previousScreen != null) {
                            game.setScreen(previousScreen);
                        } else {
                            // Antisipasi aman jika seandainya null, buang ke Main Menu
                            game.setScreen(new MainMenuScreen(game));
                        }
                    })
                ));
            }
        });
        stage.addActor(btnBack);
    }

    private interface ToggleAction {
        boolean onToggle();
    }

    private void createSettingRow(Table table, String labelText, boolean initialState, ToggleAction action) {
        Label nameLabel = new Label(labelText, new Label.LabelStyle(font, Color.WHITE));

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = initialState ? Color.CYAN : Color.DARK_GRAY;
        style.overFontColor = Color.WHITE;
        style.up = transparentDrawable;

        String btnText = initialState ? "[ ENABLED ]" : "[ DISABLED ]";
        if (labelText.contains("DISPLAY")) {
            btnText = initialState ? "[ FULLSCREEN ]" : "[ WINDOWED ]";
        }

        final TextButton toggleBtn = new TextButton(btnText, style);

        nameLabel.getColor().a = 0f;
        toggleBtn.getColor().a = 0f;
        nameLabel.addAction(Actions.sequence(Actions.delay(0.4f), Actions.fadeIn(0.5f)));
        toggleBtn.addAction(Actions.sequence(Actions.delay(0.4f), Actions.fadeIn(0.5f)));

        toggleBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                boolean newState = action.onToggle();
                if (labelText.contains("DISPLAY")) {
                    toggleBtn.setText(newState ? "[ FULLSCREEN ]" : "[ WINDOWED ]");
                } else {
                    toggleBtn.setText(newState ? "[ ENABLED ]" : "[ DISABLED ]");
                }
                toggleBtn.getStyle().fontColor = newState ? Color.CYAN : Color.DARK_GRAY;
            }
        });

        table.add(nameLabel).align(Align.left).padRight(40).padBottom(30);
        table.add(toggleBtn).colspan(2).align(Align.right).padBottom(30).row();
    }

    private void createSliderRow(Table table, String labelText, float initialValue, final String prefKey) {
        Label nameLabel = new Label(labelText, new Label.LabelStyle(font, Color.WHITE));

        final Slider slider = new Slider(0f, 1f, 0.05f, false, sliderStyle);
        slider.setValue(initialValue);
        
        final Label valueLabel = new Label(String.format("%.0f%%", initialValue * 100), new Label.LabelStyle(font, Color.CYAN));

        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = slider.getValue();
                valueLabel.setText(String.format("%.0f%%", val * 100));
                prefs.putFloat(prefKey, val);
                prefs.flush();

                if (prefKey.equals("bgm_volume")) {
                    AudioManager.getInstance().setBgmVolume(val);
                } else if (prefKey.equals("sfx_volume")) {
                    AudioManager.getInstance().setSfxVolume(val);
                    if (!slider.isDragging()) AudioManager.getInstance().playClick();
                }
            }
        });

        nameLabel.getColor().a = 0f;
        slider.getColor().a = 0f;
        valueLabel.getColor().a = 0f;
        nameLabel.addAction(Actions.sequence(Actions.delay(0.4f), Actions.fadeIn(0.5f)));
        slider.addAction(Actions.sequence(Actions.delay(0.4f), Actions.fadeIn(0.5f)));
        valueLabel.addAction(Actions.sequence(Actions.delay(0.4f), Actions.fadeIn(0.5f)));

        table.add(nameLabel).align(Align.left).padRight(40).padBottom(30);
        table.add(slider).width(300).align(Align.center).padRight(20).padBottom(30);
        table.add(valueLabel).width(80).align(Align.right).padBottom(30).row();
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
        if (titleFont != null) titleFont.dispose();
        if (bgTex != null) bgTex.dispose();
        if (backTex != null) backTex.dispose();
    }
}
