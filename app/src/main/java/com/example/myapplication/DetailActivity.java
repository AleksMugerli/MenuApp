package com.example.myapplication;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapplication.data.DataManager;
import com.example.myapplication.model.VolleyballItem;

public class DetailActivity extends AppCompatActivity implements DataManager.DataChangeListener {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private String itemId;
    private VolleyballItem currentItem;

    private TextView tvTitle;
    private TextView tvCategory;
    private TextView tvRating;
    private TextView tvShortDesc;
    private TextView tvLongDesc;
    private TextView tvExtraInfo;
    private ImageButton btnFavorite;
    private Button btnEdit;
    private Button btnShare;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.app_name);
        }

        itemId = getIntent().getStringExtra(EXTRA_ITEM_ID);

        tvTitle = findViewById(R.id.tv_detail_title);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvRating = findViewById(R.id.tv_detail_rating);
        tvShortDesc = findViewById(R.id.tv_detail_short_desc);
        tvLongDesc = findViewById(R.id.tv_detail_long_desc);
        tvExtraInfo = findViewById(R.id.tv_detail_extra_info);
        btnFavorite = findViewById(R.id.btn_detail_favorite);
        btnEdit = findViewById(R.id.btn_detail_edit);
        btnShare = findViewById(R.id.btn_detail_share);

        View mainContent = findViewById(R.id.tv_detail_title).getRootView();
        registerForContextMenu(mainContent);

        btnFavorite.setOnClickListener(v -> {
            if (currentItem != null) {
                DataManager.getInstance(this).toggleFavorite(currentItem.getId());
                updateUI();
            }
        });

        btnEdit.setOnClickListener(v -> {
            if (currentItem != null) {
                Intent intent = new Intent(this, FormActivity.class);
                intent.putExtra(FormActivity.EXTRA_ITEM_ID, currentItem.getId());
                startActivity(intent);
            }
        });

        btnShare.setOnClickListener(v -> {
            if (currentItem != null) {
                shareItem(currentItem);
            }
        });

        loadData();
    }

    private void loadData() {
        if (itemId != null) {
            currentItem = DataManager.getInstance(this).getItemById(itemId);
            updateUI();
        }
    }

    private void updateUI() {
        if (currentItem == null) return;

        tvTitle.setText(currentItem.getTitle());
        tvCategory.setText(currentItem.getCategory());
        tvRating.setText(getString(R.string.detail_rating_label) + " " + currentItem.getRating() + " ★");
        tvShortDesc.setText(currentItem.getShortDescription());
        tvLongDesc.setText(currentItem.getLongDescription());
        tvExtraInfo.setText(currentItem.getExtraInfo());

        if (currentItem.isFavorite()) {
            btnFavorite.setImageResource(R.drawable.ic_favorite);
        } else {
            btnFavorite.setImageResource(R.drawable.ic_favorite_border);
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(currentItem.getTitle());
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (currentItem == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.context_edit) {
            Intent intent = new Intent(this, FormActivity.class);
            intent.putExtra(FormActivity.EXTRA_ITEM_ID, currentItem.getId());
            startActivity(intent);
            return true;
        } else if (itemId == R.id.context_share) {
            shareItem(currentItem);
            return true;
        } else if (itemId == R.id.context_copy) {
            copyItemToClipboard(currentItem);
            return true;
        } else if (itemId == R.id.context_favorite) {
            DataManager.getInstance(this).toggleFavorite(currentItem.getId());
            updateUI();
            return true;
        } else if (itemId == R.id.context_delete) {
            confirmDelete(currentItem);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void shareItem(VolleyballItem item) {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, item.getTitle());
        sendIntent.putExtra(Intent.EXTRA_TEXT, item.getTitle() + "\n\n" + item.getShortDescription() + "\n\n" + item.getLongDescription());
        startActivity(Intent.createChooser(sendIntent, "Deli odbojkarski element"));
    }

    private void copyItemToClipboard(VolleyballItem item) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("VolleyballItem", item.getTitle() + ": " + item.getShortDescription());
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, R.string.msg_copied, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(VolleyballItem item) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, item.getTitle()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    DataManager.getInstance(this).deleteItem(item.getId());
                    Toast.makeText(this, getString(R.string.msg_item_deleted, item.getTitle()), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        DataManager.getInstance(this).addListener(this);
        loadData();
    }

    @Override
    protected void onPause() {
        super.onPause();
        DataManager.getInstance(this).removeListener(this);
    }

    @Override
    public void onDataChanged() {
        loadData();
    }
}