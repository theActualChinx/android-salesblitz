package com.zyoolah.salesblitzpro.activities;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableMovementEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    TextView totalDue, balance, creditLimit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        TopHeaderLayout topHeaderLayout = findViewById(R.id.top_header);
        totalDue = findViewById(R.id.amount_due);
        balance = findViewById(R.id.balance);
        creditLimit = findViewById(R.id.credit_limit);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
            topHeaderLayout.configure(true, visit.getCustomer().getName(), "Currency : " + invoice.getCurrency().getName(), true);

            CustomerEntity.Customer customer = new CustomerEntity(db).getCustomerById(visit.getCustomer().getId());

            double total = new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoice.getId()).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum();
            DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
            totalDue.setText(invoice.getCurrency().getSymbol() + decimalFormat.format(total));
            balance.setText("Acc. Balance : " + invoice.getCurrency().getSymbol() + decimalFormat.format(customer.getBalance()));
            creditLimit.setText("Credit Limit : " + invoice.getCurrency().getSymbol() + decimalFormat.format(customer.getCreditLimit()));

        }
    }
}