package com.NCFrontend;

import com.NCFrontend.managers.MyAssetManager;
import com.NCFrontend.screens.MainMenuScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Main extends Game {
    public SpriteBatch batch;
    private MyAssetManager assetManager;

    @Override
    public void create() {
        batch = new SpriteBatch();
        assetManager = MyAssetManager.getInstance();

        // Jika pemain tidak mengaktifkan 'Remember Me', hapus sesi saat aplikasi baru dibuka.
        // Karena defaultnya false (untuk instalasi baru), ini juga menjamin pemain baru mulai dalam keadaan logout.
        if (!com.NCFrontend.managers.SessionManager.isRememberMe()) {
            com.NCFrontend.managers.SessionManager.logout();
        }

        // Selalu buka MainMenuScreen pertama kali saat game dinyalakan
        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        // Tetap gunakan super.render() agar Screen yang aktif saat ini dipanggil method render-nya
        super.render();
    }

    @Override
    public void dispose() {
        // Bersihkan resource saat game ditutup
        if (batch != null)
            batch.dispose();
        if (assetManager != null)
            assetManager.dispose();

        // Pastikan screen yang aktif juga di-dispose
        if (getScreen() != null)
            getScreen().dispose();
    }
}
