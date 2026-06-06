package com.psikolojiagi.asistan.api;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Backend Sunucu IP Adresi (Localhost için GenyMotion'da 10.0.3.2, Standart Emulator'de 10.0.2.2'dir)
    public static final String BASE_URL = "http://10.0.2.2:5003/"; // Node.js local sunucu portu (5003)

    private static Retrofit retrofit = null;
    private static OkHttpClient okHttpClient = null;
    private static String jwtToken = null;

    // Encapsulation: Yapıcı metot private yapılarak dışarıdan newlenmesi engellenir.
    private ApiClient() {}

    /**
     * Dinamik olarak token'ı setler ve Retrofit istemcisini sıfırlar.
     */
    public static synchronized void setToken(String token) {
        jwtToken = token;
        retrofit = null; // Client'ın yeni token ile yeniden oluşturulmasını tetikler
    }

    /**
     * Retrofit istemcisini getiren thread-safe Singleton metot.
     * @return Retrofit instance
     */
    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            // Ağ isteklerini loglamak için interceptor ekliyoruz (Geliştirme aşaması için faydalı)
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Güvenli haberleşme: JWT Token veya API Key HTTP Header'a otomatik eklenir
            OkHttpClient.Builder httpClientBuilder = new OkHttpClient.Builder();
            httpClientBuilder.addInterceptor(logging);
            httpClientBuilder.addInterceptor(chain -> {
                Request original = chain.request();
                Request.Builder requestBuilder = original.newBuilder()
                        .header("Accept", "application/json")
                        .header("Content-Type", "application/json");

                // Dinamik token veya fallback dev-token
                if (jwtToken != null && !jwtToken.trim().isEmpty()) {
                    requestBuilder.header("Authorization", "Bearer " + jwtToken);
                } else {
                    requestBuilder.header("Authorization", "Bearer dev-token");
                }

                Request request = requestBuilder.build();
                return chain.proceed(request);
            });

            okHttpClient = httpClientBuilder.build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    /**
     * API arayüzünü (Interface) oluşturup döndüren yardımcı metot.
     */
    public static ApiInterface getApiInterface() {
        return getClient().create(ApiInterface.class);
    }
}
