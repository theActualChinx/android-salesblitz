package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.dtos.CashbookDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.InvoicingService;
import com.zyoolah.salesblitzpro.services.SyncService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CustomerViewActivity extends AppCompatActivity {

    TextView creditLimit, balance;
    Spinner spinner;
    List<CashbookDTO> cashbooks;
    LinearLayout endVisit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setNavigationBarColor(getColor(R.color.black));

        gotoInvoiceView();

        TopHeaderLayout header = findViewById(R.id.top_header);
        TextView balance = findViewById(R.id.balance);
        TextView credit_limit = findViewById(R.id.credit_limit);
        endVisit = findViewById(R.id.end_visit);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
            header.configure(false, visit.getCustomer().getName(), "Visit started on " + visit.getStartTimeAsDate().toString().split(" GMT")[0], true);

            CustomerEntity.Customer customerInfo = new CustomerEntity(db).getCustomerById(visit.getCustomer().getId());
            balance.setText(String.format("%s", new DecimalFormat("0.00").format(customerInfo.getBalance())));
            credit_limit.setText(String.format("%s", new DecimalFormat("0.00").format(customerInfo.getCreditLimit())));

            cashbooks = new CashbookEntity(db).getCashbooks();

            spinner = findViewById(R.id.currency_spinner);
            spinner.setAdapter(new ArrayAdapter<>(this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, cashbooks.stream().map(CashbookDTO::getName).collect(Collectors.toList())));

        } catch(Exception exc) {
            exc.printStackTrace();
            header.configure(false, "Error loading visit", "There was an error loading the customer visit", true);
        }
    }

    public void startSale(View view) {
        view.setVisibility(View.GONE);
        try {
            if (spinner.getSelectedItem() != null) {
                String cashbookId = cashbooks.get(spinner.getSelectedItemPosition()).getId();
                new InvoicingService(this).createInvoice(UUID.fromString(cashbookId));
                this.gotoInvoiceView();
            }
        } catch (Exception exc) {
            exc.printStackTrace();
            Toast.makeText(this, "Error starting sale: " + exc.getMessage(), Toast.LENGTH_LONG).show();
            view.setVisibility(View.VISIBLE);
        }
    }

    public void gotoInvoiceView() {
        if (new InvoicingService(this).getCurrentInvoice() != null) {
            Intent intent = new Intent(this, InvoicingActivity.class);
            startActivity(intent);
            finish();
        }
    }

    public void endVisit(View view) {
        try (SQLiteDatabase db = new DBService(this).getWritableDatabase()) {
            view.setVisibility(View.GONE);
            new CustomerVisitEntity(db).endActiveVisit();
            new SyncService(this).syncAll();
            Intent intent = new Intent(this, MenuActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception exc) {
            exc.printStackTrace();
            Toast.makeText(this, "Error ending visit: " + exc.getMessage(), Toast.LENGTH_LONG).show();
            view.setVisibility(View.VISIBLE);
        }
    }

}