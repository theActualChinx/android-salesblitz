package com.zyoolah.salesblitzpro.adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.models.StockCountItem;

import java.util.HashMap;
import java.util.List;

public class StockCountAdapter extends RecyclerView.Adapter<StockCountAdapter.ViewHolder> {

    private List<StockCountItem> items;
    private HashMap<String, Double> actualCounts;

    public StockCountAdapter(List<StockCountItem> items) {
        this.items = items;
        this.actualCounts = new HashMap<>();

        // Initialize actual counts with system stock values
        for (StockCountItem item : items) {
            actualCounts.put(item.getProductId(), item.getSystemStock());
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_stock_count, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StockCountItem item = items.get(position);
        holder.productName.setText(item.getProductName());
        holder.productCode.setText(item.getProductCode());
        holder.systemStock.setText(String.valueOf(item.getSystemStock()));

        // Remove any existing TextWatcher to prevent conflicts
        if (holder.textWatcher != null) {
            holder.actualCount.removeTextChangedListener(holder.textWatcher);
        }

        // Set the actual count value from our HashMap or default to system stock
        Double currentValue = actualCounts.get(item.getProductId());
        if (currentValue == null) {
            currentValue = item.getSystemStock();
            actualCounts.put(item.getProductId(), currentValue);
        }
        holder.actualCount.setText(String.valueOf(currentValue));

        // Create and set a new TextWatcher for this item
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                try {
                    double value = s.toString().isEmpty() ? 0 : Double.parseDouble(s.toString());
                    actualCounts.put(item.getProductId(), value);
                } catch (NumberFormatException e) {
                    // If parsing fails, reset to the stored value
                    Double storedValue = actualCounts.get(item.getProductId());
                    if (storedValue != null) {
                        holder.actualCount.removeTextChangedListener(holder.textWatcher);
                        holder.actualCount.setText(String.valueOf(storedValue));
                        holder.actualCount.addTextChangedListener(holder.textWatcher);
                    }
                }
            }
        };

        holder.actualCount.addTextChangedListener(holder.textWatcher);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateItems(List<StockCountItem> newItems) {
        this.items = newItems;

        // Initialize any new items
        for (StockCountItem item : newItems) {
            if (!actualCounts.containsKey(item.getProductId())) {
                actualCounts.put(item.getProductId(), item.getSystemStock());
            }
        }

        notifyDataSetChanged();
    }

    public HashMap<String, Double> getActualCounts() {
        return actualCounts;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView productName;
        TextView productCode;
        TextView systemStock;
        EditText actualCount;
        TextWatcher textWatcher;

        ViewHolder(View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.product_name);
            productCode = itemView.findViewById(R.id.product_code);
            systemStock = itemView.findViewById(R.id.system_stock);
            actualCount = itemView.findViewById(R.id.actual_count);
        }
    }
}
