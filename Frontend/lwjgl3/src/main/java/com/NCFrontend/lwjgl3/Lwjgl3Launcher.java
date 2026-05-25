package com.NCFrontend.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.NCFrontend.Main;
import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return; // Membantu support macOS dan Windows
        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new Main(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();

        // 1. Judul Jendela Game
        configuration.setTitle("NetworkClashFrontend");

        // 2. Pengaturan Performa
        configuration.useVsync(true); // Menghindari screen tearing
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);

        // 3. Pengaturan Resolusi Layar / Fullscreen berdasarkan Preferences (Default: Fullscreen)
        boolean fullscreen = true;
        try {
            File prefFile = new File(System.getProperty("user.home") + "/.prefs/NetworkClashSettings");
            if (prefFile.exists()) {
                Properties props = new Properties();
                try (FileInputStream in = new FileInputStream(prefFile)) {
                    props.loadFromXML(in);
                }
                String val = props.getProperty("fullscreen");
                if (val != null) {
                    fullscreen = Boolean.parseBoolean(val);
                }
            }
        } catch (Exception e) {
            fullscreen = true;
        }

        if (fullscreen) {
            configuration.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
        } else {
            configuration.setWindowedMode(1280, 720);
            // Agar pemain tidak bisa merubah ukuran jendela secara sembarang yang bisa merusak layout UI
            configuration.setResizable(false);
        }

        configuration.setWindowIcon(
            "images/icon_128.png",
            "images/icon_64.png",
            "images/icon_32.png",
            "images/icon_16.png"
        );


        return configuration;
    }
}
