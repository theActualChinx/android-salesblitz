package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.zyoolah.salesblitzpro.adapters.CartItemAdapter;
import com.zyoolah.salesblitzpro.persistence.dtos.CartItemDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PriceListEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ProductEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.InvoicingService;
import com.zyoolah.salesblitzpro.services.ProductService;
import com.zyoolah.salesblitzpro.services.StockMovementService;
import com.zyoolah.salesblitzpro.services.SyncWorker;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.stream.Collectors;

public class InvoicingActivity extends AppCompatActivity {

    Spinner products;
    EditText quantityLeft, price, quantity;
    LinearLayout addProduct, empty;
    RecyclerView cartItems;
    String invoiceId;
    TextView totalAmountTextView, cancelInvoice;
    TopHeaderLayout header;

    // Timer for updating total amount
    private Timer totalUpdateTimer;
    private TimerTask totalUpdateTask;

    List<IdNameDTO> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoicing);
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setNavigationBarColor(getColor(R.color.black));
        getWindow().setStatusBarColor(getColor(R.color.offWhite));

        SyncWorker.syncNow(this);

        products = findViewById(R.id.products);
        quantityLeft = findViewById(R.id.quantity_left);
        price = findViewById(R.id.price);
        quantity = findViewById(R.id.quantity);
        addProduct = findViewById(R.id.add_to_cart_btn);
        cartItems = findViewById(R.id.cart_items);
        empty = findViewById(R.id.cart_empty);
        totalAmountTextView = findViewById(R.id.total_amount);
        header = findViewById(R.id.top_header);
        cancelInvoice = findViewById(R.id.cancel_invoice);

        cancelInvoice.setOnClickListener(v -> {
            try (SQLiteDatabase db = new DBService(this).getWritableDatabase()) {
                new InvoicingService(this).cancelInvoice(new InvoiceEntity(db).getCurrentInvoice().getId());
                Intent intent = new Intent(this, CustomerViewActivity.class);
                startActivity(intent);
                finish();
            } catch (Exception e) {
                Log.e("InvoicingActivity", "Error cancelling invoice: " + e.getMessage());
            }
        });

        LinearLayoutManager mgr = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        mgr.setSmoothScrollbarEnabled(true);
        cartItems.setLayoutManager(mgr);

        // Start timer to update total every second
        startTotalUpdateTimer();



        addProduct.setOnClickListener(v -> {
            if (products.getSelectedItemPosition() == 0) {
                products.requestFocus();
                products.performClick();
                return;
            }
            if (quantity.getText().toString().isEmpty()) {
                quantity.requestFocus();
                quantity.setError("Please enter a quantity");
                return;
            }
            if (Double.valueOf(quantity.getText().toString()) <= 0) {
                quantity.requestFocus();
                quantity.setError("Quantity must be greater than 0");
                return;
            }
            if (Double.valueOf(quantityLeft.getText().toString()) < Double.valueOf(quantity.getText().toString())) {
                quantity.requestFocus();
                quantity.setError("Quantity exceeds available stock");
                return;
            }
            addToCart();
        });

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {

            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            invoiceId = invoice.getId();
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();

            this.checkCart();
            this.updateCart();

            List<String> products = new ArrayList<>();
            products.add("Select Product");
            productList = new ProductEntity(db).getAllProducts().stream().filter(a -> new StockMovementService(this).getStockLeft(a.getId().toString()) > 0).collect(Collectors.toList());
            products.addAll(productList.stream().map(IdNameDTO::getName).collect(Collectors.toList()));

            header.configure(false, visit.getCustomer().getName(), "Currency : " + invoice.getCurrency().getName(), true);

            List<PriceListEntity.Price> prices = new PriceListEntity(db).getAllPrices();
            if (!prices.isEmpty()) {
                Log.i("InvoicingActivity", "Prices found: " + prices.size());
                prices.stream().peek(a -> {
                    Log.i("Price", "Price: " + a.getPrice() + ", Product: " + a.getProductId() + ", Min Amount: " + a.getMinAmount() + ", Max Amount: " + a.getMaxAmount());
                });
            } else {
                Log.i("InvoicingActivity", "No prices found");
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, products);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            this.products.setAdapter(adapter);

        }

        this.products.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    try (SQLiteDatabase db = new DBService(InvoicingActivity.this).getReadableDatabase()) {
                        IdNameDTO selectedProduct = productList.get(position - 1);
                        InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
                        quantityLeft.setText(String.valueOf(new StockMovementService(InvoicingActivity.this).getStockLeft(selectedProduct.getId().toString())));
                        price.setText(String.valueOf(new ProductService(InvoicingActivity.this).getProductPrice(selectedProduct.getId().toString(), invoice.getCurrency().getId().toString(), quantity.getText().toString().isEmpty() ? 0 : Double.valueOf(quantity.getText().toString()))));
                    } catch (Exception exc) {
                        exc.printStackTrace();
                        quantityLeft.setText("");
                        price.setText("");
                    }
                } else {
                    quantityLeft.setText("");
                    price.setText("");
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                price.setText("");
                quantityLeft.setText("");
            }
        });

    }

    private void checkCart() {
        if (new InvoicingService(this).getInvoiceLines(invoiceId).isEmpty()) {
            empty.setVisibility(View.VISIBLE);
            cartItems.setVisibility(View.GONE);
        } else {
            empty.setVisibility(View.GONE);
            cartItems.setVisibility(View.VISIBLE);
        }
    }

    private void addToCart() {
        String productId = productList.get(products.getSelectedItemPosition() - 1).getId().toString();
        String quantityText = quantity.getText().toString();
        if (productId != null && !productId.isEmpty() && !quantityText.isEmpty()) {
            new InvoicingService(this).addInvoiceLine(productId, Double.valueOf(quantityText));
            quantity.setText("");
            products.setSelection(0);
        }
        updateCart();
    }

    private void updateCart() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            List<InvoiceLineEntity.InvoiceLine> lines = new InvoicingService(this).getInvoiceLines(new InvoiceEntity(db).getCurrentInvoice().getId());
            if (!lines.isEmpty()) {
                List<CartItemDTO> cartItemsList = lines.stream().map(a -> {
                    InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
                    DecimalFormat df = new DecimalFormat("#,##0.00");
                    return new CartItemDTO(a.getId(), a.getProduct().getName(), a.getQuantity() + " @ " + invoice.getCurrency().getSymbol() + df.format(a.getUnitPrice()), invoice.getCurrency().getSymbol() + df.format(a.getLinePrice()));
                }).collect(Collectors.toList());
                Log.i("InvoicingActivity", "Cart items: " + cartItemsList.size());
                if (!cartItemsList.isEmpty()) {
                    CartItemAdapter adapter = new CartItemAdapter(this, cartItemsList);
                    cartItems.setAdapter(adapter);
                }
                checkCart();
            }
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }

    /**
     * Start a timer that updates the total amount TextView every second
     */
    private void startTotalUpdateTimer() {
        totalUpdateTimer = new Timer();
        totalUpdateTask = new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(() -> updateTotalDisplay());
            }
        };
        // Schedule the task to run every 1000ms (1 second)
        totalUpdateTimer.scheduleAtFixedRate(totalUpdateTask, 0, 1000);
    }

    /**
     * Update the total amount display with current invoice total
     */
    private void updateTotalDisplay() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            String currencySymbol = invoice.getCurrency().getSymbol();
            List<InvoiceLineEntity.InvoiceLine> lines = new InvoicingService(this).getInvoiceLines(invoice.getId());
            this.totalAmountTextView.setText(currencySymbol + new DecimalFormat("#,##0.00").format(lines.stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum()));
        } catch (Exception e) {
            Log.e("InvoicingActivity", "Error updating total: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        // Cancel the timer when activity is destroyed to prevent memory leaks
        if (totalUpdateTimer != null) {
            totalUpdateTimer.cancel();
            totalUpdateTimer = null;
        }
        if (totalUpdateTask != null) {
            totalUpdateTask.cancel();
            totalUpdateTask = null;
        }
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Cancel the timer when activity is paused to prevent unnecessary updates
        if (totalUpdateTimer != null) {
            totalUpdateTimer.cancel();
            totalUpdateTimer = null;
        }
        if (totalUpdateTask != null) {
            totalUpdateTask.cancel();
            totalUpdateTask = null;
        }
    }

    public void startPayment(View view) {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            // Check if there are any returnables available
            com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity returnableEntity =
                new com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity(db);
            List<com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity.Returnable> returnables =
                returnableEntity.getAllReturnables();

            if (returnables != null && !returnables.isEmpty()) {
                // Go to returnables drop-off page
                Intent intent = new Intent(this, InvoiceReturnablesActivity.class);
                startActivity(intent);
            } else {
                // No returnables, print invoice and go directly to payment
                printInvoiceWithoutReturnables();
                Intent intent = new Intent(this, PaymentActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Log.e("InvoicingActivity", "Error starting payment: " + e.getMessage());
            // Fallback to direct payment
            Intent intent = new Intent(this, PaymentActivity.class);
            startActivity(intent);
        }
    }

    private void printInvoiceWithoutReturnables() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
            com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity.Customer customer =
                new com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity(db)
                    .getCustomerById(visit.getCustomer().getId());
            List<InvoiceLineEntity.InvoiceLine> lines = new InvoicingService(this)
                    .getInvoiceLines(invoice.getId());

            com.zyoolah.salesblitzpro.services.PrintService printService =
                new com.zyoolah.salesblitzpro.services.PrintService(this);

            // Print header
            printService.printHeader("INVOICE",
                    customer.getName(),
                    "Customer ID: " + customer.getId(),
                    "Tel: " + (customer.getPhoneNumber() != null ? customer.getPhoneNumber() : "N/A"),
                    invoice.getId());

            // Print invoice lines
            List<com.zyoolah.salesblitzpro.services.PrintService.PrintLineDTO> printLines = lines.stream()
                    .map(line -> new com.zyoolah.salesblitzpro.services.PrintService.PrintLineDTO(
                            line.getProduct().getName(),
                            line.getProduct().getCode(),
                            line.getQuantity(),
                            line.getUnitPrice()))
                    .collect(Collectors.toList());

            if (!printLines.isEmpty()) {
                printService.printLines(printLines);
            }

            // Print total
            double total = lines.stream()
                    .mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice)
                    .sum();
            printService.printTotal("Invoice Total",
                    invoice.getCashbook().getSymbol() + new DecimalFormat("0.00").format(total));

            // Print empty returnables section
            printService.printLine("RETURNABLES DROPPED OFF", "None");

            // Print footer
            printService.printFooter(
                    "Thank you for your business",
                    "Goods sold are not returnable",
                    "");

        } catch (Exception e) {
            Log.e("InvoicingActivity", "Error printing invoice: " + e.getMessage());
        }
    }
}