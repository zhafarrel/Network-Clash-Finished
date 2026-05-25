package com.NCFrontend.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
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
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;

public class SettingsPopup {

    private Stage stage;
    private Runnable onClose;
    private Preferences prefs;

    private Texture popupBgTex;
    private Texture popupApplyBtnTex;
    private Texture dimOverlayTex;

    public SettingsPopup(Stage stage, Runnable onClose) {
        this.stage = stage;
        this.onClose = onClose;

        Pixmap fallbackPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        fallbackPix.setColor(Color.DARK_GRAY);
        fallbackPix.fill();
        Texture fallbackTex = new Texture(fallbackPix);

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
        fallbackPix.dispose();
    }

    public void show() {
        prefs = Gdx.app.getPreferences("NetworkClashSettings");
        float bgmVolume = prefs.getFloat("bgm_volume", 0.6f);
        float sfxVolume = prefs.getFloat("sfx_volume", 1.0f);
        boolean isFullscreen = prefs.getBoolean("fullscreen", true);

        Pixmap dimPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        dimPix.setColor(new Color(0f, 0f, 0f, 0.7f));
        dimPix.fill();
        dimOverlayTex = new Texture(dimPix);
        dimPix.dispose();

        final Image dimOverlay = new Image(dimOverlayTex);
        dimOverlay.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        dimOverlay.getColor().a = 0f;
        dimOverlay.addAction(Actions.fadeIn(0.2f));
        dimOverlay.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return true;
            }
        });

        final Group popupGroup = new Group();

        float popupW = 850f;
        float popupH = 550f;

        popupGroup.setSize(popupW, popupH);
        popupGroup.setOrigin(Align.center);
        popupGroup.setPosition((Gdx.graphics.getWidth() - popupW) / 2f, (Gdx.graphics.getHeight() - popupH) / 2f);

        Image bgImg = new Image(popupBgTex);
        bgImg.setSize(popupW, popupH);
        popupGroup.addActor(bgImg);

        BitmapFont font = new BitmapFont();
        font.getData().setScale(1.3f);
        TextButton.TextButtonStyle toggleStyle = new TextButton.TextButtonStyle();
        toggleStyle.font = font;
        toggleStyle.overFontColor = Color.WHITE;
        Pixmap transPix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        transPix.setColor(Color.CLEAR);
        transPix.fill();
        toggleStyle.up = new TextureRegionDrawable(new Texture(transPix));
        transPix.dispose();

        // SLIDER STYLE
        Pixmap bgPix = new Pixmap(250, 10, Pixmap.Format.RGBA8888);
        bgPix.setColor(Color.DARK_GRAY);
        bgPix.fill();
        TextureRegionDrawable bgDraw = new TextureRegionDrawable(new Texture(bgPix));
        bgPix.dispose();

        Pixmap knobPix = new Pixmap(15, 30, Pixmap.Format.RGBA8888);
        knobPix.setColor(Color.CYAN);
        knobPix.fill();
        TextureRegionDrawable knobDraw = new TextureRegionDrawable(new Texture(knobPix));
        knobPix.dispose();

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle(bgDraw, knobDraw);

        // BGM Slider
        final Slider sliderBgm = new Slider(0f, 1f, 0.05f, false, sliderStyle);
        sliderBgm.setValue(bgmVolume);
        sliderBgm.setSize(250, 30);
        sliderBgm.setPosition(580, 360);
        
        final Label bgmValLabel = new Label(String.format("%.0f%%", bgmVolume * 100), new Label.LabelStyle(font, Color.CYAN));
        bgmValLabel.setPosition(500, 365);
        
        sliderBgm.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = sliderBgm.getValue();
                bgmValLabel.setText(String.format("%.0f%%", val * 100));
                prefs.putFloat("bgm_volume", val);
                prefs.flush();
                AudioManager.getInstance().setBgmVolume(val);
            }
        });
        popupGroup.addActor(sliderBgm);
        popupGroup.addActor(bgmValLabel);

        // SFX Slider
        final Slider sliderSfx = new Slider(0f, 1f, 0.05f, false, sliderStyle);
        sliderSfx.setValue(sfxVolume);
        sliderSfx.setSize(250, 30);
        sliderSfx.setPosition(580, 280);
        
        final Label sfxValLabel = new Label(String.format("%.0f%%", sfxVolume * 100), new Label.LabelStyle(font, Color.CYAN));
        sfxValLabel.setPosition(500, 285);
        
        sliderSfx.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float val = sliderSfx.getValue();
                sfxValLabel.setText(String.format("%.0f%%", val * 100));
                prefs.putFloat("sfx_volume", val);
                prefs.flush();
                AudioManager.getInstance().setSfxVolume(val);
                if (!sliderSfx.isDragging()) AudioManager.getInstance().playClick();
            }
        });
        popupGroup.addActor(sliderSfx);
        popupGroup.addActor(sfxValLabel);

        TextButton btnDisplay = createToggleBtn(isFullscreen, toggleStyle, "DISPLAY", () -> {
            boolean newState = !prefs.getBoolean("fullscreen", true);
            prefs.putBoolean("fullscreen", newState);
            prefs.flush();
            if (newState)
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            else
                Gdx.graphics.setWindowedMode(1280, 720);
            return newState;
        });
        btnDisplay.setPosition(620, 200);
        popupGroup.addActor(btnDisplay);

        Image btnApply = new Image(popupApplyBtnTex);
        float btnApplyW = 480f;
        float btnApplyH = 80f;
        btnApply.setSize(btnApplyW, btnApplyH);
        btnApply.setOrigin(Align.center);
        btnApply.setPosition((popupW - btnApplyW) / 2f, 50);

        btnApply.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                btnApply.addAction(Actions.scaleTo(0.95f, 0.95f, 0.05f));
                AudioManager.getInstance().playClick();
                return true;
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                btnApply.addAction(Actions.scaleTo(1f, 1f, 0.1f));
                
                dimOverlay.addAction(Actions.sequence(
                        Actions.fadeOut(0.2f),
                        Actions.removeActor(),
                        Actions.run(() -> {
                            dimOverlayTex.dispose();
                            popupBgTex.dispose();
                            popupApplyBtnTex.dispose();
                        })
                ));

                popupGroup.addAction(Actions.sequence(
                        Actions.parallel(Actions.fadeOut(0.2f),
                                Actions.scaleTo(0.8f, 0.8f, 0.2f, Interpolation.pow2In)),
                        Actions.run(() -> {
                            if (onClose != null) onClose.run();
                        }),
                        Actions.removeActor()));
                super.touchUp(event, x, y, pointer, button);
            }
        });
        popupGroup.addActor(btnApply);

        popupGroup.setScale(0.7f);
        popupGroup.getColor().a = 0f;
        popupGroup.addAction(Actions.parallel(
                Actions.fadeIn(0.25f),
                Actions.scaleTo(1f, 1f, 0.4f, Interpolation.swingOut)));

        stage.addActor(dimOverlay);
        stage.addActor(popupGroup);
    }

    private interface ToggleAction {
        boolean onToggle();
    }

    private TextButton createToggleBtn(boolean initialState, TextButton.TextButtonStyle baseStyle, String type,
            ToggleAction action) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle(baseStyle);
        style.fontColor = initialState ? Color.CYAN : Color.DARK_GRAY;

        String onText = type.equals("DISPLAY") ? "[ FULLSCREEN ]" : "[ ENABLED ]";
        String offText = type.equals("DISPLAY") ? "[ WINDOWED ]" : "[ DISABLED ]";

        final TextButton btn = new TextButton(initialState ? onText : offText, style);

        btn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playClick();
                boolean newState = action.onToggle();
                btn.setText(newState ? onText : offText);
                btn.getStyle().fontColor = newState ? Color.CYAN : Color.DARK_GRAY;
            }
        });
        return btn;
    }
}
