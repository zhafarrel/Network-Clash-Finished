package com.NCFrontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.NCFrontend.managers.SessionManager;

public class ProfileSyncManager {

    private static final String BASE_URL = "https://network-clash-production.up.railway.app/api/auth";

    public interface SyncCallback {
        void onSuccess();
        void onFailed(String error);
    }

    public static void loadProfileFromBackend(final SyncCallback callback) {
        String localUserId = SessionManager.getLocalUserId();
        final String globalUserId = SessionManager.getUserId();

        if (localUserId == null || globalUserId == null) {
            if (callback != null) {
                callback.onFailed("ID Pengguna tidak ditemukan.");
            }
            return;
        }

        HttpRequestBuilder builder = new HttpRequestBuilder();
        Net.HttpRequest request = builder.newRequest()
            .method(Net.HttpMethods.GET)
            .url(BASE_URL + "/profile/" + localUserId)
            .header("Accept", "application/json")
            .build();
        request.setTimeOut(60000);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int statusCode = httpResponse.getStatus().getStatusCode();
                String body = httpResponse.getResultAsString();
                Gdx.app.log("ProfileSync", "Load Response (" + statusCode + "): " + body);

                if (statusCode == 404) {
                    Gdx.app.log("ProfileSync", "Profile tidak ditemukan di server. Menggunakan data lokal (Profile Baru).");
                    Gdx.app.postRunnable(() -> {
                        if (callback != null) callback.onSuccess();
                    });
                    return;
                } else if (statusCode != 200) {
                    Gdx.app.error("ProfileSync", "Gagal load profile, server response: " + statusCode);
                    Gdx.app.postRunnable(() -> {
                        if (callback != null) callback.onFailed("Server error: " + statusCode);
                    });
                    return;
                }

                try {
                    JsonReader reader = new JsonReader();
                    JsonValue json = reader.parse(body);

                    int maxLevelSysadmin = json.getInt("maxLevelSysadmin", 1);
                    int maxLevelOmega = json.getInt("maxLevelOmega", 1);
                    int coins = json.getInt("coins", 900);
                    String sysadminCollection = json.getString("sysadminCollection", "");
                    String omegaCollection = json.getString("omegaCollection", "");
                    String sysadminDeck = json.getString("sysadminDeck", "");
                    String omegaDeck = json.getString("omegaDeck", "");

                    // Save to NetworkClashSaveData
                    Preferences saveData = Gdx.app.getPreferences("NetworkClashSaveData");
                    String maxLevelSysadminKey = "max_level_sysadmin_" + globalUserId;
                    String maxLevelOmegaKey = "max_level_omega_" + globalUserId;
                    String level5SysadminKey = "level_5_completed_sysadmin_" + globalUserId;
                    String level5OmegaKey = "level_5_completed_omega_" + globalUserId;
                    String deckSysadminKey = "deck_sysadmin_" + globalUserId;
                    String deckOmegaKey = "deck_omega_" + globalUserId;

                    if (maxLevelSysadmin >= 6) {
                        saveData.putInteger(maxLevelSysadminKey, 5);
                        saveData.putBoolean(level5SysadminKey, true);
                    } else {
                        saveData.putInteger(maxLevelSysadminKey, maxLevelSysadmin);
                        saveData.putBoolean(level5SysadminKey, false);
                    }

                    if (maxLevelOmega >= 6) {
                        saveData.putInteger(maxLevelOmegaKey, 5);
                        saveData.putBoolean(level5OmegaKey, true);
                    } else {
                        saveData.putInteger(maxLevelOmegaKey, maxLevelOmega);
                        saveData.putBoolean(level5OmegaKey, false);
                    }

                    saveData.putString(deckSysadminKey, sysadminDeck);
                    saveData.putString(deckOmegaKey, omegaDeck);
                    saveData.flush();

                    // Save to NetworkClashGachaCollection
                    Preferences gachaData = Gdx.app.getPreferences("NetworkClashGachaCollection");
                    String collSysadminKey = "collection_sysadmin_" + globalUserId;
                    String collOmegaKey = "collection_omega_" + globalUserId;
                    gachaData.putString(collSysadminKey, sysadminCollection);
                    gachaData.putString(collOmegaKey, omegaCollection);
                    gachaData.flush();

                    // Save to NetworkClashNetCoin
                    Preferences coinData = Gdx.app.getPreferences("NetworkClashNetCoin");
                    String balanceKey = "balance_" + globalUserId;
                    coinData.putInteger(balanceKey, coins);

                    // Reconstruct first_win_ flags for NetCoins
                    // For Sysadmin:
                    int limSysadmin = (maxLevelSysadmin >= 6) ? 5 : maxLevelSysadmin;
                    for (int i = 1; i <= 5; i++) {
                        String key = "first_win_" + globalUserId + "_sysadmin_" + i;
                        if (i < limSysadmin) {
                            coinData.putBoolean(key, true); // won
                        } else if (i == 5 && maxLevelSysadmin >= 6) {
                            coinData.putBoolean(key, true); // won
                        } else {
                            coinData.putBoolean(key, false); // not won
                        }
                    }

                    // For Omega:
                    int limOmega = (maxLevelOmega >= 6) ? 5 : maxLevelOmega;
                    for (int i = 1; i <= 5; i++) {
                        String key = "first_win_" + globalUserId + "_omega_" + i;
                        if (i < limOmega) {
                            coinData.putBoolean(key, true); // won
                        } else if (i == 5 && maxLevelOmega >= 6) {
                            coinData.putBoolean(key, true); // won
                        } else {
                            coinData.putBoolean(key, false); // not won
                        }
                    }

                    coinData.flush();

                    Gdx.app.postRunnable(() -> {
                        if (callback != null) callback.onSuccess();
                    });

                } catch (Exception e) {
                    Gdx.app.error("ProfileSync", "Parse Error: " + e.getMessage());
                    Gdx.app.postRunnable(() -> {
                        if (callback != null) callback.onFailed("Gagal memproses data profil dari server.");
                    });
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("ProfileSync", "HTTP Load Error: " + t.getMessage());
                Gdx.app.postRunnable(() -> {
                    if (callback != null) callback.onFailed("Tidak dapat terhubung ke server.");
                });
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) callback.onFailed("Proses dibatalkan.");
                });
            }
        });
    }

    public static void syncProfileToBackend() {
        syncProfileToBackend(null);
    }

    public static void syncProfileToBackend(final SyncCallback callback) {
        String localUserId = SessionManager.getLocalUserId();
        String globalUserId = SessionManager.getUserId();

        if (localUserId == null || globalUserId == null) {
            if (callback != null) {
                callback.onFailed("ID Pengguna tidak ditemukan.");
            }
            return;
        }

        // Read values from Local Preferences
        Preferences saveData = Gdx.app.getPreferences("NetworkClashSaveData");
        Preferences gachaData = Gdx.app.getPreferences("NetworkClashGachaCollection");
        Preferences coinData = Gdx.app.getPreferences("NetworkClashNetCoin");

        int maxLevelSysadmin = saveData.getInteger("max_level_sysadmin_" + globalUserId, 1);
        boolean level5SysadminCompleted = saveData.getBoolean("level_5_completed_sysadmin_" + globalUserId, false);
        if (level5SysadminCompleted) {
            maxLevelSysadmin = 6;
        }

        int maxLevelOmega = saveData.getInteger("max_level_omega_" + globalUserId, 1);
        boolean level5OmegaCompleted = saveData.getBoolean("level_5_completed_omega_" + globalUserId, false);
        if (level5OmegaCompleted) {
            maxLevelOmega = 6;
        }

        int coins = coinData.getInteger("balance_" + globalUserId, 0);

        String sysadminDeck = saveData.getString("deck_sysadmin_" + globalUserId, "");
        String omegaDeck = saveData.getString("deck_omega_" + globalUserId, "");

        String sysadminCollection = gachaData.getString("collection_sysadmin_" + globalUserId, "");
        String omegaCollection = gachaData.getString("collection_omega_" + globalUserId, "");

        // Build Json Body
        String jsonBody = "{"
            + "\"maxLevelSysadmin\":" + maxLevelSysadmin + ","
            + "\"maxLevelOmega\":" + maxLevelOmega + ","
            + "\"coins\":" + coins + ","
            + "\"sysadminCollection\":\"" + escape(sysadminCollection) + "\","
            + "\"omegaCollection\":\"" + escape(omegaCollection) + "\","
            + "\"sysadminDeck\":\"" + escape(sysadminDeck) + "\","
            + "\"omegaDeck\":\"" + escape(omegaDeck) + "\""
            + "}";

        HttpRequestBuilder builder = new HttpRequestBuilder();
        Net.HttpRequest request = builder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(BASE_URL + "/profile/" + localUserId)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .build();
        request.setTimeOut(60000);
        request.setContent(jsonBody);

        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int statusCode = httpResponse.getStatus().getStatusCode();
                String body = httpResponse.getResultAsString();
                Gdx.app.log("ProfileSync", "Sync Response (" + statusCode + "): " + body);

                if (statusCode == 200 || statusCode == 201) {
                    Gdx.app.postRunnable(() -> {
                        if (callback != null) callback.onSuccess();
                    });
                } else {
                    Gdx.app.postRunnable(() -> {
                        if (callback != null) callback.onFailed("Gagal sync, server response: " + statusCode);
                    });
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.error("ProfileSync", "Sync Error: " + t.getMessage());
                Gdx.app.postRunnable(() -> {
                    if (callback != null) callback.onFailed("Gagal sinkronisasi data ke server: " + t.getMessage());
                });
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> {
                    if (callback != null) callback.onFailed("Proses dibatalkan.");
                });
            }
        });
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
