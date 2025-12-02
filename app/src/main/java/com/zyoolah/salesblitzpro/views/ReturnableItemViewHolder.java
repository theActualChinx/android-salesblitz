package com.zyoolah.salesblitzpro.views;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;

public class ReturnableItemViewHolder extends RecyclerView.ViewHolder {

    private TextView returnableName;
    private TextView returnableQuantity;

    public ReturnableItemViewHolder(@NonNull View itemView) {
        super(itemView);
        returnableName = itemView.findViewById(R.id.returnable_name);
        returnableQuantity = itemView.findViewById(R.id.returnable_quantity);
    }

    public void bind(IdNameValueDTO<String> returnable) {
        returnableName.setText(returnable.getName());
        returnableQuantity.setText(returnable.getValue());
    }
}

