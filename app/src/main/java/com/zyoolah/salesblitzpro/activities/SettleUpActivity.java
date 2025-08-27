package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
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
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CurrencyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.HttpService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SettleUpActivity extends AppCompatActivity {

    LinearLayout confirmBtn;
    RecyclerView listHolder;
    TopHeaderLayout topHeaderLayout;
    Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settle_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(getColor(R.color.offWhite));
        getWindow().setNavigationBarColor(getColor(R.color.black));

        this.handler = new Handler(this.getMainLooper());

        topHeaderLayout = findViewById(R.id.top_header);
        confirmBtn = findViewById(R.id.confirm_button);
        listHolder = findViewById(R.id.settle_up_currencies);

        topHeaderLayout.configure(true, "Settle Up", "Settling up is non-reversible.", true, true);

        confirmBtn.setOnClickListener(v -> {
            if (this.checkUnsyncedRecords()) {
                Toast.makeText(this, "Cannot close Blitz! There are unsynced records on your device.\n\nTouch the Blitz icon to start the sync process.", Toast.LENGTH_LONG).show();
            } else {
                handler.post(() -> {
                    AlertDialog alertDialog = new AlertDialog.Builder(this)
                            .setMessage("Hold on whist we end your Blitz")
                            .setTitle("Processing Request")
                            .setCancelable(false)
                            .create();
                    alertDialog.show();
                    Executor exec = Executors.newSingleThreadExecutor();
                    exec.execute(() -> {
                        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
                            HashMap<String, String> map = new HashMap<>();
                            map.put("id", new CompanyEntity(db).getCompany().getId());
                            map.put("value", new BlitzEntity(db).getCurrentBlitz().getId());
                            String response = new HttpService().postRequestFuture("endBlitz", map).get();
                            JSONObject obj = new JSONObject(response);
                            if (obj.getBoolean("response")) {
                                new BlitzEntity(db).completeBlitz(new BlitzEntity(db).getCurrentBlitz().getId());
                                this.handler.post(() -> {
                                    Intent intent = new Intent(this, RestingActivity.class);
                                    startActivity(intent);
                                    finish();
                                    Toast.makeText(this, "Blitz has been ended successfully!", Toast.LENGTH_LONG).show();
                                });
                            } else {
                                Toast.makeText(this, "Error ending blitz : " + obj.getString("message"), Toast.LENGTH_LONG).show();
                            }
                            alertDialog.dismiss();
                            // end the blitz and then go to the RestActivity

                        } catch (Exception exc) {

                        }
                    });
                });
            }
        });

        listHolder.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        GenericListAdapter adapter = new GenericListAdapter(List.of());
        listHolder.setAdapter(adapter);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            List<GenericListItemDTO> items = new ArrayList<>();
            List<IdNameDTO> currencies = new CurrencyEntity(db).getAllCurrencies();
            for (IdNameDTO currency : currencies) {
                double amount = new InvoiceEntity(db).getInvoiceByBlitz(new BlitzEntity(db).getCurrentBlitz().getId())
                        .stream()
                        .filter(a -> a.getCurrency().getId().equals(currency.getId()))
                        .mapToDouble(a -> {
                            return new InvoiceLineEntity(db).getInvoiceLinesByInvoice(a.getId())
                                    .stream()
                                    .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                                    .sum();
                        }).sum();
                items.add(new GenericListItemDTO(R.drawable.cash, currency.getName(), "Currency and amount to settle up", new DecimalFormat("0.00").format(amount)));
            }
            adapter.updateItems(items);
            adapter.notifyDataSetChanged();
        } catch (Exception exc) {
            Toast.makeText(this, "Hmmmm, we encountered an error fetching the list of currencies", Toast.LENGTH_LONG).show();
        }
    }

    public boolean checkUnsyncedRecords() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            boolean customersExist = !new CustomerEntity(db).fetchUnsynced().isEmpty();
            boolean customerVisitsExist = !new CustomerEntity(db).fetchUnsynced().isEmpty();
            boolean invoicesExist = !new InvoiceEntity(db).getUnsyncedInvoices().isEmpty();
            boolean invoiceLinesExist = !new InvoiceLineEntity(db).getUnsyncedInvoiceLines().isEmpty();
            boolean cashbookLinesExist = !new CashbookEntity(db).getUnsyncedCashbookEntries().isEmpty();
            return customersExist || customerVisitsExist || invoicesExist ||invoiceLinesExist || cashbookLinesExist;
        } catch (Exception exc) {
            exc.printStackTrace();
            return true;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        topHeaderLayout.syncUnsubscribe();
    }
}