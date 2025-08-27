package com.zyoolah.salesblitzpro.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.CategoryContributionDTO;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CategoryContributionAdapter extends RecyclerView.Adapter<CategoryContributionAdapter.ViewHolder> {

    private List<CategoryContributionDTO> categoryList;
    private Context context;

    public CategoryContributionAdapter(Context context, List<CategoryContributionDTO> categoryList) {
        this.context = context;
        this.categoryList = categoryList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_contribution, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryContributionDTO category = categoryList.get(position);

        holder.categoryName.setText(category.getCategoryName());

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.getDefault());
        currencyFormat.setMaximumFractionDigits(2);
        holder.salesAmount.setText(currencyFormat.format(category.getAmount()));

        holder.invoiceCount.setText(String.format("%d invoices", category.getInvoiceCount()));

        // Set percentage in progress bar and percentage text
        holder.progressBar.setProgress((int) category.getPercentage());
        holder.percentage.setText(String.format("%.1f%%", category.getPercentage()));
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView categoryName, salesAmount, invoiceCount, percentage;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.category_name);
            salesAmount = itemView.findViewById(R.id.sales_amount);
            invoiceCount = itemView.findViewById(R.id.invoice_count);
            percentage = itemView.findViewById(R.id.percentage);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }
    }
}
