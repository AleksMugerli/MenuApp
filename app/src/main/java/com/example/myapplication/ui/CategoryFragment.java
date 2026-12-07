package com.example.myapplication.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.DetailActivity;
import com.example.myapplication.FormActivity;
import com.example.myapplication.R;
import com.example.myapplication.adapter.VolleyballAdapter;
import com.example.myapplication.data.DataManager;
import com.example.myapplication.data.PreferenceManager;
import com.example.myapplication.model.VolleyballItem;

import java.util.List;

public class CategoryFragment extends Fragment implements DataManager.DataChangeListener {

    private static final String ARG_CATEGORY = "category_name";

    private String categoryName;
    private RecyclerView rvItems;
    private TextView tvEmpty;
    private VolleyballAdapter adapter;
    private PreferenceManager prefManager;
    private String currentQuery = "";
    private String currentSort = "name_asc";
    private boolean isGridMode = false;

    public static CategoryFragment newInstance(String category) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, category);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryName = getArguments().getString(ARG_CATEGORY, "Igralci");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefManager = new PreferenceManager(requireContext());
        isGridMode = prefManager.isGridView();
        currentSort = prefManager.getSortOrder();

        rvItems = view.findViewById(R.id.rv_items);
        tvEmpty = view.findViewById(R.id.tv_empty);

        setupRecyclerView();
        registerForContextMenu(rvItems);

        loadCategoryData();
    }

    private void setupRecyclerView() {
        if (isGridMode) {
            rvItems.setLayoutManager(new GridLayoutManager(getContext(), 2));
        } else {
            rvItems.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        adapter = new VolleyballAdapter(
                item -> {
                    Intent intent = new Intent(getContext(), DetailActivity.class);
                    intent.putExtra(DetailActivity.EXTRA_ITEM_ID, item.getId());
                    startActivity(intent);
                },
                (item, itemView) -> {
                    // Open context menu on long click
                    return false; // let system show context menu registered on rvItems
                },
                item -> {
                    DataManager.getInstance(requireContext()).toggleFavorite(item.getId());
                    Toast.makeText(getContext(), item.isFavorite() ? "Dodano med priljubljene" : "Odstranjeno iz priljubljenih", Toast.LENGTH_SHORT).show();
                }
        );
        adapter.setGridMode(isGridMode);
        rvItems.setAdapter(adapter);
    }

    public void loadCategoryData() {
        if (getContext() == null || adapter == null) return;

        DataManager dm = DataManager.getInstance(getContext());
        List<VolleyballItem> sourceList;
        if ("Priljubljeno".equalsIgnoreCase(categoryName)) {
            sourceList = dm.getFavorites();
        } else {
            sourceList = dm.getItemsByCategory(categoryName);
        }

        List<VolleyballItem> filteredList = dm.filterAndSort(sourceList, currentQuery, currentSort);
        adapter.setItems(filteredList);

        if (filteredList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvItems.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvItems.setVisibility(View.VISIBLE);
        }
    }

    public void filterAndSortData(String query, String sortOrder) {
        this.currentQuery = query;
        this.currentSort = sortOrder;
        loadCategoryData();
    }

    public void toggleViewMode() {
        isGridMode = !isGridMode;
        prefManager.setGridView(isGridMode);
        setupRecyclerView();
        loadCategoryData();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = requireActivity().getMenuInflater();
        inflater.inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int pos = adapter.getSelectedPosition();
        VolleyballItem selectedItem = adapter.getItemAt(pos);
        if (selectedItem == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.context_edit) {
            Intent intent = new Intent(getContext(), FormActivity.class);
            intent.putExtra(FormActivity.EXTRA_ITEM_ID, selectedItem.getId());
            startActivity(intent);
            return true;
        } else if (itemId == R.id.context_share) {
            shareItem(selectedItem);
            return true;
        } else if (itemId == R.id.context_copy) {
            copyItemToClipboard(selectedItem);
            return true;
        } else if (itemId == R.id.context_favorite) {
            DataManager.getInstance(requireContext()).toggleFavorite(selectedItem.getId());
            return true;
        } else if (itemId == R.id.context_delete) {
            confirmDelete(selectedItem);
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
        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("VolleyballItem", item.getTitle() + ": " + item.getShortDescription());
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getContext(), R.string.msg_copied, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(VolleyballItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, item.getTitle()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    DataManager.getInstance(requireContext()).deleteItem(item.getId());
                    Toast.makeText(getContext(), getString(R.string.msg_item_deleted, item.getTitle()), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            DataManager.getInstance(getContext()).addListener(this);
            loadCategoryData();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (getContext() != null) {
            DataManager.getInstance(getContext()).removeListener(this);
        }
    }

    @Override
    public void onDataChanged() {
        loadCategoryData();
    }
}