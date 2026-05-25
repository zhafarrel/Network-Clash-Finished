package com.NCFrontend.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;
import com.NCFrontend.managers.SessionManager;

/**
 * GachaCollectionManager — Menyimpan dan membaca koleksi kartu
 * yang didapat dari gacha ke dalam Preferences (lokal).
 *
 * Format penyimpanan: CSV dari card ID, dipisahkan koma.
 * Contoh: "prog_01,malw_03,scpt_02"
 */
public class GachaCollectionManager {

    private static final String PREF_NAME = "NetworkClashGachaCollection";
    private static final String KEY_PREFIX = "collection_";

    private static String getCollectionKey(String faction) {
        String userId = SessionManager.getUserId();
        return KEY_PREFIX + faction.toLowerCase() + (userId != null ? "_" + userId : "");
    }

    private static String getFirstPullKey(String faction) {
        String userId = SessionManager.getUserId();
        return KEY_FIRST_PULL_PREFIX + faction.toLowerCase() + (userId != null ? "_" + userId : "");
    }

    private static String getPityKey(String faction) {
        String userId = SessionManager.getUserId();
        return KEY_PITY_PREFIX + faction.toLowerCase() + (userId != null ? "_" + userId : "");
    }

    /**
     * Menambahkan satu kartu ke koleksi gacha pemain.
     *
     * @param faction "Sysadmin" atau "OMEGA"
     * @param cardId  ID kartu yang didapat (misal: "prog_01")
     */
    public static void addCard(String faction, String cardId) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String key = getCollectionKey(faction);
        String existing = prefs.getString(key, "");

        String updated = existing.isEmpty() ? cardId : existing + "," + cardId;
        prefs.putString(key, updated);
        prefs.flush();
    }

    /**
     * Menambahkan banyak kartu ke koleksi sekaligus (hasil 10x pull).
     *
     * @param faction "Sysadmin" atau "OMEGA"
     * @param cardIds Array berisi ID kartu
     */
    public static void addCards(String faction, Array<String> cardIds) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String key = getCollectionKey(faction);
        String existing = prefs.getString(key, "");

        StringBuilder sb = new StringBuilder(existing);
        for (String id : cardIds) {
            if (sb.length() > 0) sb.append(",");
            sb.append(id);
        }

        prefs.putString(key, sb.toString());
        prefs.flush();
    }

    /**
     * Mengambil seluruh koleksi kartu gacha untuk faction tertentu.
     *
     * @param faction "Sysadmin" atau "OMEGA"
     * @return Array berisi ID kartu yang sudah dimiliki
     */
    public static Array<String> getCollection(String faction) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String key = getCollectionKey(faction);
        String stored = prefs.getString(key, "");

        Array<String> result = new Array<>();
        if (!stored.isEmpty()) {
            String[] parts = stored.split(",");
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    result.add(trimmed);
                }
            }
        }
        return result;
    }

    /**
     * Menghitung jumlah kartu yang sudah dimiliki.
     *
     * @param faction "Sysadmin" atau "OMEGA"
     * @return jumlah kartu
     */
    public static int getCollectionCount(String faction) {
        return getCollection(faction).size;
    }

    /**
     * Menghapus seluruh koleksi gacha (untuk testing atau reset).
     * Juga mereset flag starter pack pull pertama.
     *
     * @param faction "Sysadmin" atau "OMEGA"
     */
    public static void clearCollection(String faction) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.remove(getCollectionKey(faction));
        prefs.remove(getFirstPullKey(faction)); // reset juga starter pack
        prefs.remove(getPityKey(faction)); // reset pity
        prefs.flush();
    }

    // =========================================================
    //  TRACKING PULL PERTAMA (STARTER PACK)
    // =========================================================
    private static final String KEY_FIRST_PULL_PREFIX = "first_pull_done_";

    /**
     * Cek apakah pemain sudah melakukan 10x pull pertama untuk faction ini.
     * Pull pertama dijamin hanya LocalHost / DMZ / Wildcard / Script.
     *
     * @param faction "Sysadmin" atau "OMEGA"
     * @return true jika starter pack sudah diambil
     */
    public static boolean isFirstPullDone(String faction) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        return prefs.getBoolean(getFirstPullKey(faction), false);
    }

    /**
     * Tandai bahwa pull 10x pertama (starter pack) sudah selesai.
     *
     * @param faction "Sysadmin" atau "OMEGA"
     */
    public static void markFirstPullDone(String faction) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putBoolean(getFirstPullKey(faction), true);
        prefs.flush();
    }

    // =========================================================
    //  TRACKING PITY (HARD PITY SSR 30 PULLS)
    // =========================================================
    private static final String KEY_PITY_PREFIX = "pity_count_";

    /**
     * Mengambil jumlah pull sejak SSR terakhir.
     */
    public static int getPityCount(String faction) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        return prefs.getInteger(getPityKey(faction), 0);
    }

    /**
     * Menyimpan jumlah pull sejak SSR terakhir.
     */
    public static void setPityCount(String faction, int count) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putInteger(getPityKey(faction), count);
        prefs.flush();
    }
}
