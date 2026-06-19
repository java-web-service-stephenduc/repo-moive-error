package com.ptithcm.movieproject.storage;

import android.content.Context;

public class LanguageManager {
    public static final String LANG_VI = "vi";
    public static final String LANG_EN = "en";

    public static String get(Context context, String keyVi, String keyEn) {
        if (context == null) return keyVi;
        String lang = SharedPrefManager.getInstance(context).getLanguage();
        if (LANG_EN.equals(lang)) {
            return keyEn;
        }
        return keyVi; // Default is Vietnamese
    }
}
