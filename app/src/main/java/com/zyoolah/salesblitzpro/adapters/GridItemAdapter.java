package com.zyoolah.salesblitzpro.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.GridItemDTO;
import com.zyoolah.salesblitzpro.views.GridViewHolder;

import java.util.List;

public class GridItemAdapter extends RecyclerView.Adapter<GridViewHolder> {

    private Context ctx;
    private List<GridItemDTO> items;

    public GridItemAdapter(Context ctx, List<GridItemDTO> items) {
        this.items = items;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public GridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(ctx);
        return new GridViewHolder(inflater.inflate(R.layout.grid_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull GridViewHolder holder, int position) {
        GridItemDTO item = items.get(position);
        holder.getIcon().setImageDrawable(item.getIcon());
        holder.getLabel().setText(item.getTitle());
        holder.itemView.setOnClickListener(v -> {
            if (item.getTodo() != null) {
                try {
                    item.getTodo().run();
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(ctx, "An error occurred while executing the action.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

}
