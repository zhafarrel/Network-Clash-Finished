package com.NCFrontend.screens;

import com.NCFrontend.managers.InGameCurrencyManager;
import com.NCFrontend.managers.SessionManager;
import com.NCFrontend.network.ProfileSyncManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MatchResultScreen extends ScreenAdapter {

    private com.badlogic.gdx.Game game;
    private Stage stage;
    private boolean isVictory;
    private String faction;
    private int levelId;

    public MatchResultScreen(com.badlogic.gdx.Game game, boolean isVictory,
                             String faction, int levelId) {
        this.game      = game;
        this.isVictory = isVictory;
        this.faction   = faction;
        this.levelId   = levelId;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Hitung dan berikan reward SEBELUM setupUI agar bisa ditampilkan
        int coinReward = 0;
        String rewardDesc = "";
        if (isVictory) {
            rewardDesc = InGameCurrencyManager.getRewardDescription(faction, levelId);
            coinReward = InGameCurrencyManager.giveWinReward(faction, levelId);
            
            // UNLOCK LEVEL BERIKUTNYA
            com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("NetworkClashSaveData");
            String userId = SessionManager.getUserId();
            String maxLevelKey = "max_level_" + faction.toLowerCase() + (userId != null ? "_" + userId : "");
            int currentMax = prefs.getInteger(maxLevelKey, 1);
            if (levelId == currentMax && levelId < 5) {
                prefs.putInteger(maxLevelKey, currentMax + 1);
                prefs.flush();
                Gdx.app.log("MatchResultScreen", "Berhasil membuka level " + (currentMax + 1) + " untuk faksi " + faction);
            }
            if (levelId == 5) {
                String level5Key = "level_5_completed_" + faction.toLowerCase() + (userId != null ? "_" + userId : "");
                prefs.putBoolean(level5Key, true);
                prefs.flush();
            }
            ProfileSyncManager.syncProfileToBackend();
        }

        setupUI(coinReward, rewardDesc);
    }

    private void setupUI(int coinReward, String rewardDesc) {
        float sw = Gdx.graphics.getWidth();
        float sh = Gdx.graphics.getHeight();

        BitmapFont bigFont   = new BitmapFont();
        bigFont.getData().setScale(2.5f);
        BitmapFont midFont   = new BitmapFont();
        midFont.getData().setScale(1.4f);
        BitmapFont smallFont = new BitmapFont();
        smallFont.getData().setScale(1.1f);

        // ----------------------------------------------------------------
        // 1. JUDUL UTAMA (MENANG / KALAH)
        // ----------------------------------------------------------------
        String resultText = isVictory ? "SYSTEM RESTORED" : "SYSTEM COMPROMISED";
        Color  titleColor = isVictory ? new Color(0.3f, 1.0f, 0.9f, 1f) : Color.RED;

        Label.LabelStyle titleStyle = new Label.LabelStyle(bigFont, titleColor);
        Label titleLabel = new Label(resultText, titleStyle);
        titleLabel.setFontScale(1.4f);
        titleLabel.setPosition(
            (sw - titleLabel.getWidth() * 1.4f) / 2f,
            sh - 200
        );
        stage.addActor(titleLabel);

        // ----------------------------------------------------------------
        // 2. SUBTEKS
        // ----------------------------------------------------------------
        String subText = isVictory
            ? "Ancaman berhasil dinetralkan! Jalur aman."
            : "Pertahananmu jebol. Coba lagi!";
        Label.LabelStyle subStyle = new Label.LabelStyle(midFont, Color.WHITE);
        Label subLabel = new Label(subText, subStyle);
        subLabel.setPosition((sw - subLabel.getWidth()) / 2f, sh - 280);
        stage.addActor(subLabel);

        // ----------------------------------------------------------------
        // 3. REWARD KOIN (hanya saat menang)
        // ----------------------------------------------------------------
        if (isVictory && coinReward > 0) {
            // Deskripsi reward (first win vs replay)
            Label.LabelStyle descStyle = new Label.LabelStyle(midFont,
                rewardDesc.startsWith("KEMENANGAN PERTAMA")
                    ? new Color(1.0f, 0.85f, 0.0f, 1f)   // emas untuk first win
                    : new Color(0.5f, 0.9f, 0.5f, 1f));   // hijau untuk replay
            Label rewardLabel = new Label(rewardDesc, descStyle);
            rewardLabel.setPosition((sw - rewardLabel.getWidth()) / 2f, sh - 360);
            stage.addActor(rewardLabel);

            // Total saldo sekarang
            int newBalance = InGameCurrencyManager.getBalance();
            Label.LabelStyle balStyle = new Label.LabelStyle(smallFont,
                new Color(0.8f, 0.8f, 0.8f, 1f));
            Label balLabel = new Label("Saldo NetCoin: " + newBalance, balStyle);
            balLabel.setPosition((sw - balLabel.getWidth()) / 2f, sh - 420);
            stage.addActor(balLabel);

            // Animasi pop-in reward
            rewardLabel.setColor(rewardLabel.getColor().r,
                                 rewardLabel.getColor().g,
                                 rewardLabel.getColor().b, 0f);
            rewardLabel.addAction(Actions.sequence(
                Actions.delay(0.5f),
                Actions.fadeIn(0.6f)
            ));
        }

        // ----------------------------------------------------------------
        // 4. INFO LEVEL
        // ----------------------------------------------------------------
        String levelInfo = "Level " + levelId + "  |  Faction: " + faction;
        Label.LabelStyle infoStyle = new Label.LabelStyle(smallFont,
            new Color(0.55f, 0.55f, 0.55f, 1f));
        Label infoLabel = new Label(levelInfo, infoStyle);
        infoLabel.setPosition((sw - infoLabel.getWidth()) / 2f, sh - 470);
        stage.addActor(infoLabel);

        // ----------------------------------------------------------------
        // 5. STYLE TOMBOL
        // ----------------------------------------------------------------
        TextButtonStyle btnStyle = new TextButtonStyle();
        btnStyle.font      = midFont;
        btnStyle.fontColor = Color.WHITE;

        Pixmap pixmap = new Pixmap(320, 70, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0.15f, 0.15f, 0.25f, 1f));
        pixmap.fill();
        btnStyle.up   = new TextureRegionDrawable(new Texture(pixmap));
        pixmap.setColor(new Color(0.25f, 0.25f, 0.4f, 1f));
        pixmap.fill();
        btnStyle.over = new TextureRegionDrawable(new Texture(pixmap));
        pixmap.setColor(new Color(0.08f, 0.08f, 0.15f, 1f));
        pixmap.fill();
        btnStyle.down = new TextureRegionDrawable(new Texture(pixmap));
        pixmap.dispose();

        // ----------------------------------------------------------------
        // 6. TOMBOL MAIN LAGI
        // ----------------------------------------------------------------
        TextButton replayBtn = new TextButton("PILIH LEVEL LAGI", btnStyle);
        replayBtn.setSize(320, 70);
        replayBtn.setPosition((sw - 320) / 2f, sh / 2f - 30);
        replayBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Kembalikan ke LevelSelection dengan faction yang benar
                game.setScreen(new LevelSelectionScreen(game, faction));
            }
        });
        stage.addActor(replayBtn);

        // ----------------------------------------------------------------
        // 7. TOMBOL KEMBALI KE MENU
        // ----------------------------------------------------------------
        TextButton menuBtn = new TextButton("KEMBALI KE MENU", btnStyle);
        menuBtn.setSize(320, 70);
        menuBtn.setPosition((sw - 320) / 2f, sh / 2f - 120);
        menuBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
    }

    @Override
    public void render(float delta) {
        // Background: biru gelap (menang) atau merah gelap (kalah)
        if (isVictory) {
            Gdx.gl.glClearColor(0.04f, 0.08f, 0.13f, 1f);
        } else {
            Gdx.gl.glClearColor(0.13f, 0.02f, 0.02f, 1f);
        }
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
    }
}
