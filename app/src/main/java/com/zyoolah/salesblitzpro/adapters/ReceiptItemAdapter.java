package com.zyoolah.salesblitzpro.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.ReceiptItemDTO;
import com.zyoolah.salesblitzpro.views.ReceiptItemViewHolder;

import java.util.List;

public class ReceiptItemAdapter extends RecyclerView.Adapter<ReceiptItemViewHolder> {

    private List<ReceiptItemDTO> receiptItems;
    private Context ctx;

    public ReceiptItemAdapter(Context ctx, List<ReceiptItemDTO> receiptItems) {
        this.receiptItems = receiptItems;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public ReceiptItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ReceiptItemViewHolder(inflater.inflate(R.layout.receipt_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptItemViewHolder holder, int position) {
        ReceiptItemDTO item = receiptItems.get(position);
        holder.getProductName().setText(item.getProductName());
        holder.getProductNumber().setText("#" + item.getProductNumber());
        holder.getQtyPrice().setText(item.getQtyPriceString());
        holder.getLineTotal().setText(item.getFormattedLineTotal());
    }

    @Override
    public int getItemCount() {
        return receiptItems != null ? receiptItems.size() : 0;
    }

    public void updateItems(List<ReceiptItemDTO> newItems) {
        this.receiptItems = newItems;
        notifyDataSetChanged();
    }
}
