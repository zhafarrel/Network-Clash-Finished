package com.NCFrontend.ui;

import com.NCFrontend.models.BaseCard;
import com.NCFrontend.models.ProgramData;
import com.NCFrontend.models.ScriptData;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.math.Matrix4;

public class CardActor extends Group {
    private BaseCard data;
    private Image illustration;
    private Image cardBack; // TAMBAHAN: Menyimpan gambar bagian belakang kartu
    private BitmapFont font;

    public Texture illustrationTexture; // Dibutuhkan untuk UI Popup Inspect

    private static Texture executeBtnTex;
    private static Texture swordIcon;
    private static Texture heartIcon;
    private static Texture cardBackTex; // TAMBAHAN: Tekstur belakang kartu

    public boolean isFaceUp = true;
    public boolean isFlooped = false;
    public boolean isOnBoard = false;
    public boolean isStunned = false;
    public boolean isSilenced = false;
    public boolean isStealthed = false; // Level 3 OMEGA: Shadow Protocol - tidak bisa diserang 1 giliran
    public boolean isLockedDown = false; // Level 5 OMEGA: System Lockdown - tidak bisa menyerang 1 giliran
    /** Jika true, live stat (ATK/HP) ditampilkan DI BAWAH kartu agar tidak terpotong viewport. */
    public boolean isEnemyCard = false;

    public CardActor(BaseCard data, Texture illustrationTex) {
        this.data = data;
        this.illustrationTexture = illustrationTex;

        this.setSize(210, 300);
        this.setOrigin(getWidth() / 2f, getHeight() / 2f);

        // --- INISIALISASI TEKSTUR & IKON ---
        if (executeBtnTex == null) {
            Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pix.setColor(Color.ORANGE);
            pix.fill();
            executeBtnTex = new Texture(pix);
            pix.dispose();
        }

        if (swordIcon == null) {
            try {
                swordIcon = new Texture(Gdx.files.internal("images/sword.png"));
            } catch (Exception e) {
                Pixmap pix = new Pixmap(40, 40, Pixmap.Format.RGBA8888);
                pix.setColor(Color.LIGHT_GRAY);
                pix.fill();
                swordIcon = new Texture(pix);
                pix.dispose();
            }
        }

        if (heartIcon == null) {
            try {
                heartIcon = new Texture(Gdx.files.internal("images/heart.png"));
            } catch (Exception e) {
                Pixmap pix = new Pixmap(40, 40, Pixmap.Format.RGBA8888);
                pix.setColor(Color.FIREBRICK);
                pix.fill();
                heartIcon = new Texture(pix);
                pix.dispose();
            }
        }

        // --- INIT BAGIAN BELAKANG KARTU ---
        if (cardBackTex == null) {
            try {
                // Pastikan nama filenya "Backside.png"
                cardBackTex = new Texture(Gdx.files.internal("images/Backside.png"));
            } catch (Exception e) {
                Pixmap pix = new Pixmap((int) getWidth(), (int) getHeight(), Pixmap.Format.RGBA8888);
                pix.setColor(Color.DARK_GRAY);
                pix.fill();
                cardBackTex = new Texture(pix);
                pix.dispose();
            }
        }
        // ------------------------------------

        illustration = new Image(illustrationTex);
        illustration.setSize(getWidth(), getHeight());
        illustration.setColor(1f, 1f, 1f, 1f);
        illustration.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        this.addActor(illustration);

        // TAMBAHKAN GAMBAR BACKSIDE KE DALAM GROUP
        cardBack = new Image(cardBackTex);
        cardBack.setSize(getWidth(), getHeight());
        cardBack.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        this.addActor(cardBack);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/cyber.otf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();

        parameter.size = 10;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 1.2f;
        parameter.borderColor = Color.BLACK;
        parameter.shadowOffsetX = 2;
        parameter.shadowOffsetY = 2;
        parameter.shadowColor = new Color(0, 1, 1, 0.5f);

        this.font = generator.generateFont(parameter);
        generator.dispose();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        // --- LOGIKA VISIBILITAS KARTU ---
        // Jika telungkup (isFaceUp = false), sembunyikan gambar asli dan munculkan
        // Backside!
        if (!isFaceUp) {
            illustration.setVisible(false);
            cardBack.setVisible(true);
        } else {
            illustration.setVisible(true);
            cardBack.setVisible(false);
        }

        Color oldBatchColor = batch.getColor();
        batch.setColor(1f, 1f, 1f, this.getColor().a * parentAlpha);

        super.draw(batch, parentAlpha);

        batch.setColor(oldBatchColor);

        // Jika kartu sedang telungkup, jangan gambar teks apapun di atasnya!
        if (!isFaceUp)
            return;

        batch.flush();
        Matrix4 oldMatrix = batch.getTransformMatrix().cpy();

        Matrix4 newMatrix = new Matrix4(oldMatrix);
        newMatrix.translate(getX() + getOriginX(), getY() + getOriginY(), 0);
        newMatrix.scale(getScaleX(), getScaleY(), 1.0f);
        newMatrix.rotate(0, 0, 1, getRotation());
        newMatrix.translate(-getOriginX(), -getOriginY(), 0);
        batch.setTransformMatrix(newMatrix);

        float w = getWidth();
        float h = getHeight();

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        try {
            // A. RAM COST
            font.getData().setScale(1.1f);
            font.setColor(Color.CYAN);
            font.draw(batch, String.valueOf(data.ramCost), 6, h - 28, 40, Align.center, false);

            // B. TIPE KARTU
            String cardType = "UNKNOWN";
            if (data instanceof ScriptData) {
                cardType = "SCRIPT";
            } else {
                if (data.faction != null && data.faction.equalsIgnoreCase("OMEGA")) {
                    cardType = "MALWARE";
                } else {
                    cardType = "PROGRAM";
                }
            }

            font.setColor(Color.LIGHT_GRAY);
            font.getData().setScale(0.85f);
            font.draw(batch, cardType, 0, h - 25, w, Align.center, false);

            // C. NAMA KARTU
            font.setColor(Color.YELLOW);
            String cardNameUpper = data.name != null ? data.name.toUpperCase() : "";

            // Kecilkan font untuk nama-nama yang terlalu panjang
            if (cardNameUpper.equals("INTRUSION DETECTION SYSTEM") ||
                    cardNameUpper.equals("REVERSE PROXY SHIELD") ||
                    cardNameUpper.equals("TRACEROUTE SENTINEL") ||
                    cardNameUpper.equals("DEEP PACKET INSPECTION") ||
                    cardNameUpper.equals("SYSTEM ADMIN AVATAR") ||
                    cardNameUpper.equals("EMERGENCY PATCH UNIT") ||
                    cardNameUpper.equals("EMERGENCY PACKET UNIT") ||
                    cardNameUpper.equals("PACKET SNIFFER HOUND") ||
                    cardNameUpper.equals("SANDBOX ENVIRONMENT") ||
                    cardNameUpper.equals("ADVANCED PERSISTENT THREAT")) {
                font.getData().setScale(0.8f);
            } else {
                font.getData().setScale(1.0f);
            }
            font.draw(batch, cardNameUpper, 0, 115, w, Align.center, false);

            // D. DESKRIPSI
            font.setColor(Color.WHITE);
            String desc = data.description;
            if (desc != null && !desc.isEmpty()) {
                // Skala dinamis untuk deskripsi: Makin panjang, makin kecil agar tidak keluar
                // dari box
                if (desc.length() >= 85) {
                    font.getData().setScale(0.85f);
                } else if (desc.length() >= 50) {
                    font.getData().setScale(0.95f);
                } else {
                    font.getData().setScale(1.15f);
                }

                // Mulai render dari y=95 agar space lebih luas, lebar dilebarkan ke ujung
                // (w-20)
                font.draw(batch, desc, 10, 85, w - 20, Align.center, true);
            }

            // E. VISUAL TOMBOL EXECUTE
            boolean hasExecute = desc != null && desc.toUpperCase().contains("EXECUTE");
            if (isOnBoard && hasExecute && !isFlooped) {
                float btnW = 100;
                float btnH = 26;
                float btnX = (w - btnW) / 2f;
                float btnY = 65;

                batch.setColor(Color.WHITE);
                batch.draw(executeBtnTex, btnX, btnY, btnW, btnH);

                font.getData().setScale(0.8f);
                font.setColor(Color.BLACK);
                font.draw(batch, "EXECUTE", 0, btnY + 20, w, Align.center, false);
            }

            // F. STATISTIK ATK & HP (SAAT KARTU DI TANGAN)
            int atk = -1, hp = -1;
            boolean hasStats = false;

            if (data instanceof ProgramData) {
                atk = ((ProgramData) data).atk;
                hp = ((ProgramData) data).hp;
                hasStats = true;
            } else if (data.getClass().getSimpleName().equals("MalwareData")) {
                try {
                    atk = (int) data.getClass().getField("atk").get(data);
                    hp = (int) data.getClass().getField("hp").get(data);
                    hasStats = true;
                } catch (Exception e) {
                }
            }

            if (hasStats) {
                font.getData().setScale(1.2f);

                // ATK
                font.setColor(Color.ORANGE);
                font.draw(batch, String.valueOf(atk), 0, 38, 50, Align.center, false);

                // HP
                font.setColor(Color.LIME);
                font.draw(batch, String.valueOf(hp), w - 50, 38, 50, Align.center, false);

                // G. LIVE STAT saat di arena — DALAM batas kartu (tidak nabrak lane sebelah)
                if (isOnBoard) {
                    font.getData().setScale(2.8f);

                    if (isEnemyCard) {
                        // ---- MUSUH: strip DI BAWAH kartu ----
                        batch.setColor(0f, 0f, 0f, 0.72f);
                        batch.draw(executeBtnTex, 0, 0, w, 70);
                        batch.setColor(Color.WHITE);

                        // Sword icon (ATK)
                        batch.draw(swordIcon, 6, 7, 46, 46);
                        // Nilai ATK
                        font.setColor(new Color(1f, 0.65f, 0.1f, 1f));
                        font.draw(batch, String.valueOf(atk), 57, 54, 55, Align.left, false);
                        // Nilai HP
                        font.setColor(Color.LIME);
                        font.draw(batch, String.valueOf(hp), w - 107, 54, 55, Align.right, false);
                        // Heart icon (HP)
                        batch.setColor(Color.WHITE);
                        batch.draw(heartIcon, w - 57, 7, 46, 46);

                    } else {
                        // ---- PEMAIN: strip DI ATAS kartu ----
                        batch.setColor(0f, 0f, 0f, 0.72f);
                        batch.draw(executeBtnTex, 0, h - 70, w, 70);
                        batch.setColor(Color.WHITE);

                        // Sword icon (ATK)
                        batch.draw(swordIcon, 6, h - 63, 46, 46);
                        // Nilai ATK
                        font.setColor(new Color(1f, 0.65f, 0.1f, 1f));
                        font.draw(batch, String.valueOf(atk), 57, h - 16, 55, Align.left, false);
                        // Nilai HP
                        font.setColor(Color.LIME);
                        font.draw(batch, String.valueOf(hp), w - 107, h - 16, 55, Align.right, false);
                        // Heart icon (HP)
                        batch.setColor(Color.WHITE);
                        batch.draw(heartIcon, w - 57, h - 63, 46, 46);
                    }
                }
            }

        } finally {
            font.getData().setScale(oldScaleX, oldScaleY);
        }

        batch.flush();
        batch.setTransformMatrix(oldMatrix);
    }

    public BaseCard getData() {
        return data;
    }
}
