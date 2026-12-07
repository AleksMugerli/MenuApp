package com.example.myapplication;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapplication.data.DataManager;
import com.example.myapplication.model.VolleyballItem;

public class FormActivity extends AppCompatActivity {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private String editItemId;
    private VolleyballItem existingItem;

    private TextView tvFormTitle;
    private EditText etTitle;
    private Spinner spinnerCategory;
    private EditText etShortDesc;
    private EditText etLongDesc;
    private EditText etExtraInfo;
    private RatingBar ratingBar;
    private CheckBox cbFeatured;

    private static final String[] CATEGORIES = {"Igralci", "Turnirji"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        Toolbar toolbar = findViewById(R.id.toolbar_form);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        tvFormTitle = findViewById(R.id.tv_form_title);
        etTitle = findViewById(R.id.et_title);
        spinnerCategory = findViewById(R.id.spinner_category);
        etShortDesc = findViewById(R.id.et_short_desc);
        etLongDesc = findViewById(R.id.et_long_desc);
        etExtraInfo = findViewById(R.id.et_extra_info);
        ratingBar = findViewById(R.id.rating_bar);
        cbFeatured = findViewById(R.id.cb_featured);
        Button btnSave = findViewById(R.id.btn_save);
        Button btnCancel = findViewById(R.id.btn_cancel);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        editItemId = getIntent().getStringExtra(EXTRA_ITEM_ID);
        if (editItemId != null) {
            existingItem = DataManager.getInstance(this).getItemById(editItemId);
            if (existingItem != null) {
                tvFormTitle.setText(R.string.form_title_edit);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(R.string.form_title_edit);
                }
                populateFields(existingItem);
            }
        } else {
            tvFormTitle.setText(R.string.form_title_add);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.form_title_add);
            }
        }

        btnSave.setOnClickListener(v -> saveItem());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void populateFields(VolleyballItem item) {
        etTitle.setText(item.getTitle());
        etShortDesc.setText(item.getShortDescription());
        etLongDesc.setText(item.getLongDescription());
        etExtraInfo.setText(item.getExtraInfo());
        ratingBar.setRating(item.getRating());
        cbFeatured.setChecked(item.isFeatured());

        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equalsIgnoreCase(item.getCategory())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void saveItem() {
        String title = etTitle.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem() != null ? spinnerCategory.getSelectedItem().toString() : CATEGORIES[0];
        String shortDesc = etShortDesc.getText().toString().trim();
        String longDesc = etLongDesc.getText().toString().trim();
        String extraInfo = etExtraInfo.getText().toString().trim();
        float rating = ratingBar.getRating();
        boolean isFeatured = cbFeatured.isChecked();

        // Validation: required fields
        if (title.isEmpty() || shortDesc.isEmpty()) {
            Toast.makeText(this, R.string.msg_validation_error, Toast.LENGTH_SHORT).show();
            return;
        }

        DataManager dm = DataManager.getInstance(this);

        if (existingItem != null) {
            existingItem.setTitle(title);
            existingItem.setCategory(category);
            existingItem.setShortDescription(shortDesc);
            existingItem.setLongDescription(longDesc);
            existingItem.setExtraInfo(extraInfo);
            existingItem.setRating(rating);
            existingItem.setFeatured(isFeatured);
            dm.updateItem(existingItem);
            Toast.makeText(this, R.string.msg_item_updated, Toast.LENGTH_SHORT).show();
        } else {
            VolleyballItem newItem = new VolleyballItem(
                    title, category, shortDesc, longDesc, extraInfo, rating, false, isFeatured
            );
            dm.addItem(newItem);
            Toast.makeText(this, R.string.msg_item_added, Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}