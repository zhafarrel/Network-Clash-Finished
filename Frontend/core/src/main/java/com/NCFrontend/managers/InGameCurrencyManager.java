package com.NCFrontend.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * InGameCurrencyManager — Mata uang in-game "NetCoin" yang disimpan secara lokal.
 *
 * NetCoin TIDAK sama dengan Jigsaw Coin (yang digunakan untuk konversi eksternal).
 * NetCoin diperoleh dari:
 *   - Registrasi akun baru          : +900 coin (sekali seumur hidup akun)
 *   - Menang level untuk pertama kali: reward besar per level (lihat tabel di bawah)
 *   - Menang level ulang (replay)   : reward lebih kecil
 *
 * REWARD TABLE (5 level):
 * ┌─────────┬────────────┬──────────┐
 * │  Level  │ First Win  │  Replay  │
 * ├─────────┼────────────┼──────────┤
 * │    1    │   450 coin │  50 coin │
 * │    2    │   500 coin │  75 coin │
 * │    3    │   550 coin │ 100 coin │
 * │    4    │   600 coin │ 125 coin │
 * │    5    │   700 coin │ 150 coin │
 * └─────────┴────────────┴──────────┘
 *
 * Total first-win semua level: 2800 coin ≈ 3× pull 10x gacha
 *
 * Biaya Gacha:
 *   1x pull  = 100 coin
 *   10x pull = 900 coin
 */
public class InGameCurrencyManager {

    private static final String PREF_NAME = "NetworkClashNetCoin";

    // Key penyimpanan
    private static final String KEY_BALANCE          = "balance";
    private static final String KEY_REG_BONUS_GIVEN  = "registration_bonus_given";
    private static final String KEY_FIRST_WIN_PREFIX = "first_win_";

    // =====================================================================
    //  KONSTANTA
    // =====================================================================

    /** Bonus yang diberikan saat registrasi akun baru (cukup untuk 1x 10-pull). */
    public static final int REGISTRATION_BONUS = 900;

    /** Biaya 1x pull gacha. */
    public static final int COST_SINGLE = 100;

    /** Biaya 10x pull gacha. */
    public static final int COST_MULTI  = 900;

    /**
     * Reward koin saat memenangkan level untuk PERTAMA KALI.
     * Sama untuk semua level.
     */
    public static final int FIRST_WIN_REWARD = 900;

    /**
     * Reward koin saat memenangkan level pada ULANGAN (sudah pernah menang).
     * Sama untuk semua level.
     */
    public static final int REPLAY_REWARD = 450;

    // =====================================================================
    //  OPERASI SALDO
    // =====================================================================

    /** Ambil saldo NetCoin saat ini dari penyimpanan lokal. */
    public static int getBalance() {
        String userId = SessionManager.getUserId();
        String key = (userId != null) ? KEY_BALANCE + "_" + userId : KEY_BALANCE;
        return Gdx.app.getPreferences(PREF_NAME).getInteger(key, 0);
    }

    /** Tambahkan koin ke saldo. */
    public static void addCoins(int amount) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String userId = SessionManager.getUserId();
        String key = (userId != null) ? KEY_BALANCE + "_" + userId : KEY_BALANCE;
        int current = prefs.getInteger(key, 0);
        prefs.putInteger(key, current + amount);
        prefs.flush();
        Gdx.app.log("NetCoin", "+" + amount + " → saldo: " + (current + amount));
    }

    /**
     * Kurangi koin dari saldo jika mencukupi.
     *
     * @param amount jumlah koin yang akan dikeluarkan
     * @return true jika transaksi berhasil, false jika saldo tidak cukup
     */
    public static boolean spendCoins(int amount) {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String userId = SessionManager.getUserId();
        String key = (userId != null) ? KEY_BALANCE + "_" + userId : KEY_BALANCE;
        int current = prefs.getInteger(key, 0);
        if (current < amount) {
            Gdx.app.log("NetCoin", "Gagal spend " + amount + " — saldo: " + current);
            return false;
        }
        prefs.putInteger(key, current - amount);
        prefs.flush();
        Gdx.app.log("NetCoin", "-" + amount + " → saldo: " + (current - amount));
        return true;
    }

    // =====================================================================
    //  BONUS REGISTRASI
    // =====================================================================

    /**
     * Berikan bonus registrasi 900 coin kepada akun yang baru dibuat.
     * Hanya berjalan sekali — jika sudah pernah diberikan, tidak ada efek.
     *
     * @return true jika bonus BARU SAJA diberikan, false jika sudah pernah diberikan sebelumnya
     */
    public static boolean giveRegistrationBonus() {
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        String userId = SessionManager.getUserId();
        String regBonusKey = (userId != null) ? KEY_REG_BONUS_GIVEN + "_" + userId : KEY_REG_BONUS_GIVEN;
        String balanceKey = (userId != null) ? KEY_BALANCE + "_" + userId : KEY_BALANCE;

        if (!prefs.getBoolean(regBonusKey, false)) {
            int current = prefs.getInteger(balanceKey, 0);
            prefs.putInteger(balanceKey, current + REGISTRATION_BONUS);
            prefs.putBoolean(regBonusKey, true);
            prefs.flush();
            Gdx.app.log("NetCoin", "Bonus registrasi +" + REGISTRATION_BONUS
                + " diberikan → saldo: " + (current + REGISTRATION_BONUS));
            return true; // baru diberikan sekarang
        } else {
            Gdx.app.log("NetCoin", "Bonus registrasi sudah pernah diberikan, dilewati.");
            return false; // sudah pernah diberikan sebelumnya
        }
    }

    // =====================================================================
    //  REWARD KEMENANGAN LEVEL
    // =====================================================================

    /**
     * Cek apakah ini kemenangan PERTAMA untuk level ini (per faction).
     *
     * @param faction  "Sysadmin" atau "OMEGA"
     * @param levelId  1–5
     */
    public static boolean isFirstLevelWin(String faction, int levelId) {
        String userId = SessionManager.getUserId();
        String userPrefix = (userId != null) ? userId + "_" : "";
        String key = KEY_FIRST_WIN_PREFIX + userPrefix + faction.toLowerCase() + "_" + levelId;
        return !Gdx.app.getPreferences(PREF_NAME).getBoolean(key, false);
    }

    /**
     * Tandai level sebagai sudah pernah dimenangkan (agar reward berikutnya jadi replay reward).
     *
     * @param faction  "Sysadmin" atau "OMEGA"
     * @param levelId  1–5
     */
    public static void markFirstLevelWin(String faction, int levelId) {
        String userId = SessionManager.getUserId();
        String userPrefix = (userId != null) ? userId + "_" : "";
        String key = KEY_FIRST_WIN_PREFIX + userPrefix + faction.toLowerCase() + "_" + levelId;
        Preferences prefs = Gdx.app.getPreferences(PREF_NAME);
        prefs.putBoolean(key, true);
        prefs.flush();
    }

    /**
     * Hitung reward koin untuk kemenangan level ini.
     * Jika belum pernah menang → first win reward.
     * Jika sudah pernah menang → replay reward.
     *
     * @param faction  "Sysadmin" atau "OMEGA"
     * @param levelId  1–5
     * @return jumlah koin yang akan diberikan
     */
    public static int calculateWinReward(String faction, int levelId) {
        return isFirstLevelWin(faction, levelId) ? FIRST_WIN_REWARD : REPLAY_REWARD;
    }

    /**
     * Berikan reward kemenangan: hitung reward, tambahkan ke saldo,
     * dan tandai first win jika perlu.
     *
     * @param faction  "Sysadmin" atau "OMEGA"
     * @param levelId  1–5
     * @return jumlah koin yang diberikan (untuk ditampilkan di UI)
     */
    public static int giveWinReward(String faction, int levelId) {
        boolean firstWin = isFirstLevelWin(faction, levelId);
        int reward = calculateWinReward(faction, levelId);
        addCoins(reward);
        if (firstWin) {
            markFirstLevelWin(faction, levelId);
        }
        return reward;
    }

    /**
     * Kembalikan teks keterangan reward untuk ditampilkan di UI.
     *
     * @param faction  "Sysadmin" atau "OMEGA"
     * @param levelId  1–5
     */
    public static String getRewardDescription(String faction, int levelId) {
        if (isFirstLevelWin(faction, levelId)) {
            return "KEMENANGAN PERTAMA! +" + FIRST_WIN_REWARD + " NetCoin";
        } else {
            return "Replay Bonus: +" + REPLAY_REWARD + " NetCoin";
        }
    }
}
