package com.zyoolah.salesblitzpro.views;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;

public class GridViewHolder extends RecyclerView.ViewHolder {

    ImageView icon;
    TextView label;

    public GridViewHolder(@NonNull View itemView) {
        super(itemView);
        icon = itemView.findViewById(R.id.item_icon);
        label = itemView.findViewById(R.id.item_label);
    }

    public ImageView getIcon() {
        return icon;
    }

    public void setIcon(ImageView icon) {
        this.icon = icon;
    }

    public TextView getLabel() {
        return label;
    }

    public void setLabel(TextView label) {
        this.label = label;
    }
}
