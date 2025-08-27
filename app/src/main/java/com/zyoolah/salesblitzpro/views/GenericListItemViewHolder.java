package com.zyoolah.salesblitzpro.views;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.zyoolah.salesblitzpro.R;

public class GenericListItemViewHolder extends RecyclerView.ViewHolder {

    public ImageView itemImage;
    public TextView itemName;
    public TextView itemDescription;
    public TextView itemValue;

    public GenericListItemViewHolder(@NonNull View itemView) {
        super(itemView);
        itemImage = itemView.findViewById(R.id.item_image);
        itemName = itemView.findViewById(R.id.item_name);
        itemDescription = itemView.findViewById(R.id.item_description);
        itemValue = itemView.findViewById(R.id.item_value);
    }
}