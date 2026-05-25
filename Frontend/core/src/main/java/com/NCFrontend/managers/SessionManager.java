package com.NCFrontend.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class SessionManager {
    // Nama file penyimpanan di dalam memori perangkat
    private static final String PREF_NAME = "NetworkClash_JCSession";
    private static final String KEY_USER_ID = "global_user_id";
    private static final String KEY_LOCAL_USER_ID = "local_user_id";
    private static final String KEY_REMEMBER_ME = "remember_me";

    /**
     * Menyimpan preferensi Remember Me
     */
    public static void setRememberMe(boolean rememberMe) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putBoolean(KEY_REMEMBER_ME, rememberMe);
        prefs.flush();
    }

    /**
     * Mengecek apakah pemain mengaktifkan Remember Me
     */
    public static boolean isRememberMe() {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        return prefs.getBoolean(KEY_REMEMBER_ME, false); // Default false jika baru download
    }

    /**
     * Menyimpan ID setelah pemain berhasil login atau register
     */
    public static void saveUserId(String userId) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putString(KEY_USER_ID, userId);
        prefs.flush(); // WAJIB dipanggil agar tersimpan secara permanen di disk
    }

    /**
     * Mengambil ID pemain (misalnya untuk digunakan saat tarik Gacha)
     */
    public static String getUserId() {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        return prefs.getString(KEY_USER_ID, null);
    }

    /**
     * Menyimpan ID backend lokal
     */
    public static void saveLocalUserId(String localUserId) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putString(KEY_LOCAL_USER_ID, localUserId);
        prefs.flush();
    }

    /**
     * Mengambil ID backend lokal
     */
    public static String getLocalUserId() {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        return prefs.getString(KEY_LOCAL_USER_ID, null);
    }

    /**
     * Logout (Menghapus data sesi pemain dari perangkat)
     */
    public static void logout() {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.remove(KEY_USER_ID);
        prefs.remove(KEY_LOCAL_USER_ID);
        prefs.flush();
    }

    /**
     * Mengecek apakah pemain sedang dalam keadaan login atau tidak
     */
    public static boolean isLoggedIn() {
        return getUserId() != null; // Mengembalikan true jika ID ada isinya
    }
}
