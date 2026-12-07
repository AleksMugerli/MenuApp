package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.VolleyballItem;

import java.util.ArrayList;
import java.util.List;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.ViewHolder> {
    public interface OnCarouselItemClickListener {
        void onCarouselItemClick(VolleyballItem item);
    }

    private List<VolleyballItem> items = new ArrayList<>();
    private final OnCarouselItemClickListener listener;

    public CarouselAdapter(OnCarouselItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<VolleyballItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carousel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VolleyballItem item = items.get(position);
        holder.tvCategory.setText(item.getCategory().toUpperCase());
        holder.tvTitle.setText(item.getTitle());
        holder.tvDesc.setText(item.getShortDescription());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCarouselItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory;
        TextView tvTitle;
        TextView tvDesc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_carousel_category);
            tvTitle = itemView.findViewById(R.id.tv_carousel_title);
            tvDesc = itemView.findViewById(R.id.tv_carousel_desc);
        }
    }
}