package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.DetailActivity;
import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.adapter.CarouselAdapter;
import com.example.myapplication.data.DataManager;
import com.example.myapplication.model.VolleyballItem;

import java.util.List;

public class HomeFragment extends Fragment implements DataManager.DataChangeListener {

    private RecyclerView rvCarousel;
    private CarouselAdapter carouselAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvCarousel = view.findViewById(R.id.rv_carousel);
        if (rvCarousel != null) {
            rvCarousel.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            carouselAdapter = new CarouselAdapter(item -> {
                Intent intent = new Intent(getContext(), DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_ITEM_ID, item.getId());
                startActivity(intent);
            });
            rvCarousel.setAdapter(carouselAdapter);
        }

        loadFeaturedData();

        // Category card shortcuts
        View cardPlayers = view.findViewById(R.id.card_cat_players);
        View cardTournaments = view.findViewById(R.id.card_cat_tournaments);

        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            if (cardPlayers != null) cardPlayers.setOnClickListener(v -> mainActivity.selectTab(1));
            if (cardTournaments != null) cardTournaments.setOnClickListener(v -> mainActivity.selectTab(2));
        }
    }

    private void loadFeaturedData() {
        if (getContext() != null && carouselAdapter != null) {
            List<VolleyballItem> featured = DataManager.getInstance(getContext()).getFeatured();
            carouselAdapter.setItems(featured);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            DataManager.getInstance(getContext()).addListener(this);
            loadFeaturedData();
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
        loadFeaturedData();
    }
}