package com.zyoolah.salesblitzpro.activities;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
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
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InvoiceViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_view);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        // Get invoice details from intent
        String invoiceId = getIntent().getStringExtra("invoice_id");
        Log.i("INVOICING", "Invoice ID: " + invoiceId);

        // Invoice details setup
        TextView invoiceDate = findViewById(R.id.invoice_date_value);
        TextView invoiceStatus = findViewById(R.id.invoice_status_value);
        TextView totalValue = findViewById(R.id.total_value);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {

            // Header setup with invoice number
            TopHeaderLayout header = findViewById(R.id.top_header);

            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getInvoiceById(invoiceId);
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getCustomerVisitById(invoice.getVisitId());

            header.configure(true, visit.getCustomer().getName(), "Invoice details and line items", true);

            invoiceDate.setText(visit.getStartTimeAsDate().toString().toString().split("GMT")[0]);
            invoiceStatus.setText(invoice.getCancelled() ? "Cancelled" : invoice.getCompleted() ? "Completed" : "Pending");
            totalValue.setText(invoice.getCurrency().getSymbol() + new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoiceId).stream().mapToDouble(a -> a.getLinePrice()).sum());

            // RecyclerView setup for line items
            RecyclerView recyclerView = findViewById(R.id.line_items_recycler_view);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

            List<GenericListItemDTO> lineItems = new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoiceId)
                    .stream()
                    .map(a -> new GenericListItemDTO(R.drawable.shopping_bag, a.getProduct().getName(), "Qty: " + a.getQuantity() + " " + invoice.getCurrency().getSymbol() + a.getUnitPrice() + " item", a.getLinePrice() + ""))
                    .collect(Collectors.toList());

            GenericListAdapter adapter = new GenericListAdapter(lineItems);
            recyclerView.setAdapter(adapter);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
