package com.ptithcm.movieproject.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.ptithcm.movieproject.response.UserResponse;

public class SharedPrefManager {

    private static final String SHARED_PREF_NAME = "CinePass_Prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER = "current_user";
    private static final String KEY_BASE_URL = "api_base_url";

    private static SharedPrefManager instance;
    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        gson = new Gson();
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveAccessToken(String token) {
        editor.putString(KEY_ACCESS_TOKEN, token);
        editor.apply();
    }

    public String getAccessToken() {
        return sharedPreferences.getString(KEY_ACCESS_TOKEN, null);
    }

    public void saveRefreshToken(String token) {
        editor.putString(KEY_REFRESH_TOKEN, token);
        editor.apply();
    }

    public String getRefreshToken() {
        return sharedPreferences.getString(KEY_REFRESH_TOKEN, null);
    }

    public void saveUser(UserResponse user) {
        String jsonUser = gson.toJson(user);
        editor.putString(KEY_USER, jsonUser);
        editor.apply();
    }

    public UserResponse getUser() {
        String jsonUser = sharedPreferences.getString(KEY_USER, null);
        if (jsonUser == null) {
            return null;
        }
        try {
            return gson.fromJson(jsonUser, UserResponse.class);
        } catch (Exception e) {
            return null;
        }
    }

    public void clearSession() {
        editor.remove(KEY_ACCESS_TOKEN);
        editor.remove(KEY_REFRESH_TOKEN);
        editor.remove(KEY_USER);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return getAccessToken() != null;
    }

    public void saveBaseUrl(String url) {
        editor.putString(KEY_BASE_URL, url);
        editor.apply();
    }

    public String getBaseUrl() {
        return sharedPreferences.getString(KEY_BASE_URL, "http://10.0.2.2:8080/api/v1/");
    }

    public void saveLanguage(String lang) {
        editor.putString("app_language", lang);
        editor.apply();
    }

    public String getLanguage() {
        return sharedPreferences.getString("app_language", "vi");
    }
}
