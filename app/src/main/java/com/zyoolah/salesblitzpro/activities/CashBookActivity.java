package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.adapters.GenericListAdapter;
import com.zyoolah.salesblitzpro.persistence.dtos.GenericListItemDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CurrencyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.StockMovementEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CashBookActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GenericListAdapter adapter;
    private List<GenericListItemDTO> allTransactions;
    private List<GenericListItemDTO> filteredTransactions;
    private List<IdNameDTO> currencies = new ArrayList<>();

    private DecimalFormat decimalFormat = new DecimalFormat("0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cash_book);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(getColor(R.color.offWhite));
        getWindow().setNavigationBarColor(getColor(R.color.black));

        currencies.add(new IdNameDTO(null, "All Currencies"));

        // Header setup
        TopHeaderLayout header = findViewById(R.id.top_header);
        header.configure(true, "Cash Book", "Track cash transactions and balance", true);


        // Currency filter setup
        Spinner currencyFilter = findViewById(R.id.currency_filter);
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            this.currencies = new CurrencyEntity(db).getAllCurrencies();

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, currencies.stream().map(IdNameDTO::getName).toArray(String[]::new));
            currencyFilter.setAdapter(spinnerAdapter);

            this.allTransactions = this.filteredTransactions = new CashbookEntity(db).getCashbookEntriesByBlitz(new BlitzEntity(db).getCurrentBlitz().getId()).stream().map(a -> {
                return new GenericListItemDTO(R.drawable.coins, a.getVisit().getCustomerName(), "Payment Method : " + a.getPaymentMethod().getName(), decimalFormat.format(a.getAmount()));
            }).collect(Collectors.toList());
        }

        // RecyclerView setup
        recyclerView = findViewById(R.id.transactions_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Set up adapter
        adapter = new GenericListAdapter(filteredTransactions);
        recyclerView.setAdapter(adapter);

        // Set up currency filter listener
        currencyFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                filterTransactionsByCurrency(currencies.get(position).getId());
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void filterTransactionsByCurrency(UUID selectedCurrency) {
        filteredTransactions.clear();

        if (selectedCurrency == null) {
            filteredTransactions.addAll(allTransactions);
        } else {
            try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
                filteredTransactions.addAll(new InvoiceEntity(db).getInvoiceByBlitz(new BlitzEntity(db).getCurrentBlitz().getId()).stream()
                    .filter(invoice -> invoice.getCurrency().getId().toString().equals(selectedCurrency.toString()))
                    .map(invoice -> {
                        CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getCustomerVisitById(invoice.getVisitId());
                        String description = visit.getCustomer().getName();
                        String amount = invoice.getCurrency().getSymbol() + decimalFormat.format(new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoice.getId()).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum());
                        return new GenericListItemDTO(R.drawable.coins, description, "Date : " + visit.getStartTimeAsDate().toString().split("GMT")[0], amount);
                    }).collect(Collectors.toList()));
            }
        }

        adapter.notifyDataSetChanged();
    }

    public void goToSettleUp(View view) {
        Intent intent = new Intent(this, SettleUpActivity.class);
        startActivity(intent);
    }
}
