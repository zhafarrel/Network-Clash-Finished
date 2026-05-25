package com.NCFrontend.managers;

import com.NCFrontend.screens.GameplayScreen;
import com.NCFrontend.ui.CardActor;
import com.NCFrontend.managers.AudioManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class UIManager {
    private GameplayScreen screen;
    private Label deckCountLabel;
    private Label phaseLabel;
    private Label ramLabel;
    public boolean isDialogOpen = false;
    private Label playerHpLabel;
    private Label enemyHpLabel;

    // --- TEKSTUR GLOBAL AGAR TIDAK MEMORY LEAK ---
    private Texture sharedDimTex;
    private Texture sharedBoxTex;

    // --- TEKSTUR TOMBOL END TURN ---
    private Texture btnBaseTex;
    private Texture btnGlowTex;
    private Image btnGlowActor;

    // --- TEKSTUR & GROUP UNTUK PAUSE MENU ---
    public Group pauseGroup;
    private Texture pausePanelTex;
    private Texture btnResumeTex;
    private Texture btnSettingsTex;
    private Texture btnMainMenuTex;

    public UIManager(GameplayScreen screen) {
        this.screen = screen;
    }

    public void setupUI() {
        float screenW = screen.stage.getViewport().getWorldWidth();
        float screenH = screen.stage.getViewport().getWorldHeight();

        // 1. BUAT TEKSTUR GLOBAL SEKALI SAJA UNTUK SELAMANYA
        Pixmap dimPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        dimPix.setColor(new Color(0, 0, 0, 0.85f));
        dimPix.fill();
        sharedDimTex = new Texture(dimPix);
        dimPix.dispose();

        Pixmap boxPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        boxPix.setColor(new Color(0.2f, 0.2f, 0.2f, 1f));
        boxPix.fill();
        sharedBoxTex = new Texture(boxPix);
        boxPix.dispose();

        // --- UI KESEHATAN PEMAIN (HP) - KOTAK KIRI ---
        playerHpLabel = new Label("HP: " + screen.playerProfile.hp,
            new Label.LabelStyle(new BitmapFont(), Color.GREEN));
        playerHpLabel.setFontScale(1.5f);
        playerHpLabel.setSize(200, 40);
        playerHpLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        playerHpLabel.setPosition(screenW / 2f - 355, 315);
        screen.stage.addActor(playerHpLabel);

        // --- RENDER LABEL RAM - KOTAK TENGAH ---
        ramLabel = new Label("RAM: " + screen.playerProfile.currentRam + " / " + screen.playerProfile.maxRam,
            new Label.LabelStyle(new BitmapFont(), Color.CYAN));
        ramLabel.setFontScale(1.5f);
        ramLabel.setSize(250, 40);
        ramLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        ramLabel.setPosition(screenW / 2f - 125, 315);
        screen.stage.addActor(ramLabel);

        // --- UI KESEHATAN MUSUH (HP) - KOTAK KANAN ---
        enemyHpLabel = new Label("HP: " + screen.enemyProfile.hp, new Label.LabelStyle(new BitmapFont(), Color.RED));
        enemyHpLabel.setFontScale(1.5f);
        enemyHpLabel.setSize(200, 40);
        enemyHpLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        enemyHpLabel.setPosition(screenW / 2f + 185, 315);
        screen.stage.addActor(enemyHpLabel);

        // --- LABEL FASE/GILIRAN (Tengah Atas) ---
        phaseLabel = new Label("MEMULAI SISTEM...", new Label.LabelStyle(new BitmapFont(), Color.YELLOW));
        phaseLabel.setFontScale(1.8f);
        phaseLabel.setSize(300, 40);
        phaseLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        // Posisikan di tengah atas layar
        phaseLabel.setPosition(screenW / 2f - 150, screenH - 80);
        screen.stage.addActor(phaseLabel);

        // --- TOMBOL END TURN DENGAN EFEK GLOW ---
        btnBaseTex = new Texture(Gdx.files.internal("images/btn_endturn_base.png"));

        boolean isOmega = screen.playerProfile != null && screen.playerProfile.faction.equalsIgnoreCase("OMEGA");
        if (isOmega) {
            btnGlowTex = new Texture(Gdx.files.internal("images/btn_endturn_glow_omega.png"));
        } else {
            btnGlowTex = new Texture(Gdx.files.internal("images/btn_endturn_glow_sysadmin.png"));
        }

        final Image btnBaseActor = new Image(btnBaseTex);

        // LOGIKA BARU: Animasi Act khusus untuk mengatur nyala/mati berdasarkan giliran
        btnGlowActor = new Image(btnGlowTex) {
            float stateTime = 0f;

            @Override
            public void act(float delta) {
                super.act(delta);
                if (this.getTouchable() == com.badlogic.gdx.scenes.scene2d.Touchable.disabled) {
                    this.getColor().a = 0f;
                } else if (screen.phaseManager != null && screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.PLAYER_MAIN) {
                    stateTime += delta;
                    float alpha = 0.65f + 0.35f * com.badlogic.gdx.math.MathUtils.sin(stateTime * 4f);
                    this.getColor().a = alpha;
                } else {
                    this.getColor().a = 1.0f;
                }
            }
        };

        float scaleFactor = 0.75f;
        // Sesuaikan dengan ukuran file PNG-mu
        float btnW = 225f * scaleFactor;
        float btnH = 150f * scaleFactor;
        btnBaseActor.setSize(btnW, btnH);
        btnGlowActor.setSize(btnW, btnH);

        btnBaseActor.setOrigin(com.badlogic.gdx.utils.Align.center);
        btnGlowActor.setOrigin(com.badlogic.gdx.utils.Align.center);

        float btnX = 1390f;
        float btnY = 275f;
        btnBaseActor.setPosition(btnX, btnY);
        btnGlowActor.setPosition(btnX, btnY);

        // Awalnya tidak bisa ditekan sampai fase PLAYER_MAIN aktif
        btnGlowActor.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);

        screen.stage.addActor(btnBaseActor);
        screen.stage.addActor(btnGlowActor);

        // LOGIKA BARU: Mencegah tombol diklik saat giliran AI atau sedang transisi
        btnGlowActor.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (btnGlowActor.getTouchable() == com.badlogic.gdx.scenes.scene2d.Touchable.enabled &&
                    screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.PLAYER_MAIN) {
                    btnBaseActor.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                    btnGlowActor.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                    return true;
                }
                return false;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                btnBaseActor.addAction(Actions.scaleTo(1.0f, 1.0f, 0.2f, Interpolation.elasticOut));
                btnGlowActor.addAction(Actions.scaleTo(1.0f, 1.0f, 0.2f, Interpolation.elasticOut));

                if (btnGlowActor.getTouchable() == com.badlogic.gdx.scenes.scene2d.Touchable.enabled &&
                    screen.phaseManager.currentPhase == GamePhaseManager.GamePhase.PLAYER_MAIN) {
                    setEndTurnButtonEnabled(false);
                    screen.phaseManager.endPlayerTurn();
                }
                super.touchUp(event, x, y, pointer, button);
            }
        });

        // --- EFFECT BADGE (pojok kanan atas, Level 3-5 saja) ---
        setupEffectBadge(screenW, screenH);
    }

    /**
     * Membuat kotak kecil (badge) di pojok kanan atas yang menampilkan ikon efek
     * spesial.
     * Saat mouse hover, panel tooltip besar muncul dengan deskripsi lengkap
     * efeknya.
     * Hanya aktif untuk Level 3–5.
     */
    private void setupEffectBadge(float screenW, float screenH) {
        // Hanya tampilkan untuk level yang punya efek spesial
        if (screen.levelId < 3)
            return;

        boolean isOmega = screen.playerProfile != null &&
            screen.playerProfile.faction.equalsIgnoreCase("OMEGA");

        // --- Tentukan teks & warna badge berdasarkan level + faksi ---
        String[] info = getInGameEffectInfo(screen.levelId, isOmega);
        String badgeIcon = info[0]; // contoh: "⚠"
        String badgeName = info[1]; // contoh: "DMZ HAZARD"
        String fullDesc = info[2]; // deskripsi panjang

        Color badgeColor = isOmega ? new Color(1f, 0.2f, 0.2f, 1f) : new Color(0f, 0.9f, 1f, 1f);
        Color borderColor = isOmega ? new Color(0.8f, 0f, 0f, 1f) : new Color(0f, 0.5f, 0.8f, 1f);

        // ============================================================
        // BADGE KECIL
        // ============================================================
        Pixmap badgePix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        badgePix.setColor(new Color(0f, 0f, 0f, 0.82f));
        badgePix.fill();
        Texture badgeTex = new Texture(badgePix);
        badgePix.dispose();

        Pixmap borderPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        borderPix.setColor(borderColor);
        borderPix.fill();
        Texture borderTex = new Texture(borderPix);
        borderPix.dispose();

        // Border (sedikit lebih besar dari badge isi)
        Image borderImg = new Image(borderTex);
        float badgeW = 54f, badgeH = 54f, borderThick = 2f;
        borderImg.setSize(badgeW + borderThick * 2, badgeH + borderThick * 2);
        float badgeX = screenW - badgeW - borderThick * 2 - 12f;
        float badgeY = screenH - badgeH - borderThick * 2 - 12f;
        borderImg.setPosition(badgeX, badgeY);

        // Isi badge
        Image badgeBg = new Image(badgeTex);
        badgeBg.setSize(badgeW, badgeH);
        badgeBg.setPosition(badgeX + borderThick, badgeY + borderThick);

        // Icon label
        BitmapFont iconFont = new BitmapFont();
        Label.LabelStyle iconStyle = new Label.LabelStyle(iconFont, badgeColor);
        Label iconLabel = new Label(badgeIcon, iconStyle);
        iconLabel.setFontScale(2.0f);
        iconLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        iconLabel.setSize(badgeW, badgeH);
        iconLabel.setPosition(badgeX + borderThick, badgeY + borderThick);

        // ============================================================
        // TOOLTIP PANEL (disembunyikan awalnya)
        // ============================================================
        Pixmap tooltipPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        tooltipPix.setColor(new Color(0.02f, 0.02f, 0.08f, 0.95f));
        tooltipPix.fill();
        Texture tooltipTex = new Texture(tooltipPix);
        tooltipPix.dispose();

        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(1.1f);
        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, badgeColor);
        Label titleLabel = new Label(badgeName, titleStyle);
        titleLabel.setAlignment(com.badlogic.gdx.utils.Align.center);

        BitmapFont descFont = new BitmapFont();
        descFont.getData().setScale(0.9f);
        Label.LabelStyle descStyle = new Label.LabelStyle(descFont, Color.LIGHT_GRAY);
        Label descLabel = new Label(fullDesc, descStyle);
        descLabel.setWrap(true);
        descLabel.setAlignment(com.badlogic.gdx.utils.Align.left);

        com.badlogic.gdx.scenes.scene2d.ui.Table tooltipPanel = new com.badlogic.gdx.scenes.scene2d.ui.Table();
        tooltipPanel.setBackground(new TextureRegionDrawable(new TextureRegion(tooltipTex)));
        tooltipPanel.add(titleLabel).width(260).padTop(10).padLeft(12).padRight(12).row();

        // Garis pemisah tipis
        Pixmap sepPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        sepPix.setColor(badgeColor.r, badgeColor.g, badgeColor.b, 0.5f);
        sepPix.fill();
        Texture sepTex = new Texture(sepPix);
        sepPix.dispose();
        Image separator = new Image(sepTex);
        tooltipPanel.add(separator).width(240).height(1).pad(4).row();

        tooltipPanel.add(descLabel).width(260).padLeft(12).padRight(12).padBottom(10);
        tooltipPanel.pack();

        // Posisi tooltip: tepat di bawah badge, menempel ke tepi kanan layar
        float tooltipX = screenW - tooltipPanel.getWidth() - 12f;
        float tooltipY = badgeY - tooltipPanel.getHeight() - 6f;
        tooltipPanel.setPosition(tooltipX, tooltipY);
        tooltipPanel.setVisible(false);

        // ============================================================
        // Tambahkan semua ke stage
        // ============================================================
        screen.stage.addActor(borderImg);
        screen.stage.addActor(badgeBg);
        screen.stage.addActor(tooltipPanel);
        screen.stage.addActor(iconLabel);

        // Badge kecil punya animasi pulse (berkedip perlahan)
        borderImg.addAction(Actions.forever(
            Actions.sequence(
                Actions.alpha(0.5f, 1.0f, Interpolation.sine),
                Actions.alpha(1.0f, 1.0f, Interpolation.sine))));

        // ============================================================
        // HOVER LISTENER di badge icon
        // ============================================================
        iconLabel.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer != -1)
                    return;
                tooltipPanel.setVisible(true);
                tooltipPanel.getColor().a = 0f;
                tooltipPanel.addAction(Actions.fadeIn(0.18f));
                iconLabel.addAction(Actions.scaleTo(1.25f, 1.25f, 0.15f, Interpolation.smooth));
                borderImg.addAction(Actions.color(badgeColor, 0.15f));
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer != -1)
                    return;
                tooltipPanel.addAction(Actions.sequence(
                    Actions.fadeOut(0.15f),
                    Actions.run(() -> tooltipPanel.setVisible(false))));
                iconLabel.addAction(Actions.scaleTo(1.0f, 1.0f, 0.15f, Interpolation.smooth));
                borderImg.addAction(Actions.color(borderColor, 0.15f));
            }
        });

        // Hover juga bisa dipicu dari badgeBg (area seluruh kotak kecil)
        badgeBg.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer != -1)
                    return;
                tooltipPanel.setVisible(true);
                tooltipPanel.getColor().a = 0f;
                tooltipPanel.addAction(Actions.fadeIn(0.18f));
                iconLabel.addAction(Actions.scaleTo(1.25f, 1.25f, 0.15f, Interpolation.smooth));
                borderImg.addAction(Actions.color(badgeColor, 0.15f));
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer != -1)
                    return;
                tooltipPanel.addAction(Actions.sequence(
                    Actions.fadeOut(0.15f),
                    Actions.run(() -> tooltipPanel.setVisible(false))));
                iconLabel.addAction(Actions.scaleTo(1.0f, 1.0f, 0.15f, Interpolation.smooth));
                borderImg.addAction(Actions.color(borderColor, 0.15f));
            }
        });
    }

    /**
     * Mengembalikan [icon, nama pendek, deskripsi lengkap] untuk badge in-game.
     */
    private String[] getInGameEffectInfo(int levelId, boolean isOmega) {
        if (!isOmega) {
            // ===== SYSADMIN =====
            switch (levelId) {
                case 3:
                    return new String[] {
                        "\u26a0",
                        "DATA LEAK",
                        "Jika jalur Dark Node tidak\nterjaga di akhir giliran,\nSysadmin terkena -2 HP!"
                    };
                case 4:
                    return new String[] {
                        "\u26a0",
                        "DMZ HAZARD",
                        "Semua kartu di jalur DMZ\nkehilangan -1 HP setiap\nakhir giliran!"
                    };
                case 5:
                    return new String[] {
                        "\u2620",
                        "FORK BOMB PROTOCOL",
                        "Setiap giliran ke-6\n(Turn 6, 12, 18...), O.M.E.G.A\nmenghancurkan SEMUA kartu\ndi 1 jalur acak seketika!"
                    };
            }
        } else {
            // ===== OMEGA =====
            switch (levelId) {
                case 3:
                    return new String[] {
                        "\u2726",
                        "SHADOW PROTOCOL",
                        "Kartu OMEGA PERTAMA di\njalur Dark Node mendapat\nSTEALTH: tidak bisa diserang\noleh Sysadmin 1 giliran!"
                    };
                case 4:
                    return new String[] {
                        "\u26a0",
                        "THE HONEYPOT",
                        "Sysadmin menjebak 1 jalur\nacak (bukan Dark Node).\nKartu OMEGA di sana\nlangsung di-STUN saat turun!"
                    };
                case 5:
                    return new String[] {
                        "\u2620",
                        "SYSTEM LOCKDOWN",
                        "Setiap giliran ke-5\n(Turn 5, 10, 15...), The Warden\nmembekukan 1 jalur acak.\nKartu di sana tidak bisa\nmenyerang giliran tersebut!"
                    };
            }
        }
        return new String[] { "?", "UNKNOWN", "" };
    }

    public void updateDeckCount(int count) {
        if (deckCountLabel != null) {
            deckCountLabel.setText(String.valueOf(count));
            deckCountLabel.toFront();
        }
    }

    public void updatePhaseLabel(String text, Color color) {
        if (phaseLabel != null) {
            phaseLabel.setText(text);
            phaseLabel.setColor(color);
        }
    }

    public void updateRamLabel(int current, int max) {
        if (ramLabel != null) {
            ramLabel.setText("RAM: " + current + " / " + max);
        }
    }

    public void updateHP() {
        if (playerHpLabel != null)
            playerHpLabel.setText("HP: " + screen.playerProfile.hp);
        if (enemyHpLabel != null)
            enemyHpLabel.setText("HP: " + screen.enemyProfile.hp);
    }

    public void setEndTurnButtonEnabled(boolean enabled) {
        if (btnGlowActor != null) {
            btnGlowActor.setTouchable(enabled ? com.badlogic.gdx.scenes.scene2d.Touchable.enabled : com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        }
    }

    public void showCardDetail(CardActor originalCard) {
        if (isDialogOpen)
            return;
        this.isDialogOpen = true;
        AudioManager.getInstance().playCardPopup();

        Image dimBackground = new Image(sharedDimTex); // PAKE TEKSTUR GLOBAL
        dimBackground.setSize(com.badlogic.gdx.Gdx.graphics.getWidth(), com.badlogic.gdx.Gdx.graphics.getHeight());

        CardActor popupCard = new CardActor(originalCard.getData(), originalCard.illustrationTexture);
        float zoomFactor = 1.8f;
        popupCard.setScale(zoomFactor);

        float popupWidth = popupCard.getWidth() * zoomFactor;
        float popupHeight = popupCard.getHeight() * zoomFactor;

        popupCard.setPosition(
            (com.badlogic.gdx.Gdx.graphics.getWidth() - popupCard.getWidth()) / 2f,
            (com.badlogic.gdx.Gdx.graphics.getHeight() - popupCard.getHeight()) / 2f);

        popupCard.isOnBoard = false;
        popupCard.isFaceUp = true;

        Label.LabelStyle labelStyle = new Label.LabelStyle(new BitmapFont(), Color.LIGHT_GRAY);
        Label closeLabel = new Label("[ KLIK DIMANA SAJA UNTUK TUTUP ]", labelStyle);

        closeLabel.setPosition(
            (com.badlogic.gdx.Gdx.graphics.getWidth() - closeLabel.getWidth()) / 2f,
            (com.badlogic.gdx.Gdx.graphics.getHeight() - popupHeight) / 2f - 40);

        final Group popupGroup = new Group();
        popupGroup.addActor(dimBackground);
        popupGroup.addActor(popupCard);
        popupGroup.addActor(closeLabel);

        dimBackground.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                popupGroup.remove();
                isDialogOpen = false;
                return true;
            }
        });

        screen.stage.addActor(popupGroup);
    }

    public void showReplaceDialog(CardActor oldCard, CardActor newCard, String zoneName, Actor dropZone) {
        isDialogOpen = true;

        Image overlay = new Image(sharedDimTex); // PAKE TEKSTUR GLOBAL
        overlay.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        Image box = new Image(sharedBoxTex); // PAKE TEKSTUR GLOBAL
        box.setSize(400, 200);
        box.setPosition((Gdx.graphics.getWidth() - 400) / 2f, (Gdx.graphics.getHeight() - 200) / 2f);

        Label text = new Label(
            "Lane Penuh!\nTimpa " + oldCard.getData().name + " dengan\n" + newCard.getData().name + "?",
            new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        text.setPosition(box.getX() + 30, box.getY() + 110);

        // Pakai tekstur abu-abu untuk tombol agar tidak repot buat baru
        Image btnYes = new Image(sharedBoxTex);
        btnYes.setColor(Color.OLIVE);
        btnYes.setSize(120, 40);
        btnYes.setPosition(box.getX() + 40, box.getY() + 30);
        Label lblYes = new Label("YA", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        lblYes.setPosition(btnYes.getX() + 50, btnYes.getY() + 10);

        Image btnNo = new Image(sharedBoxTex);
        btnNo.setColor(Color.MAROON);
        btnNo.setSize(120, 40);
        btnNo.setPosition(box.getX() + 240, box.getY() + 30);
        Label lblNo = new Label("TIDAK", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        lblNo.setPosition(btnNo.getX() + 35, btnNo.getY() + 10);

        Group dialogGroup = new Group();
        dialogGroup.addActor(overlay);
        dialogGroup.addActor(box);
        dialogGroup.addActor(text);
        dialogGroup.addActor(btnYes);
        dialogGroup.addActor(lblYes);
        dialogGroup.addActor(btnNo);
        dialogGroup.addActor(lblNo);
        screen.stage.addActor(dialogGroup);

        btnYes.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialogGroup.remove();
                isDialogOpen = false;
                screen.phaseManager.useRam(newCard.getData().ramCost);
                screen.hand.removeValue(newCard, true);
                screen.updateHandPositions();
                oldCard.addAction(Actions.sequence(
                    Actions.parallel(Actions.scaleTo(0.1f, 0.1f, 0.3f), Actions.fadeOut(0.3f)),
                    Actions.removeActor()));
                newCard.isOnBoard = true;
                screen.placeCardInSlot(newCard, zoneName, dropZone);
            }
        });

        btnNo.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                dialogGroup.remove();
                isDialogOpen = false;
                Vector2 origin = (Vector2) newCard.getUserObject();
                newCard.clearActions();
                newCard.addAction(Actions.parallel(
                    Actions.scaleTo(1.0f, 1.0f, 0.3f),
                    Actions.moveTo(origin.x, origin.y, 0.3f, Interpolation.pow3Out),
                    Actions.rotateTo(0, 0.3f)));
                screen.refreshHandZIndex();
            }
        });
    }

    public void showNotification(String message) {
        com.badlogic.gdx.scenes.scene2d.Actor oldNotif = screen.stage.getRoot().findActor("NOTIFICATION_POPUP");
        if (oldNotif != null) {
            oldNotif.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.removeActor());
        }

        com.badlogic.gdx.graphics.g2d.BitmapFont font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        font.getData().setScale(1.2f);
        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle style = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle(
            font, com.badlogic.gdx.graphics.Color.CYAN);
        com.badlogic.gdx.scenes.scene2d.ui.Label label = new com.badlogic.gdx.scenes.scene2d.ui.Label(message, style);
        label.setAlignment(com.badlogic.gdx.utils.Align.center);
        label.setWrap(true);

        com.badlogic.gdx.scenes.scene2d.ui.Table table = new com.badlogic.gdx.scenes.scene2d.ui.Table();
        table.setName("NOTIFICATION_POPUP");

        // PAKE TEKSTUR GLOBAL
        table.setBackground(new TextureRegionDrawable(new TextureRegion(sharedDimTex)));

        table.add(label).width(600).pad(15).padLeft(30).padRight(30);
        table.pack();

        table.setPosition(
            (com.badlogic.gdx.Gdx.graphics.getWidth() - table.getWidth()) / 2f,
            com.badlogic.gdx.Gdx.graphics.getHeight() - table.getHeight() - 50);

        table.getColor().a = 0f;
        table.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence(
            com.badlogic.gdx.scenes.scene2d.actions.Actions.fadeIn(0.3f),
            com.badlogic.gdx.scenes.scene2d.actions.Actions.delay(4.5f),
            com.badlogic.gdx.scenes.scene2d.actions.Actions.fadeOut(0.5f),
            com.badlogic.gdx.scenes.scene2d.actions.Actions.removeActor()));

        screen.stage.addActor(table);
    }

    // ============================================================
    // FUNGSI BARU: TOGGLE PAUSE MENU MENGGUNAKAN PNG TERPISAH
    // ============================================================
    public void togglePauseMenu() {
        // Jika menu sudah terbuka, mainkan animasi fade out lalu tutup
        if (pauseGroup != null && pauseGroup.hasParent()) {
            pauseGroup.addAction(Actions.sequence(
                Actions.fadeOut(0.2f),
                Actions.removeActor()
            ));
            isDialogOpen = false;
            return;
        }

        // Jika belum, bentuk menunya
        isDialogOpen = true;
        pauseGroup = new Group();
        pauseGroup.getColor().a = 0f; // Agar bisa di-fade in

        // 1. Overlay Hitam Transparan
        Image dimBg = new Image(sharedDimTex);
        dimBg.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        pauseGroup.addActor(dimBg);

        // 2. Load Tekstur jika belum pernah diload (Lazy Loading)
        if (pausePanelTex == null) pausePanelTex = new Texture(Gdx.files.internal("images/pause_panel_bg.png"));
        if (btnResumeTex == null) btnResumeTex = new Texture(Gdx.files.internal("images/btn_resume.png"));
        if (btnSettingsTex == null) btnSettingsTex = new Texture(Gdx.files.internal("images/btn_settings.png"));
        if (btnMainMenuTex == null) btnMainMenuTex = new Texture(Gdx.files.internal("images/btn_mainmenu.png"));

        // ============================================================
        // GANTI BAGIAN 3 & 4 DI DALAM togglePauseMenu() DENGAN INI:
        // ============================================================

        // FAKTOR SKALA AJAIB (Ubah angka ini untuk membesarkan/mengecilkan SEMUA sekaligus!)
        float pauseScale = 1.5f; // Coba 1.8f atau 2.0f

        // 3. Panel Background Utama (Sesuaikan 400 dan 500 dengan ukuran asli PNG-mu jika perlu)
        float panelW = 950f;
        float panelH = 725f;
        Image pausePanel = new Image(pausePanelTex);
        pausePanel.setSize(panelW, panelH);
        pausePanel.setPosition((Gdx.graphics.getWidth() - panelW) / 2f, (Gdx.graphics.getHeight() - panelH) / 2f);
        pauseGroup.addActor(pausePanel);

        // 4. Tombol-tombol Menu (Sesuaikan 250 dan 65 dengan ukuran asli PNG tombolmu)
        float btnW = 625f ;
        float btnH = 150f ;

        // Menghitung posisi Y secara otomatis agar selalu rapi di tengah panel
        float startY = pausePanel.getY() + (panelH * 0.625f); // Posisi tombol paling atas (Resume)
        float gapY = 120f * pauseScale; // Jarak/Spasi antar tombol

        // RESUME BUTTON
        final Image btnResume = new Image(btnResumeTex);
        btnResume.setSize(btnW, btnH);
        btnResume.setOrigin(com.badlogic.gdx.utils.Align.center);
        btnResume.setPosition((Gdx.graphics.getWidth() - btnW) / 2f, startY);
        pauseGroup.addActor(btnResume);

        // SETTINGS BUTTON
        final Image btnSettings = new Image(btnSettingsTex);
        btnSettings.setSize(btnW, btnH);
        btnSettings.setOrigin(com.badlogic.gdx.utils.Align.center);
        btnSettings.setPosition((Gdx.graphics.getWidth() - btnW) / 2f, startY - gapY);
        pauseGroup.addActor(btnSettings);

        // MAIN MENU BUTTON
        final Image btnMainMenu = new Image(btnMainMenuTex);
        btnMainMenu.setSize(btnW, btnH);
        btnMainMenu.setOrigin(com.badlogic.gdx.utils.Align.center);
        btnMainMenu.setPosition((Gdx.graphics.getWidth() - btnW) / 2f, startY - (gapY * 2));
        pauseGroup.addActor(btnMainMenu);

        // 5. Animasi dan Logika Interaksi (ClickListener)
        btnResume.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btnResume.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                btnResume.addAction(Actions.sequence(
                    Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                    Actions.run(() -> togglePauseMenu())
                ));
                super.touchUp(event, x, y, pointer, button);
            }
        });

        btnSettings.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btnSettings.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                btnSettings.addAction(Actions.sequence(
                    Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                    Actions.run(() -> {
                        // Tutup pause menu visualnya dulu agar saat kembali nanti layarnya bersih
                        if (pauseGroup != null) {
                            pauseGroup.remove();
                            isDialogOpen = false;
                        }
                        // Panggil openSettings() dari screen utama
                        screen.openSettings();
                    })
                ));
                super.touchUp(event, x, y, pointer, button);
            }
        });

        btnMainMenu.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btnMainMenu.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                return true;
            }
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                btnMainMenu.addAction(Actions.sequence(
                    Actions.scaleTo(1.0f, 1.0f, 0.1f, Interpolation.elasticOut),
                    Actions.run(() -> {
                        isDialogOpen = false;
                        screen.game.setScreen(new com.NCFrontend.screens.MainMenuScreen(screen.game));
                    })
                ));
                super.touchUp(event, x, y, pointer, button);
            }
        });

        // 6. Masukkan ke layar
        screen.stage.addActor(pauseGroup);
        pauseGroup.addAction(Actions.fadeIn(0.2f));
    }

    public void dispose() {
        if (sharedDimTex != null) sharedDimTex.dispose();
        if (sharedBoxTex != null) sharedBoxTex.dispose();
        if (btnBaseTex != null) btnBaseTex.dispose();
        if (btnGlowTex != null) btnGlowTex.dispose();

        // Membersihkan tekstur menu pause
        if (pausePanelTex != null) pausePanelTex.dispose();
        if (btnResumeTex != null) btnResumeTex.dispose();
        if (btnSettingsTex != null) btnSettingsTex.dispose();
        if (btnMainMenuTex != null) btnMainMenuTex.dispose();
    }
}
