package com.NCFrontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class JigsawCoinManager {
    public static final String BASE_URL = "https://jigsaw-coin-api.vercel.app/api/v1";
    // Minta API Key mentah (RAW_API_KEY) dari temanmu dan taruh di sini
    private static final String API_KEY = "6ef1ea42923eeb4fdc144a158ec5792ce45e7083164d49cd2a73721e85288099";

    // Callback khusus untuk hasil Login/Register
    public interface AuthCallback {
        void onSuccess(String globalUserId);
        void onFailed(String errorMessage);
    }

    /**
     * Mendaftarkan akun baru ke Jigsaw Coin
     */
    public static void register(String email, String username, String password, final AuthCallback callback) {
        sendAuthRequest("/user/register", email, username, password, callback);
    }

    /**
     * Login ke akun Jigsaw Coin yang sudah ada
     */
    public static void login(String email, String password, final AuthCallback callback) {
        sendAuthRequest("/user/login", email, null, password, callback);
    }

    // =====================================================================
    //  WALLET — Cek Saldo
    // =====================================================================

    /** Callback untuk hasil cek saldo koin. */
    public interface BalanceCallback {
        void onSuccess(int balance);
        void onFailed(String errorMessage);
    }

    /** Callback untuk hasil transaksi (debit/kredit koin). */
    public interface TransactionCallback {
        void onSuccess(int newBalance);
        void onFailed(String errorMessage);
    }

    /**
     * Mengambil saldo koin pemain dari Jigsaw Coin API.
     * Endpoint: GET /api/v1/wallet/balance/:global_user_id
     *
     * @param globalUserId ID global pemain (dari SessionManager)
     * @param callback     dipanggil di main thread setelah response
     */
    public static void getBalance(String globalUserId, final BalanceCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest httpRequest = requestBuilder.newRequest()
            .method(Net.HttpMethods.GET)
            .url(BASE_URL + "/wallet/balance/" + globalUserId)
            .header("x-api-key", API_KEY)
            .build();
        httpRequest.setTimeOut(60000);

        Gdx.net.sendHttpRequest(httpRequest, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String responseString = httpResponse.getResultAsString();
                Gdx.app.log("JigsawCoin", "Balance response: " + responseString);

                try {
                    JsonReader reader = new JsonReader();
                    JsonValue json = reader.parse(responseString);
                    boolean success = json.getBoolean("success", false);

                    if (success) {
                        JsonValue payload = json.get("payload");
                        // Balance bisa berupa float/double dari server, kita bulatkan ke int
                        int balance = (int) payload.getDouble("balance", 0);
                        Gdx.app.postRunnable(() -> callback.onSuccess(balance));
                    } else {
                        String message = json.getString("message", "Gagal mengambil saldo.");
                        Gdx.app.postRunnable(() -> callback.onFailed(message));
                    }
                } catch (Exception e) {
                    Gdx.app.error("JigsawCoin", "Error parse balance: " + e.getMessage());
                    Gdx.app.postRunnable(() -> callback.onFailed("Gagal membaca saldo: " + e.getMessage()));
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> callback.onFailed("Tidak ada koneksi internet."));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> callback.onFailed("Request dibatalkan."));
            }
        });
    }

    /**
     * Mendebit koin dari wallet pemain untuk membayar gacha pull.
     * Endpoint: POST /api/v1/wallet/transaction (amount negatif = debit)
     *
     * @param globalUserId ID global pemain
     * @param cost         jumlah koin yang akan dikurangi (positif, akan dikonversi jadi negatif)
     * @param referenceId  ID referensi unik transaksi (misal: "gacha_1x_12345")
     * @param callback     dipanggil di main thread setelah response
     */
    public static void deductCoins(String globalUserId, int cost, String referenceId, final TransactionCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest httpRequest = requestBuilder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(BASE_URL + "/wallet/transaction")
            .header("Content-Type", "application/json")
            .header("x-api-key", API_KEY)
            .build();
        httpRequest.setTimeOut(60000);

        // amount negatif = debit dari wallet
        String jsonPayload = "{\"global_user_id\":\"" + globalUserId
            + "\", \"amount\":" + (-cost)
            + ", \"reference_id\":\"" + referenceId + "\"}";
        httpRequest.setContent(jsonPayload);
        Gdx.app.log("JigsawCoin", "Deduct request: " + jsonPayload);

        Gdx.net.sendHttpRequest(httpRequest, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String responseString = httpResponse.getResultAsString();
                Gdx.app.log("JigsawCoin", "Transaction response: " + responseString);

                try {
                    JsonReader reader = new JsonReader();
                    JsonValue json = reader.parse(responseString);
                    boolean success = json.getBoolean("success", false);
                    String message = json.getString("message", "Unknown error");

                    if (success) {
                        JsonValue payload = json.get("payload");
                        int newBalance = (int) payload.getDouble("new_balance", 0);
                        Gdx.app.postRunnable(() -> callback.onSuccess(newBalance));
                    } else {
                        Gdx.app.postRunnable(() -> callback.onFailed(message));
                    }
                } catch (Exception e) {
                    Gdx.app.error("JigsawCoin", "Error parse transaction: " + e.getMessage());
                    Gdx.app.postRunnable(() -> callback.onFailed("Gagal memproses transaksi."));
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> callback.onFailed("Tidak ada koneksi internet."));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> callback.onFailed("Request dibatalkan."));
            }
        });
    }

    /**
     * Menambah koin ke wallet pemain (kredit — untuk konversi NetCoin → JC).
     * Endpoint: POST /api/v1/wallet/transaction (amount positif = kredit)
     */
    public static void addCoins(String globalUserId, int amount, String referenceId, final TransactionCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest httpRequest = requestBuilder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(BASE_URL + "/wallet/transaction")
            .header("Content-Type", "application/json")
            .header("x-api-key", API_KEY)
            .build();
        httpRequest.setTimeOut(60000);

        String jsonPayload = "{\"global_user_id\":\"" + globalUserId
            + "\", \"amount\":" + amount
            + ", \"reference_id\":\"" + referenceId + "\"}";
        httpRequest.setContent(jsonPayload);
        Gdx.app.log("JigsawCoin", "AddCoins request: " + jsonPayload);

        Gdx.net.sendHttpRequest(httpRequest, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String responseString = httpResponse.getResultAsString();
                try {
                    JsonReader reader = new JsonReader();
                    JsonValue json = reader.parse(responseString);
                    boolean success = json.getBoolean("success", false);
                    String message = json.getString("message", "Unknown error");
                    if (success) {
                        JsonValue payload = json.get("payload");
                        int newBalance = (int) payload.getDouble("new_balance", 0);
                        Gdx.app.postRunnable(() -> callback.onSuccess(newBalance));
                    } else {
                        Gdx.app.postRunnable(() -> callback.onFailed(message));
                    }
                } catch (Exception e) {
                    Gdx.app.postRunnable(() -> callback.onFailed("Gagal memproses transaksi."));
                }
            }
            @Override public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> callback.onFailed("Tidak ada koneksi internet."));
            }
            @Override public void cancelled() {
                Gdx.app.postRunnable(() -> callback.onFailed("Request dibatalkan."));
            }
        });
    }

    // Fungsi internal (Helper) agar kode tidak berulang untuk Login dan Register
    private static void sendAuthRequest(String endpoint, String email, String username, String password, final AuthCallback callback) {
        HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
        Net.HttpRequest httpRequest = requestBuilder.newRequest()
            .method(Net.HttpMethods.POST)
            .url(BASE_URL + endpoint)
            .header("Content-Type", "application/json")
            .header("x-api-key", API_KEY)
            .build();
        httpRequest.setTimeOut(60000);

        // Membentuk JSON Payload
        String jsonPayload;
        if (username != null && !username.isEmpty()) {
            jsonPayload = "{\"email\":\"" + email + "\", \"username\":\"" + username + "\", \"password\":\"" + password + "\"}";
        } else {
            jsonPayload = "{\"email\":\"" + email + "\", \"password\":\"" + password + "\"}";
        }
        httpRequest.setContent(jsonPayload);

        Gdx.net.sendHttpRequest(httpRequest, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                String responseString = httpResponse.getResultAsString();

                try {
                    JsonReader reader = new JsonReader();
                    JsonValue json = reader.parse(responseString);
                    boolean success = json.getBoolean("success", false);
                    String message = json.getString("message", "Unknown error");

                    if (success) {
                        JsonValue payload = json.get("payload");
                        // Mengambil global_user_id dari respon server
                        String globalUserId = payload.getString("global_user_id");
                        Gdx.app.postRunnable(() -> callback.onSuccess(globalUserId));
                    } else {
                        Gdx.app.postRunnable(() -> callback.onFailed(message));
                    }
                } catch (Exception e) {
                    Gdx.app.postRunnable(() -> callback.onFailed("Gagal membaca respon server: " + e.getMessage()));
                }
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> callback.onFailed("Tidak ada koneksi internet."));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> callback.onFailed("Request dibatalkan."));
            }
        });
    }
}
