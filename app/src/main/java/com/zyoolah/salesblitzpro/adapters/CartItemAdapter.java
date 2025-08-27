package com.zyoolah.salesblitzpro.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.CartItemDTO;
import com.zyoolah.salesblitzpro.services.InvoicingService;
import com.zyoolah.salesblitzpro.views.CartItemViewHolder;

import java.util.List;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemViewHolder> {

    private List<CartItemDTO> cartItems;
    private Context ctx;

    public CartItemAdapter(Context ctx, List<CartItemDTO> cartItems) {
        this.cartItems = cartItems;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public CartItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new CartItemViewHolder(inflater.inflate(R.layout.cart_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CartItemViewHolder holder, int position) {
        CartItemDTO item = cartItems.get(position);
        holder.getProductName().setText(item.getProduct());
        holder.getComment().setText(item.getComment());
        holder.getTotal().setText(item.getTotal());
        holder.getRemove().setOnClickListener(v -> {
            new InvoicingService(ctx).removeInvoiceLine(item.getLineId());
            cartItems.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
        });
    }

    @Override
    public int getItemCount() {
        return cartItems != null ? cartItems.size() : 0;
    }
}
