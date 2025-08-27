package com.zyoolah.salesblitzpro.views;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;

public class CartItemViewHolder extends RecyclerView.ViewHolder {

    ImageView remove;
    TextView productName, comment, total;

    public CartItemViewHolder(@NonNull View itemView) {
        super(itemView);
        remove = itemView.findViewById(R.id.cart_item_remove);
        productName = itemView.findViewById(R.id.cart_item_product);
        comment = itemView.findViewById(R.id.cart_item_comment);
        total = itemView.findViewById(R.id.cart_item_total);
    }

    public ImageView getRemove() {
        return remove;
    }

    public void setRemove(ImageView remove) {
        this.remove = remove;
    }

    public TextView getProductName() {
        return productName;
    }

    public void setProductName(TextView productName) {
        this.productName = productName;
    }

    public TextView getComment() {
        return comment;
    }

    public void setComment(TextView comment) {
        this.comment = comment;
    }

    public TextView getTotal() {
        return total;
    }

    public void setTotal(TextView total) {
        this.total = total;
    }
}
