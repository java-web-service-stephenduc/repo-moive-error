package com.ptithcm.movieproject.api;

import android.content.Context;
import android.text.TextUtils;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static String customBaseUrl = "http://10.0.2.2:8080/api/v1/";
    private static ApiClient instance;
    private Retrofit retrofit;
    private MovieBookingApi movieBookingApi;
    private String authToken = "";

    private ApiClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor authInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request originalRequest = chain.request();
                Request.Builder builder = originalRequest.newBuilder();

                if (!TextUtils.isEmpty(authToken)) {
                    builder.addHeader("Authorization", "Bearer " + authToken);
                }

                return chain.proceed(builder.build());
            }
        };

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(authInterceptor)
                .build();

        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();

        retrofit = new Retrofit.Builder()
                .baseUrl(customBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        movieBookingApi = retrofit.create(MovieBookingApi.class);
    }

    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    public MovieBookingApi getApi() {
        return movieBookingApi;
    }

    public void setAuthToken(String token) {
        this.authToken = token;
    }

    public void clearAuthToken() {
        this.authToken = "";
    }

    public String getAuthToken() {
        return authToken;
    }

    public static void setCustomBaseUrl(String baseUrl) {
        customBaseUrl = baseUrl;
    }

    public static String getCustomBaseUrl() {
        return customBaseUrl;
    }

    public static String getRootUrl() {
        String url = customBaseUrl;
        if (url == null) {
            return "http://10.0.2.2:8080/";
        }
        if (url.endsWith("/api/v1/")) {
            return url.substring(0, url.length() - 7);
        }
        if (url.endsWith("/api/v1")) {
            return url.substring(0, url.length() - 6);
        }
        return url;
    }

    public void updateBaseUrl(String newBaseUrl) {
        customBaseUrl = newBaseUrl;
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        Interceptor authInterceptor = new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws java.io.IOException {
                Request originalRequest = chain.request();
                Request.Builder builder = originalRequest.newBuilder();

                if (!TextUtils.isEmpty(authToken)) {
                    builder.addHeader("Authorization", "Bearer " + authToken);
                }

                return chain.proceed(builder.build());
            }
        };

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(authInterceptor)
                .build();

        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();

        retrofit = new Retrofit.Builder()
                .baseUrl(customBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        movieBookingApi = retrofit.create(MovieBookingApi.class);
    }
}
