package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.myapplication.data.PreferenceManager;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {

    private PreferenceManager prefManager;
    private MaterialSwitch switchDarkMode;
    private MaterialSwitch switchGridView;
    private Spinner spinnerSortOrder;
    private RadioGroup rgFontSize;
    private RadioButton rbFontSmall, rbFontMedium, rbFontLarge;

    private static final String[] SORT_OPTIONS = {
            "Po nazavu (A-Ž)",
            "Po nazavu (Ž-A)",
            "Po oceni/zahtevnosti"
    };
    private static final String[] SORT_VALUES = {
            "name_asc",
            "name_desc",
            "rating"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefManager = new PreferenceManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.settings_title);
        }

        switchDarkMode = findViewById(R.id.switch_dark_mode);
        switchGridView = findViewById(R.id.switch_grid_view);
        spinnerSortOrder = findViewById(R.id.spinner_sort_order);
        rgFontSize = findViewById(R.id.rg_font_size);
        rbFontSmall = findViewById(R.id.rb_font_small);
        rbFontMedium = findViewById(R.id.rb_font_medium);
        rbFontLarge = findViewById(R.id.rb_font_large);

        // Dark Mode
        switchDarkMode.setChecked(prefManager.isDarkMode());
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefManager.setDarkMode(isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Grid View
        switchGridView.setChecked(prefManager.isGridView());
        switchGridView.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefManager.setGridView(isChecked);
        });

        // Sort Order Spinner
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, SORT_OPTIONS);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSortOrder.setAdapter(sortAdapter);

        String currentSort = prefManager.getSortOrder();
        for (int i = 0; i < SORT_VALUES.length; i++) {
            if (SORT_VALUES[i].equals(currentSort)) {
                spinnerSortOrder.setSelection(i);
                break;
            }
        }

        spinnerSortOrder.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                prefManager.setSortOrder(SORT_VALUES[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Font Size RadioGroup
        String currentFont = prefManager.getFontSize();
        if ("small".equals(currentFont)) {
            rbFontSmall.setChecked(true);
        } else if ("large".equals(currentFont)) {
            rbFontLarge.setChecked(true);
        } else {
            rbFontMedium.setChecked(true);
        }

        rgFontSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_font_small) {
                prefManager.setFontSize("small");
            } else if (checkedId == R.id.rb_font_large) {
                prefManager.setFontSize("large");
            } else {
                prefManager.setFontSize("medium");
            }
            Toast.makeText(this, "Velikost pisave bo uporabljena ob naslednjem osveževanju.", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}