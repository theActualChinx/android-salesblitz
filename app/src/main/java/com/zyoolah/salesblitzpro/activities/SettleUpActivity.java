package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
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
import com.zyoolah.salesblitzpro.persistence.dtos.SellerDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CompanyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CurrencyEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.HttpService;
import com.zyoolah.salesblitzpro.services.PrintService;
import com.zyoolah.salesblitzpro.utils.SunmiPrintHelper;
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
                                this.handler.post(() -> {
                                    Intent intent = new Intent(this, RestingActivity.class);
                                    startActivity(intent);
                                    finish();
                                    Toast.makeText(this, "Blitz has been ended successfully!", Toast.LENGTH_LONG).show();

                                    try (SQLiteDatabase db2 = new DBService(this).getWritableDatabase()) {

                                        /// Print the cash up report
                                        PrintService serv = new PrintService(this);
                                        SellerDTO seller = new SellerEntity(db2).getSeller();
                                        serv.printHeader("Cash Up Report", seller.getName(), "Customer Code " + seller.getCode(), "Balance : " + seller.getBalance(), null);

                                        List<IdNameDTO> currencies = new CurrencyEntity(db2).getAllCurrencies();
                                        for (IdNameDTO currency : currencies) {
                                            double amount = new InvoiceEntity(db2).getInvoiceByBlitz(new BlitzEntity(db2).getCurrentBlitz().getId())
                                                    .stream()
                                                    .filter(a -> a.getCurrency().getId().equals(currency.getId()))
                                                    .mapToDouble(a -> {
                                                        return new InvoiceLineEntity(db2).getInvoiceLinesByInvoice(a.getId())
                                                                .stream()
                                                                .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                                                                .sum();
                                                    }).sum();
                                            new PrintService(this).printLine(currency.getName(), "$" + new DecimalFormat("0.00").format(amount));
                                        }

                                        SunmiPrintHelper.getInstance().print3Line();

                                        BlitzEntity.Blitz blitz = new BlitzEntity(db2).getCurrentBlitz();
                                        serv.printHeader("End of Day Report", "Seller : " + seller.getName(), "Customer Code " + seller.getCode(), "Blitz : " + blitz.getChannel() + " - " + blitz.getRoute(), null);
                                        /// here
                                        for (IdNameDTO product : new ProductEntity(db2).getAllProducts()) {
                                            double sum = new InvoiceLineEntity(db2).getInvoiceLinesByBlitz(blitz.getId(), product.getId())
                                                    .stream()
                                                    .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                                                    .sum();
                                            double count = new InvoiceLineEntity(db2).getInvoiceLinesByBlitz(blitz.getId(), product.getId())
                                                    .stream()
                                                    .mapToDouble(InvoiceLineEntity.InvoiceLine::getQuantity)
                                                    .sum();
                                            if (sum > 0) {
                                                ProductEntity.Product prod = new ProductEntity(db2).getProductItemById(product.getId() + "");
                                                serv.printLine(prod.getCode() + " x " + count, "$" + new DecimalFormat("0.00").format(sum));
                                            }
                                        }

                                        new BlitzEntity(db2).completeBlitz(new BlitzEntity(db2).getCurrentBlitz().getId());
                                        SunmiPrintHelper.getInstance().print3Line();
                                    }

                                });
                            } else {
                                Toast.makeText(this, "Error ending blitz : " + obj.getString("message"), Toast.LENGTH_LONG).show();
                            }
                            alertDialog.dismiss();
                            // end the blitz and then go to the RestActivity

                        } catch (Exception exc) {
                            exc.printStackTrace();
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
            Log.i("Unsynced", "Customers exist: " + customersExist);
            boolean customerVisitsExist = new CustomerVisitEntity(db).getUnsyncedVisitCount() > 0;
            Log.i("Unsynced", "Customer visits exist: " + customerVisitsExist);
            boolean invoiceLinesExist = new InvoiceLineEntity(db).getCountUnsyncedInvoiceLines() > 0;
            Log.i("Unsynced", "Invoice lines exist: " + invoiceLinesExist);
            boolean cashbookLinesExist = !new CashbookEntity(db).getUnsyncedCashbookEntries().isEmpty();
            Log.i("Unsynced", "Cashbook lines exist: " + cashbookLinesExist);
            return customersExist || customerVisitsExist ||invoiceLinesExist || cashbookLinesExist;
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