package com.zyoolah.salesblitzpro.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;
import com.zyoolah.salesblitzpro.views.ReturnableItemViewHolder;

import java.util.List;

public class ReturnableItemAdapter extends RecyclerView.Adapter<ReturnableItemViewHolder> {

    private Context context;
    private List<IdNameValueDTO<String>> returnables;
    private OnReturnableClickListener listener;

    public interface OnReturnableClickListener {
        void onReturnableClick(IdNameValueDTO<String> returnable);
    }

    public ReturnableItemAdapter(Context context, List<IdNameValueDTO<String>> returnables, OnReturnableClickListener listener) {
        this.context = context;
        this.returnables = returnables;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReturnableItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.returnable_item, parent, false);
        return new ReturnableItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReturnableItemViewHolder holder, int position) {
        IdNameValueDTO<String> returnable = returnables.get(position);
        holder.bind(returnable);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReturnableClick(returnable);
            }
        });
    }

    @Override
    public int getItemCount() {
        return returnables.size();
    }

    public void updateData(List<IdNameValueDTO<String>> newReturnables) {
        this.returnables = newReturnables;
        notifyDataSetChanged();
    }
}

