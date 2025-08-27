package com.zyoolah.salesblitzpro.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.GenericListItemDTO;
import com.zyoolah.salesblitzpro.views.GenericListItemViewHolder;
import java.util.List;

public class GenericListAdapter extends RecyclerView.Adapter<GenericListItemViewHolder> {

    private List<GenericListItemDTO> items;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(int position, GenericListItemDTO item);
    }

    public GenericListAdapter(List<GenericListItemDTO> items) {
        this.items = items;
    }

    public GenericListAdapter(List<GenericListItemDTO> items, OnItemClickListener listener) {
        this.items = items;
        this.onItemClickListener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void updateItems(List<GenericListItemDTO> newItems) {
        this.items = newItems;
    }

    @NonNull
    @Override
    public GenericListItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.generic_list_item, parent, false);
        return new GenericListItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GenericListItemViewHolder holder, int position) {
        GenericListItemDTO item = items.get(position);
        holder.itemImage.setImageResource(item.getImageResId());
        holder.itemName.setText(item.getName());
        holder.itemDescription.setText(item.getDescription());
        holder.itemValue.setText(item.getValue());

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position, item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
