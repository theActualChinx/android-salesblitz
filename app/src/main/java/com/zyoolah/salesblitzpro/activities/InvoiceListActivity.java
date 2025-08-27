package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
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
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InvoiceListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private GenericListAdapter adapter;
    private List<GenericListItemDTO> allInvoices;
    private List<GenericListItemDTO> filteredInvoices;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_invoice_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Header setup
        TopHeaderLayout header = findViewById(R.id.top_header);
        header.configure(true, "Invoice List", "View and manage your invoices", true);

        // Invoice status filter setup
        Spinner statusFilter = findViewById(R.id.invoice_status_filter);
        String[] invoiceStatuses = {"All Invoices", "Paid", "Cancelled"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, invoiceStatuses);
        statusFilter.setAdapter(spinnerAdapter);

        // RecyclerView setup
        recyclerView = findViewById(R.id.invoices_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize invoices data
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            allInvoices = new InvoiceEntity(db).getInvoiceByBlitz(new BlitzEntity(db).getCurrentBlitz().getId()).stream().map(invoice -> {
                CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getCustomerVisitById(invoice.getVisitId());
                return new GenericListItemDTO(
                        R.drawable.chart, // Replace with actual invoice icon
                        visit.getCustomer().getName(),
                        "Currency: " + invoice.getCurrency().getName() + "\nDate: " + visit.getStartTimeAsDate().toString().split("GMT")[0],
                        invoice.getCurrency().getSymbol() + new DecimalFormat("0.00").format(
                                new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoice.getId())
                                        .stream()
                                        .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                                        .sum()
                        ),
                        invoice.getId()
                );
            }).collect(Collectors.toList());
        }
        filteredInvoices = new ArrayList<>(allInvoices);

        // Set up adapter with click listener
        adapter = new GenericListAdapter(filteredInvoices, (position, item) -> {
            // Navigate to InvoiceViewActivity
            Intent intent = new Intent(InvoiceListActivity.this, InvoiceViewActivity.class);
            intent.putExtra("invoice_id", item.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Set up status filter listener
        statusFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                filterInvoicesByStatus(invoiceStatuses[position]);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void filterInvoicesByStatus(String selectedStatus) {
        filteredInvoices.clear();

        if (selectedStatus.equals("All Invoices")) {
            filteredInvoices.addAll(allInvoices);
        } else {
            try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
                if (selectedStatus.equals("Paid")) {
                    filteredInvoices.addAll(new InvoiceEntity(db).getInvoiceByBlitz(new BlitzEntity(db).getCurrentBlitz().getId()).stream()
                            .filter(invoice -> !invoice.getCancelled() && invoice.getCompleted())
                            .map(this::convertInvoice)
                            .collect(Collectors.toList()));
                } else if (selectedStatus.equals("Cancelled")) {
                    filteredInvoices.addAll(new InvoiceEntity(db).getInvoiceByBlitz(new BlitzEntity(db).getCurrentBlitz().getId()).stream()
                            .filter(InvoiceEntity.Invoice::getCancelled)
                            .map(this::convertInvoice)
                            .collect(Collectors.toList()));
                }
            }
        }

        adapter.notifyDataSetChanged();
    }

    private GenericListItemDTO convertInvoice(InvoiceEntity.Invoice invoice) {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getCustomerVisitById(invoice.getVisitId());
            String description = "Currency : " + invoice.getCurrency().getName() + "\nDate: " + visit.getStartTimeAsDate().toString().split("GMT")[0];
            String amount = invoice.getCurrency().getSymbol() + new DecimalFormat("0.00").format(new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoice.getId()).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum());
            return new GenericListItemDTO(R.drawable.chart, visit.getCustomer().getName(), description, amount);
        } catch (Exception e) {
            e.printStackTrace();
            return new GenericListItemDTO(R.drawable.chart, "Error", "Unable to load invoice details", "0.00");
        }
    }

}
