package com.zyoolah.salesblitzpro.views;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;

public class ReceiptItemViewHolder extends RecyclerView.ViewHolder {

    private TextView productName;
    private TextView productNumber;
    private TextView qtyPrice;
    private TextView lineTotal;

    public ReceiptItemViewHolder(@NonNull View itemView) {
        super(itemView);
        productName = itemView.findViewById(R.id.receipt_item_product_name);
        productNumber = itemView.findViewById(R.id.receipt_item_product_number);
        qtyPrice = itemView.findViewById(R.id.receipt_item_qty_price);
        lineTotal = itemView.findViewById(R.id.receipt_item_line_total);
    }

    public TextView getProductName() {
        return productName;
    }

    public TextView getProductNumber() {
        return productNumber;
    }

    public TextView getQtyPrice() {
        return qtyPrice;
    }

    public TextView getLineTotal() {
        return lineTotal;
    }
}
