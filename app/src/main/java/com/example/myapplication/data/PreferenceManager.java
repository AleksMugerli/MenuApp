package com.example.myapplication.data;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "VolleyballAppPrefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_GRID_VIEW = "grid_view";
    private static final String KEY_SORT_ORDER = "sort_order"; // "name_asc", "name_desc", "rating"
    private static final String KEY_FONT_SIZE = "font_size"; // "small", "medium", "large"

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public boolean isGridView() {
        return prefs.getBoolean(KEY_GRID_VIEW, false);
    }

    public void setGridView(boolean isGrid) {
        prefs.edit().putBoolean(KEY_GRID_VIEW, isGrid).apply();
    }

    public String getSortOrder() {
        return prefs.getString(KEY_SORT_ORDER, "name_asc");
    }

    public void setSortOrder(String sortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, sortOrder).apply();
    }

    public String getFontSize() {
        return prefs.getString(KEY_FONT_SIZE, "medium");
    }

    public void setFontSize(String fontSize) {
        prefs.edit().putString(KEY_FONT_SIZE, fontSize).apply();
    }
}