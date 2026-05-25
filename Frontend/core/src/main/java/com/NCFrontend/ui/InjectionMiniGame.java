package com.NCFrontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public class InjectionMiniGame extends Group {
    private Image hitZone, critZone, cursorImage;
    private boolean isStopped = false;
    private Runnable onComplete;
    private int finalDamageMultiplier = 1;

    // Semua Tekstur yang dibutuhkan
    private Texture mainPopupTex, barBaseTex, hitTex, critTex, cursorTex, dimTex, barOverlayTex;

    public InjectionMiniGame(int atk, boolean hasEnemy, boolean isPlayerAttacking, Runnable onComplete) {
        this.onComplete = onComplete;
        this.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // --- 1. BACKGROUND GELAP FULLSCREEN ---
        dimTex = createColorTexture(new Color(0, 0, 0, 0.7f));
        Image bgScreen = new Image(dimTex);
        bgScreen.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        bgScreen.setPosition(0, 0);
        addActor(bgScreen);

        // --- 2. LOAD SEMUA CUSTOM ASSETS ---
        try {
            // Gambar Layar Besar 1600x600
            mainPopupTex = new Texture(Gdx.files.internal("images/injection_main_frame.png"));

            // Komponen Bar (Yang sudah sempurna sebelumnya)
            barBaseTex = new Texture(Gdx.files.internal("images/injection_bar_bg.png"));
            hitTex = new Texture(Gdx.files.internal("images/injection_zone_success.png"));
            critTex = new Texture(Gdx.files.internal("images/injection_zone_critical.png"));
            cursorTex = new Texture(Gdx.files.internal("images/injection_cursor.png"));

            // Bingkai besi dinamis (Merah/Hijau)
            if (hasEnemy) {
                barOverlayTex = new Texture(Gdx.files.internal("images/injection_bar_frame_red.png"));
            } else {
                barOverlayTex = new Texture(Gdx.files.internal("images/injection_bar_frame_green.png"));
            }
        } catch (Exception e) {
            Gdx.app.error("InjectionGame", "Gagal memuat gambar PNG! Pastikan semua file tersedia.");
        }

        // --- 3. KONFIGURASI UKURAN ---
        // Ukuran Jendela Utama (Scaled dari 1600x600 ke 960x360 agar pas di layar)
        float popupW = 1600f;
        float popupH = 600f;

        // Ukuran Bar di dalam jendela (Dikecilkan sedikit agar muat di dalam frame)
        float barW = 800f;
        float barH = 133f;
        float barPaddingX = 22f; // Jarak aman besi kiri/kanan

        // --- 4. PEMBUATAN GRUP UTAMA (POPUP) ---
        Group popupGroup = new Group();
        popupGroup.setSize(popupW, popupH);
        // Letakkan popup persis di tengah layar
        popupGroup.setPosition((getWidth() - popupW) / 2f, (getHeight() - popupH) / 2f);
        addActor(popupGroup);

        // 4a. Tambahkan Gambar Popup (Layar 1600x600)
        if (mainPopupTex != null) {
            Image popupBg = new Image(mainPopupTex);
            popupBg.setSize(popupW, popupH);
            popupGroup.addActor(popupBg);
        }

        // --- 5. PEMBUATAN GRUP BAR (DI DALAM POPUP) ---
        Group barGroup = new Group();
        barGroup.setSize(barW, barH);
        // Posisi bar di-center secara horizontal di dalam popup, dan ditaruh di bawah teks (Y=60)
        barGroup.setPosition((popupW - barW) / 2f, 170f);
        popupGroup.addActor(barGroup);

        // 5a. Dasar Merah (Layer 0)
        if (barBaseTex != null) {
            Image baseBar = new Image(barBaseTex);
            baseBar.setSize(barW, barH);
            barGroup.addActor(baseBar);
        }

        // --- LOGIKA UKURAN ZONA DINAMIS ---
        float hitWidth = isPlayerAttacking ? 280f : 160f;
        float critWidth = isPlayerAttacking ? 80f : 55f;

        // 5b. Zona Hijau (Layer 1) - Dipotong dari tengah agar bingkainya hilang
        if (hitTex != null) {
            TextureRegion hitRegion = new TextureRegion(hitTex, 445, 0, 10, 150);
            hitZone = new Image(hitRegion);
            hitZone.setSize(hitWidth, barH);
            barGroup.addActor(hitZone);
        }

        // 5c. Zona Biru (Layer 2)
        if (critTex != null) {
            TextureRegion critRegion = new TextureRegion(critTex, 445, 0, 10, 150);
            critZone = new Image(critRegion);
            critZone.setSize(critWidth, barH);
            barGroup.addActor(critZone);
        }

        // 5d. Pengacakan Posisi Zona
        if (hitZone != null && critZone != null) {
            if (hasEnemy) {
                float randomX = MathUtils.random(barPaddingX, barW - hitWidth - barPaddingX);
                hitZone.setPosition(randomX, 0);
                critZone.setPosition(randomX + (hitWidth / 2f) - (critWidth / 2f), 0);
            } else {
                float innerW = barW - (barPaddingX * 2);
                hitZone.setSize(innerW, barH);
                hitZone.setPosition(barPaddingX, 0);

                float randomX = MathUtils.random(barPaddingX, barW - critWidth - barPaddingX);
                critZone.setPosition(randomX, 0);
            }
        }

        // 5e. Bingkai Besi Logam (Layer 3 - Selalu menutupi zona)
        if (barOverlayTex != null) {
            Image barOverlay = new Image(barOverlayTex);
            barOverlay.setSize(barW, barH);
            barGroup.addActor(barOverlay);
        }

        // 5f. Kursor Jarum (Layer 4)
        if (cursorTex != null) {
            cursorImage = new Image(cursorTex);
            float cursorW = 45f;
            float cursorH = barH + 30f; // Menonjol atas bawah
            cursorImage.setSize(cursorW, cursorH);

            float cursorOffsetY = (barH - cursorH) / 2f;
            cursorImage.setPosition(barPaddingX, cursorOffsetY);
            barGroup.addActor(cursorImage);

            // Animasi bolak-balik (Max 3 kali)
            float baseDuration = Math.max(0.2f, 1.2f - (atk * 0.1f));
            float duration = isPlayerAttacking ? baseDuration : baseDuration / 2f;
            cursorImage.addAction(Actions.sequence(
                Actions.repeat(3, Actions.sequence(
                    Actions.moveTo(barW - barPaddingX - cursorW, cursorOffsetY, duration, Interpolation.sine),
                    Actions.moveTo(barPaddingX, cursorOffsetY, duration, Interpolation.sine)
                )),
                Actions.run(() -> {
                    if (!isStopped) {
                        forceMiss();
                    }
                })
            ));
        }

        // Delay kecil agar klik dari aksi sebelumnya (saat memanggil mini-game) tidak langsung menghentikan jarum
        this.addAction(Actions.sequence(Actions.delay(0.1f), Actions.run(() -> canClick = true)));
    }

    private boolean canClick = false;

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!isStopped && canClick) {
            // Deteksi Space atau Klik/Sentuh di mana saja
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.SPACE) || Gdx.input.justTouched()) {
                inject();
            }
        }
    }

    private void inject() {
        if (isStopped) return;
        isStopped = true;
        if (cursorImage != null) {
            cursorImage.clearActions();
            float cursorCenter = cursorImage.getX() + (cursorImage.getWidth() / 2f);

            if (critZone != null && cursorCenter >= critZone.getX() && cursorCenter <= critZone.getX() + critZone.getWidth()) {
                finalDamageMultiplier = 2;
                Gdx.app.log("Injection", "CRITICAL HIT!");
            }
            else if (hitZone != null && cursorCenter >= hitZone.getX() && cursorCenter <= hitZone.getX() + hitZone.getWidth()) {
                finalDamageMultiplier = 1;
                Gdx.app.log("Injection", "GOOD HIT!");
            }
            else {
                finalDamageMultiplier = 0;
                Gdx.app.log("Injection", "MISS / FAILED!");
            }
        }
        finishGame();
    }

    private void forceMiss() {
        if (isStopped) return;
        isStopped = true;
        if (cursorImage != null) cursorImage.clearActions();
        finalDamageMultiplier = 0;
        Gdx.app.log("Injection", "TIMEOUT / MISS (LEBIH DARI 3 KALI)!");
        finishGame();
    }

    private void finishGame() {
        this.addAction(Actions.sequence(
            Actions.delay(0.6f),
            Actions.fadeOut(0.2f),
            Actions.run(() -> {
                if (onComplete != null) onComplete.run();
                disposeAssets();
                this.remove();
            })
        ));
    }

    private Texture createColorTexture(Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    private void disposeAssets() {
        if (mainPopupTex != null) mainPopupTex.dispose();
        if (barBaseTex != null) barBaseTex.dispose();
        if (barOverlayTex != null) barOverlayTex.dispose();
        if (hitTex != null) hitTex.dispose();
        if (critTex != null) critTex.dispose();
        if (cursorTex != null) cursorTex.dispose();
        if (dimTex != null) dimTex.dispose();
    }

    public int getFinalDamageMultiplier() {
        return finalDamageMultiplier;
    }
}
