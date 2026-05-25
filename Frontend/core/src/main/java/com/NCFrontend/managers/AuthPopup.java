package com.NCFrontend.managers;

import com.NCFrontend.network.JigsawCoinManager;
import com.NCFrontend.network.NetworkClashAuthManager;
import com.NCFrontend.network.ProfileSyncManager;
import com.NCFrontend.screens.MainMenuScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.NCFrontend.managers.AudioManager;

public class AuthPopup extends Table {

    public interface OnLoginSuccessCallback {
        void onLoginSuccess();
    }

    // =========================================================================
    // KONFIGURASI UKURAN & POSISI ELEMEN (Silakan Edit Di Sini Untuk Merapikan)
    // =========================================================================
    public float popupWidth = 1500f;
    public float popupHeight = 1000f;

    // Skala Font
    public float fontScaleDefault = 1.2f;
    public float fontScaleTitle = 2.0f; // Diperbesar agar tulisan Welcome back lebih bold

    // Ukuran Tombol Close (X)
    public float closeBtnWidth = 50f;
    public float closeBtnHeight = 50f;

    // Dimensi Input & Tombol Aksi (Tombol Login/Register & Field disamakan
    // ukurannya)
    public float fieldWidth = 800f;
    public float fieldHeight = 100f;

    // Dimensi Mata Password
    public float eyeIconWidth = 45f;
    public float eyeIconHeight = 30f;

    // Dimensi Checkbox
    public float checkboxWidth = 30f;
    public float checkboxHeight = 30f;
    // =========================================================================

    private boolean isRegisterMode = false;
    private TextField emailField, passwordField, usernameField, confirmPasswordField;
    private Image eyeIcon, eyeIconConfirm;
    private CheckBox rememberCb;
    private Label statusLabel;
    private ImageButton toggleBtn;
    private Image actionBtnImg;
    private TextButton closeBtn;

    // --- TEKSTUR ---
    private Texture bgTex, registerBgTex, loginBtnTex, registerBtnTex;
    private Texture tfBgTex;
    private Texture eyeOpenTex, eyeClosedTex;
    private Texture cbOnTex, cbOffTex;
    private Texture signupNormalTex, signupHoverTex;
    private Texture signinNormalTex, signinHoverTex;

    private final Game game;
    private final Stage parentStage;

    public AuthPopup(Game game, Stage parentStage) {
        this.game = game;
        this.parentStage = parentStage;

        setSize(popupWidth, popupHeight);
        setOrigin(Align.center);

        initTextures();
        setBackground(new TextureRegionDrawable(bgTex));

        Skin skin = buildMinimalSkin();

        // 1. Header Labels & Field Labels
        // Dihapus karena sudah menyatu dengan background image

        // 3. TextFields
        emailField = new TextField("", skin);
        emailField.setMessageText("Masukkan Email...");
        addActor(emailField);

        passwordField = new TextField("", skin);
        passwordField.setPasswordMode(true);
        passwordField.setPasswordCharacter('*');
        passwordField.setMessageText("Masukkan Password...");
        addActor(passwordField);

        confirmPasswordField = new TextField("", skin);
        confirmPasswordField.setPasswordMode(true);
        confirmPasswordField.setPasswordCharacter('*');
        confirmPasswordField.setMessageText("Konfirmasi Password...");
        addActor(confirmPasswordField);

        eyeIcon = new Image(eyeClosedTex);
        eyeIcon.setOrigin(Align.center);
        eyeIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                boolean isHidden = passwordField.isPasswordMode();
                passwordField.setPasswordMode(!isHidden);
                eyeIcon.setDrawable(new TextureRegionDrawable(isHidden ? eyeOpenTex : eyeClosedTex));
            }
        });
        addActor(eyeIcon);

        eyeIconConfirm = new Image(eyeClosedTex);
        eyeIconConfirm.setOrigin(Align.center);
        eyeIconConfirm.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                boolean isHidden = confirmPasswordField.isPasswordMode();
                confirmPasswordField.setPasswordMode(!isHidden);
                eyeIconConfirm.setDrawable(new TextureRegionDrawable(isHidden ? eyeOpenTex : eyeClosedTex));
            }
        });
        addActor(eyeIconConfirm);

        usernameField = new TextField("", skin);
        usernameField.setMessageText("Masukkan Username...");
        addActor(usernameField);

        // 4. Checkbox
        CheckBox.CheckBoxStyle cbStyle = new CheckBox.CheckBoxStyle();
        cbStyle.checkboxOff = new TextureRegionDrawable(cbOffTex);
        cbStyle.checkboxOn = new TextureRegionDrawable(cbOnTex);
        cbStyle.font = skin.getFont("default");
        cbStyle.fontColor = Color.WHITE;

        rememberCb = new CheckBox("", cbStyle);
        addActor(rememberCb);

        // 5. Action & Toggle Button
        actionBtnImg = new Image(loginBtnTex);
        actionBtnImg.setOrigin(Align.center);
        addActor(actionBtnImg);

        ImageButton.ImageButtonStyle toggleStyle = new ImageButton.ImageButtonStyle();
        toggleStyle.imageUp = new TextureRegionDrawable(signupNormalTex);
        toggleStyle.imageOver = new TextureRegionDrawable(signupHoverTex);
        toggleStyle.imageDown = new TextureRegionDrawable(signupHoverTex);
        toggleBtn = new ImageButton(toggleStyle);
        addActor(toggleBtn);

        statusLabel = new Label("", skin);
        statusLabel.setColor(Color.YELLOW);
        statusLabel.setAlignment(Align.center);
        addActor(statusLabel);

        closeBtn = new TextButton("X", skin);
        addActor(closeBtn);

        // Terapkan Tata Letak Pertama Kali
        applyLayout();

        // --- ANIMASI MASUK ---
        setScale(0.8f);
        getColor().a = 0f;
        addAction(Actions.parallel(Actions.fadeIn(0.25f), Actions.scaleTo(1f, 1f, 0.35f, Interpolation.swingOut)));

        // --- LISTENER ---
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                dismiss();
            }
        });

        toggleBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                isRegisterMode = !isRegisterMode;
                setBackground(new TextureRegionDrawable(isRegisterMode ? registerBgTex : bgTex));
                actionBtnImg.setDrawable(new TextureRegionDrawable(isRegisterMode ? registerBtnTex : loginBtnTex));

                ImageButton.ImageButtonStyle newStyle = new ImageButton.ImageButtonStyle();
                newStyle.imageUp = new TextureRegionDrawable(isRegisterMode ? signinNormalTex : signupNormalTex);
                newStyle.imageOver = new TextureRegionDrawable(isRegisterMode ? signinHoverTex : signupHoverTex);
                newStyle.imageDown = new TextureRegionDrawable(isRegisterMode ? signinHoverTex : signupHoverTex);
                toggleBtn.setStyle(newStyle);

                // Set password fields to hidden/closed mode when toggling
                passwordField.setPasswordMode(true);
                confirmPasswordField.setPasswordMode(true);
                eyeIcon.setDrawable(new TextureRegionDrawable(eyeClosedTex));
                eyeIconConfirm.setDrawable(new TextureRegionDrawable(eyeClosedTex));

                statusLabel.setText("");
                applyLayout();
            }
        });

        actionBtnImg.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                actionBtnImg.addAction(Actions.scaleTo(0.9f, 0.9f, 0.05f));
                return true;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                actionBtnImg.addAction(Actions.scaleTo(1f, 1f, 0.1f));
                super.touchUp(event, x, y, pointer, button);

                JigsawCoinManager.AuthCallback cb = new JigsawCoinManager.AuthCallback() {
                    @Override
                    public void onSuccess(final String globalUserId) {
                        SessionManager.saveUserId(globalUserId);

                        // Chain with Local Spring Boot Backend Auth
                        NetworkClashAuthManager.AuthCallback localCb = new NetworkClashAuthManager.AuthCallback() {
                            @Override
                            public void onSuccess(String localUserId, String msg) {
                                SessionManager.saveLocalUserId(localUserId);
                                SessionManager.setRememberMe(rememberCb.isChecked());

                                if (isRegisterMode) {
                                    // Give registration bonus in local preferences first
                                    InGameCurrencyManager.giveRegistrationBonus();

                                    // Reset gacha state agar akun baru selalu dapat Starter Pack
                                    // (bukan normal pull yang bisa mengandung kartu Cloud/DarkNode)
                                    GachaCollectionManager.clearCollection("Sysadmin");
                                    GachaCollectionManager.clearCollection("OMEGA");

                                    // Send registration bonus of Jigsaw Coin
                                    JigsawCoinManager.addCoins(globalUserId, 100, "signup_bonus_" + globalUserId, new JigsawCoinManager.TransactionCallback() {
                                        @Override
                                        public void onSuccess(int newBalance) {
                                            Gdx.app.log("JigsawCoin", "Berhasil memberikan 100 Jigsaw Coin pendaftaran! Saldo baru: " + newBalance);
                                        }

                                        @Override
                                        public void onFailed(String errorMessage) {
                                            Gdx.app.error("JigsawCoin", "Gagal memberikan 100 Jigsaw Coin pendaftaran: " + errorMessage);
                                        }
                                    });

                                    // Sync initial registration state (with 900 coins, max level 1, empty deck/collection) to backend
                                    ProfileSyncManager.syncProfileToBackend(new ProfileSyncManager.SyncCallback() {
                                        @Override
                                        public void onSuccess() {
                                            Gdx.app.log("ProfileSync", "Initial registration profile synced to backend.");
                                            proceedToGame();
                                        }

                                        @Override
                                        public void onFailed(String error) {
                                            Gdx.app.error("ProfileSync", "Failed to sync initial registration profile: " + error);
                                            // Proceed anyway since local preferences are set
                                            proceedToGame();
                                        }
                                    });
                                } else {
                                    // Login mode: load profile from backend to restore local state
                                    ProfileSyncManager.loadProfileFromBackend(new ProfileSyncManager.SyncCallback() {
                                        @Override
                                        public void onSuccess() {
                                            Gdx.app.log("ProfileSync", "Profile loaded successfully from backend.");
                                            proceedToGame();
                                        }

                                        @Override
                                        public void onFailed(String error) {
                                            statusLabel.setText("Gagal sync data: " + error);
                                            statusLabel.setColor(Color.RED);
                                        }
                                    });
                                }
                            }

                            @Override
                            public void onFailed(String errorMessage) {
                                SessionManager.logout(); // Clear JigsawCoin ID as well
                                statusLabel.setText("Backend: " + errorMessage);
                                statusLabel.setColor(Color.RED);
                            }
                        };

                        if (isRegisterMode) {
                            String email = emailField.getText().trim();
                            String username = usernameField.getText().trim();
                            String password = passwordField.getText();
                            NetworkClashAuthManager.register(email, password, username, localCb);
                        } else {
                            String email = emailField.getText().trim();
                            String password = passwordField.getText();
                            NetworkClashAuthManager.login(email, password, localCb);
                        }
                    }

                    @Override
                    public void onFailed(String err) {
                        statusLabel.setText(err);
                        statusLabel.setColor(Color.RED);
                    }
                };

                if (isRegisterMode) {
                    String email = emailField.getText().trim();
                    String username = usernameField.getText().trim();
                    String password = passwordField.getText();
                    String confirmPassword = confirmPasswordField.getText();

                    if (email.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                        statusLabel.setText("Semua field harus diisi!");
                        statusLabel.setColor(Color.RED);
                        return;
                    }

                    if (!password.equals(confirmPassword)) {
                        statusLabel.setText("Password konfirmasi tidak cocok!");
                        statusLabel.setColor(Color.RED);
                        return;
                    }

                    statusLabel.setText("Menghubungi server...");
                    statusLabel.setColor(Color.YELLOW);

                    JigsawCoinManager.register(email, username, password, cb);
                } else {
                    String email = emailField.getText().trim();
                    String password = passwordField.getText();

                    if (email.isEmpty() || password.isEmpty()) {
                        statusLabel.setText("Email & password tidak boleh kosong!");
                        statusLabel.setColor(Color.RED);
                        return;
                    }

                    statusLabel.setText("Menghubungi server...");
                    statusLabel.setColor(Color.YELLOW);

                    JigsawCoinManager.login(email, password, cb);
                }
            }
        });
    }

    /**
     * Mengatur ukuran dan tata letak posisi seluruh elemen secara absolut (X, Y)
     * tergantung dari mode login/register saat ini.
     */
    private void applyLayout() {
        float centerX = (popupWidth - fieldWidth) / 2f;

        // Tombol Close di pojok kanan atas
        closeBtn.setBounds(popupWidth - closeBtnWidth - 50f, popupHeight - closeBtnHeight - 50f, closeBtnWidth,
                closeBtnHeight);

        if (isRegisterMode) {
            // USERNAME Section
            usernameField.setVisible(true);
            usernameField.setBounds(centerX - 20f, 620f, fieldWidth, fieldHeight);

            // EMAIL Section
            emailField.setVisible(true);
            emailField.setBounds(centerX - 20f, 500f, fieldWidth, fieldHeight);

            // PASSWORD Section
            passwordField.setVisible(true);
            passwordField.setBounds(centerX - 20f, 380f, fieldWidth, fieldHeight);

            eyeIcon.setVisible(true);
            eyeIcon.setBounds(centerX - 20f + fieldWidth - eyeIconWidth - 35f,
                    380f + (fieldHeight - eyeIconHeight) / 2f, eyeIconWidth, eyeIconHeight);

            // CONFIRM PASSWORD Section
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setBounds(centerX - 20f, 260f, fieldWidth, fieldHeight);

            eyeIconConfirm.setVisible(true);
            eyeIconConfirm.setBounds(centerX - 20f + fieldWidth - eyeIconWidth - 35f,
                    260f + (fieldHeight - eyeIconHeight) / 2f, eyeIconWidth, eyeIconHeight);

            // Hapus/sembunyikan checkbox di register mode
            rememberCb.setVisible(false);

            actionBtnImg.setBounds(centerX, 150f, fieldWidth, fieldHeight);

            // Redirect button (Sign In)
            toggleBtn.setBounds(centerX + 485f, 100f, signinNormalTex.getWidth(),
                    signinNormalTex.getHeight());
            statusLabel.setBounds(centerX, 130f, fieldWidth, 20f);

        } else {
            // EMAIL Section
            emailField.setVisible(true);
            emailField.setBounds(centerX, 580f, fieldWidth, fieldHeight);

            // PASSWORD Section
            passwordField.setVisible(true);
            passwordField.setBounds(centerX, 440f, fieldWidth, fieldHeight);

            eyeIcon.setVisible(true);
            eyeIcon.setBounds(centerX + fieldWidth - eyeIconWidth - 35f,
                    440f + (fieldHeight - eyeIconHeight) / 2f, eyeIconWidth, eyeIconHeight);

            // Sembunyikan Username & Confirm Password Section saat Login
            usernameField.setVisible(false);
            confirmPasswordField.setVisible(false);
            eyeIconConfirm.setVisible(false);

            // Checkbox & Action Button
            rememberCb.setVisible(true);
            rememberCb.setBounds(centerX + 35f, 395f, checkboxWidth, checkboxHeight);
            actionBtnImg.setBounds(centerX, 230f, fieldWidth, fieldHeight);

            // Toggle Link Button (Sign up here)
            toggleBtn.setBounds(centerX + 440f, 145f, signupNormalTex.getWidth(), signupNormalTex.getHeight());
            statusLabel.setBounds(centerX, 330f, fieldWidth, 30f);
        }
    }

    private void initTextures() {
        Pixmap fallbackPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fallbackPix.setColor(Color.DARK_GRAY);
        fallbackPix.fill();
        Texture fallbackTex = new Texture(fallbackPix);
        fallbackPix.dispose();

        try {
            bgTex = new Texture(Gdx.files.internal("images/popup_auth_bg.png"));
        } catch (Exception e) {
            bgTex = fallbackTex;
        }
        try {
            registerBgTex = new Texture(Gdx.files.internal("images/popup_auth_register_bg.png"));
        } catch (Exception e) {
            registerBgTex = fallbackTex;
        }
        try {
            loginBtnTex = new Texture(Gdx.files.internal("images/btn_login_popup.png"));
        } catch (Exception e) {
            loginBtnTex = fallbackTex;
        }
        try {
            registerBtnTex = new Texture(Gdx.files.internal("images/btn_register_popup.png"));
        } catch (Exception e) {
            registerBtnTex = fallbackTex;
        }

        // Load Tekstur Baru (Teks Field, Mata, Checkbox)
        try {
            tfBgTex = new Texture(Gdx.files.internal("images/textfield_bg.png"));
        } catch (Exception e) {
            tfBgTex = fallbackTex;
        }
        try {
            eyeOpenTex = new Texture(Gdx.files.internal("images/eye_open.png"));
        } catch (Exception e) {
            eyeOpenTex = fallbackTex;
        }
        try {
            eyeClosedTex = new Texture(Gdx.files.internal("images/eye_closed.png"));
        } catch (Exception e) {
            eyeClosedTex = fallbackTex;
        }
        try {
            cbOnTex = new Texture(Gdx.files.internal("images/checkbox_on.png"));
        } catch (Exception e) {
            cbOnTex = fallbackTex;
        }
        try {
            cbOffTex = new Texture(Gdx.files.internal("images/checkbox_off.png"));
        } catch (Exception e) {
            cbOffTex = fallbackTex;
        }

        try {
            signupNormalTex = new Texture(Gdx.files.internal("images/btn_auth_signup_normal.png"));
        } catch (Exception e) {
            signupNormalTex = fallbackTex;
        }
        try {
            signupHoverTex = new Texture(Gdx.files.internal("images/btn_auth_signup_hover.png"));
        } catch (Exception e) {
            signupHoverTex = fallbackTex;
        }
        try {
            signinNormalTex = new Texture(Gdx.files.internal("images/btn_auth_signin_normal.png"));
        } catch (Exception e) {
            signinNormalTex = fallbackTex;
        }
        try {
            signinHoverTex = new Texture(Gdx.files.internal("images/btn_auth_signin_hover.png"));
        } catch (Exception e) {
            signinHoverTex = fallbackTex;
        }
    }

    private Image dimOverlay;
    private Texture dimOverlayTex;

    private void dismiss() {
        if (dimOverlay != null) {
            dimOverlay.addAction(Actions.sequence(
                Actions.fadeOut(0.2f),
                Actions.removeActor(),
                Actions.run(() -> {
                    if (dimOverlayTex != null) {
                        dimOverlayTex.dispose();
                    }
                })
            ));
        }
        addAction(Actions.sequence(
                Actions.parallel(Actions.fadeOut(0.2f), Actions.scaleTo(0.8f, 0.8f, 0.2f, Interpolation.pow2In)),
                Actions.removeActor()));
    }

    private void proceedToGame() {
        statusLabel.setText("Autentikasi Berhasil!");
        statusLabel.setColor(Color.GREEN);

        addAction(Actions.sequence(
                Actions.delay(1.5f),
                Actions.run(() -> {
                    dismiss();
                    game.setScreen(new MainMenuScreen(game));
                })));
    }

    public void showCentered() {
        float sw = parentStage.getWidth();
        float sh = parentStage.getHeight();

        Pixmap dimPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        dimPix.setColor(new Color(0f, 0f, 0f, 0.7f));
        dimPix.fill();
        dimOverlayTex = new Texture(dimPix);
        dimPix.dispose();

        dimOverlay = new Image(dimOverlayTex);
        dimOverlay.setSize(sw, sh);
        dimOverlay.getColor().a = 0f;
        dimOverlay.addAction(Actions.fadeIn(0.2f));
        dimOverlay.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return true;
            }
        });

        parentStage.addActor(dimOverlay);
        setPosition((sw - getWidth()) / 2f, (sh - getHeight()) / 2f);
        parentStage.addActor(this);
    }

    private Skin buildMinimalSkin() {
        Skin skin = new Skin();

        com.badlogic.gdx.graphics.g2d.BitmapFont font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        font.getData().setScale(fontScaleDefault);
        skin.add("default", font);

        com.badlogic.gdx.graphics.g2d.BitmapFont titleFont = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        titleFont.getData().setScale(fontScaleTitle);
        skin.add("title", titleFont);

        // Subtitle font & Field label font
        com.badlogic.gdx.graphics.g2d.BitmapFont subtitleFont = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        subtitleFont.getData().setScale(fontScaleDefault * 0.9f);
        skin.add("subtitle", subtitleFont);

        Label.LabelStyle ls = new Label.LabelStyle(font, Color.WHITE);
        skin.add("default", ls);

        Label.LabelStyle titleLs = new Label.LabelStyle(titleFont, Color.WHITE);
        skin.add("title", titleLs);

        Label.LabelStyle subtitleLs = new Label.LabelStyle(subtitleFont, Color.LIGHT_GRAY);
        skin.add("subtitle", subtitleLs);

        Label.LabelStyle fieldLabelLs = new Label.LabelStyle(subtitleFont, Color.GRAY);
        skin.add("field_label", fieldLabelLs);

        TextField.TextFieldStyle tfs = new TextField.TextFieldStyle();
        tfs.font = font;
        tfs.fontColor = Color.WHITE;
        tfs.messageFontColor = Color.LIGHT_GRAY;

        TextureRegionDrawable tfDrawable = new TextureRegionDrawable(tfBgTex);
        tfDrawable.setLeftWidth(40f);
        tfDrawable.setRightWidth(70f);
        tfs.background = tfDrawable;

        Pixmap cursorPix = new Pixmap(2, 20, Pixmap.Format.RGBA8888);
        cursorPix.setColor(Color.CYAN);
        cursorPix.fill();
        tfs.cursor = new TextureRegionDrawable(new Texture(cursorPix));
        cursorPix.dispose();

        skin.add("default", tfs);

        // Style tombol link
        TextButton.TextButtonStyle linkStyle = new TextButton.TextButtonStyle();
        linkStyle.font = font;
        linkStyle.fontColor = new Color(0.5f, 0.8f, 1f, 1f);
        skin.add("link", linkStyle);

        // Style close (X)
        TextButton.TextButtonStyle closeStyle = new TextButton.TextButtonStyle();
        closeStyle.font = font;
        closeStyle.fontColor = Color.RED;
        skin.add("default", closeStyle);

        return skin;
    }
}
