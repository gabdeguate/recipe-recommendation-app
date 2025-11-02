package com.example.myapplication.api;

import com.example.myapplication.BuildConfig;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://api.spoonacular.com/";
    private static SpoonacularApi instance;

    public static SpoonacularApi getInstance() {
        if (instance == null) {
            // Create logging interceptor
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Create OkHttp Client
            OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();

            // Create Retrofit instance
            Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

            instance = retrofit.create(SpoonacularApi.class);
        }
        return instance;
    }
} 