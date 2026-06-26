package com.studyflow.data.network;

import android.content.Context;
import android.content.SharedPreferences;

import com.studyflow.util.Constants;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class RetrofitClient {

    private static RetrofitClient instance;
    private OllamaApiService apiService;
    private String currentBaseUrl;

    private RetrofitClient(String baseUrl) {
        this.currentBaseUrl = baseUrl;
        this.apiService = buildService(baseUrl);
    }

    public static RetrofitClient getInstance(Context context) {
        String baseUrl = getBaseUrl(context);
        if (instance == null || !instance.currentBaseUrl.equals(baseUrl)) {
            instance = new RetrofitClient(baseUrl);
        }
        return instance;
    }

    public static void invalidate() {
        instance = null;
    }

    private static String getBaseUrl(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String url = prefs.getString(Constants.PREF_OLLAMA_BASE_URL, Constants.DEFAULT_OLLAMA_BASE_URL);
        if (!url.endsWith("/")) url = url + "/";
        return url;
    }

    private OllamaApiService buildService(String baseUrl) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(OllamaApiService.class);
    }

    public OllamaApiService getApiService() {
        return apiService;
    }
}
