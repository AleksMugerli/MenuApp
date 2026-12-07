package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.VolleyballItem;

import java.util.ArrayList;
import java.util.List;

public class VolleyballAdapter extends RecyclerView.Adapter<VolleyballAdapter.ViewHolder> {
    public interface OnItemClickListener {
        void onItemClick(VolleyballItem item);
    }

    public interface OnItemLongClickListener {
        boolean onItemLongClick(VolleyballItem item, View view);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(VolleyballItem item);
    }

    private List<VolleyballItem> items = new ArrayList<>();
    private final OnItemClickListener clickListener;
    private final OnItemLongClickListener longClickListener;
    private final OnFavoriteClickListener favoriteClickListener;
    private boolean isGridMode = false;
    private int selectedPosition = RecyclerView.NO_POSITION;

    public VolleyballAdapter(OnItemClickListener clickListener,
                             OnItemLongClickListener longClickListener,
                             OnFavoriteClickListener favoriteClickListener) {
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
        this.favoriteClickListener = favoriteClickListener;
    }

    public void setItems(List<VolleyballItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setGridMode(boolean isGridMode) {
        this.isGridMode = isGridMode;
        notifyDataSetChanged();
    }

    public VolleyballItem getItemAt(int position) {
        if (position >= 0 && position < items.size()) {
            return items.get(position);
        }
        return null;
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_volleyball, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VolleyballItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvShortDesc.setText(item.getShortDescription());

        if (item.isFavorite()) {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite);
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
        }

        // Adjust layout orientation for Grid mode vs List mode
        if (isGridMode) {
            holder.container.setOrientation(LinearLayout.VERTICAL);
            holder.tvShortDesc.setMaxLines(1);
        } else {
            holder.container.setOrientation(LinearLayout.HORIZONTAL);
            holder.tvShortDesc.setMaxLines(2);
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(item);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            selectedPosition = holder.getBindingAdapterPosition();
            if (longClickListener != null) {
                return longClickListener.onItemLongClick(item, v);
            }
            return false;
        });

        holder.btnFavorite.setOnClickListener(v -> {
            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        ImageView imgIcon;
        TextView tvTitle;
        TextView tvCategory;
        TextView tvShortDesc;
        ImageButton btnFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.item_container);
            imgIcon = itemView.findViewById(R.id.img_item_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvCategory = itemView.findViewById(R.id.tv_category_badge);
            tvShortDesc = itemView.findViewById(R.id.tv_short_desc);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
        }
    }
}