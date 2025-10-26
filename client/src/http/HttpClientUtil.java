package http;

import com.google.gson.Gson;
import okhttp3.*;

import java.io.IOException;
import java.util.function.Consumer;

public class HttpClientUtil {

    private static final Gson GSON = new Gson();
    private static final String BASE_URL = "http://localhost:8080/s_emulator_server_war_exploded";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static final CookieManager simpleCookieManager = new CookieManager();
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .cookieJar(simpleCookieManager)
            .followRedirects(false)
            .build();

    // ==================== CONFIGURATION ====================

    public static void setCookieManagerLoggingFacility(Consumer<String> logConsumer) {
        simpleCookieManager.setLogData(logConsumer);
    }

    public static void removeCookiesOf(String domain) {
        simpleCookieManager.removeCookiesOf(domain);
    }

    public static void shutdown() {
        System.out.println("Shutting down HTTP CLIENT");
        HTTP_CLIENT.dispatcher().executorService().shutdown();
        HTTP_CLIENT.connectionPool().evictAll();
    }

    // ==================== SYNCHRONOUS REQUESTS ====================

    /**
     * Synchronous GET Request (blocking)
     */
    public static String sendGet(String endpoint) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .get()
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            return response.body() != null ? response.body().string() : "";
        }
    }

    /**
     * Synchronous POST Request (blocking)
     */
    public static String sendPost(String endpoint, Object bodyObject) throws IOException {
        String jsonBody = GSON.toJson(bodyObject);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .build();

        System.out.println("POST → " + BASE_URL + endpoint + " body=" + jsonBody);

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            String resp = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new IOException("Server returned: " + response.code()
                        + " | URL=" + BASE_URL + endpoint + " | Body=" + resp);
            }
            return resp;
        }
    }

    // ==================== ASYNCHRONOUS REQUESTS ====================

    /**
     * Asynchronous GET Request (non-blocking)
     *
     * @param endpoint API endpoint (e.g., "/api/users")
     * @param onSuccess callback for successful response
     * @param onError callback for error handling
     */
    public static void sendGet(String endpoint,
                               Consumer<String> onSuccess,
                               Consumer<String> onError) {
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .get()
                .build();

        HTTP_CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (onError != null) {
                    onError.accept("Request failed: " + e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseBody = response.body() != null ? response.body().string() : "";

                    if (response.isSuccessful()) {
                        if (onSuccess != null) {
                            onSuccess.accept(responseBody);
                        }
                    } else {
                        if (onError != null) {
                            onError.accept("Server returned " + response.code() + ": " + responseBody);
                        }
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    /**
     * Asynchronous POST Request (non-blocking)
     *
     * @param endpoint API endpoint (e.g., "/api/execute")
     * @param bodyObject object to serialize to JSON
     * @param onSuccess callback for successful response
     * @param onError callback for error handling
     */
    public static void sendPost(String endpoint,
                                Object bodyObject,
                                Consumer<String> onSuccess,
                                Consumer<String> onError) {
        String jsonBody = GSON.toJson(bodyObject);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .build();

        System.out.println("POST → " + BASE_URL + endpoint + " body=" + jsonBody);

        HTTP_CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (onError != null) {
                    onError.accept("Request failed: " + e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseBody = response.body() != null ? response.body().string() : "";

                    if (response.isSuccessful()) {
                        if (onSuccess != null) {
                            onSuccess.accept(responseBody);
                        }
                    } else {
                        if (onError != null) {
                            onError.accept("Server returned " + response.code() + ": " + responseBody);
                        }
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    /**
     * Asynchronous POST Request with JSON String (non-blocking)
     */
    public static void sendPost(String endpoint,
                                String jsonBody,
                                Consumer<String> onSuccess,
                                Consumer<String> onError) {
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .build();

        System.out.println("POST → " + BASE_URL + endpoint + " body=" + jsonBody);

        HTTP_CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (onError != null) {
                    onError.accept("Request failed: " + e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseBody = response.body() != null ? response.body().string() : "";

                    if (response.isSuccessful()) {
                        if (onSuccess != null) {
                            onSuccess.accept(responseBody);
                        }
                    } else {
                        if (onError != null) {
                            onError.accept("Server returned " + response.code() + ": " + responseBody);
                        }
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    // ==================== UTILITY ====================

    /**
     * Parse JSON response to object
     */
    public static <T> T parseJson(String json, Class<T> classOfT) {
        return GSON.fromJson(json, classOfT);
    }

    /**
     * Get Gson instance
     */
    public static Gson getGson() {
        return GSON;
    }

    /**
     * Run async request with custom callback
     */
    public static void runAsync(String finalUrl, Callback callback) {
        Request request = new Request.Builder()
                .url(finalUrl)
                .build();

        Call call = HTTP_CLIENT.newCall(request);
        call.enqueue(callback);
    }
}
