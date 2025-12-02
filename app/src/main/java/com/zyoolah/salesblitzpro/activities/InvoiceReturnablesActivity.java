package com.zyoolah.salesblitzpro.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.adapters.ReturnableItemAdapter;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity;
import com.zyoolah.salesblitzpro.services.DBService;
import com.zyoolah.salesblitzpro.services.InvoicingService;
import com.zyoolah.salesblitzpro.services.PrintService;
import com.zyoolah.salesblitzpro.services.ReturnablesService;
import com.zyoolah.salesblitzpro.views.TopHeaderLayout;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class InvoiceReturnablesActivity extends AppCompatActivity {

    private Spinner returnableSpinner;
    private EditText quantityEditText;
    private Button addReturnableButton;
    private Button continueButton;
    private RecyclerView returnablesRecyclerView;
    private LinearLayout emptyView;
    private TopHeaderLayout header;

    private List<ReturnableEntity.Returnable> returnablesList;
    private ReturnableItemAdapter adapter;
    private String customerId;
    private String invoiceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_invoice_returnables);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setNavigationBarColor(getColor(R.color.black));

        returnableSpinner = findViewById(R.id.returnable_spinner);
        quantityEditText = findViewById(R.id.returnable_quantity);
        addReturnableButton = findViewById(R.id.add_returnable_button);
        continueButton = findViewById(R.id.continue_button);
        returnablesRecyclerView = findViewById(R.id.returnables_recycler);
        emptyView = findViewById(R.id.empty_returnables);
        header = findViewById(R.id.top_header);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        returnablesRecyclerView.setLayoutManager(layoutManager);

        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();

            customerId = visit.getCustomer().getId().toString();
            invoiceId = invoice.getId();

            header.configure(true, "Returnables Drop-off", visit.getCustomer().getName(), false);

            // Load returnables
            returnablesList = new ReturnableEntity(db).getAllReturnables();
            List<String> returnableNames = new ArrayList<>();
            returnableNames.add("Select Returnable");
            returnableNames.addAll(returnablesList.stream()
                    .map(ReturnableEntity.Returnable::getName)
                    .collect(Collectors.toList()));

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, returnableNames);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            returnableSpinner.setAdapter(spinnerAdapter);
        } catch (Exception e) {
            Log.e("InvoiceReturnables", "Error loading data: " + e.getMessage());
            Toast.makeText(this, "Error loading returnables", Toast.LENGTH_SHORT).show();
        }

        addReturnableButton.setOnClickListener(v -> addReturnable());
        continueButton.setOnClickListener(v -> continueToPayment());

        updateReturnablesList();
    }

    private void addReturnable() {
        if (returnableSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a returnable", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantityStr = quantityEditText.getText().toString().trim();
        if (quantityStr.isEmpty()) {
            quantityEditText.setError("Please enter quantity");
            return;
        }

        double quantity;
        try {
            quantity = Double.parseDouble(quantityStr);
            if (quantity <= 0) {
                quantityEditText.setError("Quantity must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            quantityEditText.setError("Invalid quantity");
            return;
        }

        ReturnableEntity.Returnable selectedReturnable =
                returnablesList.get(returnableSpinner.getSelectedItemPosition() - 1);

        ReturnablesService service = new ReturnablesService(this);
        double result = service.createReturnableTransaction(
                selectedReturnable.getId(), customerId, quantity);

        if (result > 0) {
            Toast.makeText(this, "Returnable added successfully", Toast.LENGTH_SHORT).show();
            quantityEditText.setText("");
            returnableSpinner.setSelection(0);
            updateReturnablesList();
        } else {
            Toast.makeText(this, "Failed to add returnable", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateReturnablesList() {
        ReturnablesService service = new ReturnablesService(this);
        List<IdNameValueDTO<String>> movements = service.getCustomerReturnableMovements(customerId);

        if (movements.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            returnablesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            returnablesRecyclerView.setVisibility(View.VISIBLE);

            if (adapter == null) {
                adapter = new ReturnableItemAdapter(this, movements, this::deleteReturnable);
                returnablesRecyclerView.setAdapter(adapter);
            } else {
                adapter.updateData(movements);
            }
        }
    }

    private void deleteReturnable(IdNameValueDTO<String> returnable) {
        ReturnablesService service = new ReturnablesService(this);
        service.deleteMovement(returnable.getId(), true);
        updateReturnablesList();
    }

    private void continueToPayment() {
        // Print invoice with returnables
        printInvoiceWithReturnables();

        // Go to payment activity
        Intent intent = new Intent(this, PaymentActivity.class);
        startActivity(intent);
        finish();
    }

    private void printInvoiceWithReturnables() {
        try (SQLiteDatabase db = new DBService(this).getReadableDatabase()) {
            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
            CustomerEntity.Customer customer = new CustomerEntity(db).getCustomerById(visit.getCustomer().getId());
            List<InvoiceLineEntity.InvoiceLine> lines = new InvoicingService(this)
                    .getInvoiceLines(invoice.getId());

            PrintService printService = new PrintService(this);

            // Print header
            printService.printHeader("INVOICE",
                    customer.getName(),
                    "Customer ID: " + customer.getId(),
                    "Tel: " + (customer.getPhoneNumber() != null ? customer.getPhoneNumber() : "N/A"),
                    invoice.getId());

            // Print invoice lines
            List<PrintService.PrintLineDTO> printLines = lines.stream()
                    .map(line -> new PrintService.PrintLineDTO(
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

            // Print returnables section
            ReturnablesService returnablesService = new ReturnablesService(this);
            List<IdNameValueDTO<String>> returnables = returnablesService
                    .getCustomerReturnableMovements(customerId);

            if (!returnables.isEmpty()) {
                printService.printLine("RETURNABLES DROPPED OFF", "");
                for (IdNameValueDTO<String> ret : returnables) {
                    printService.printLine(ret.getName(), ret.getValue());
                }
            } else {
                printService.printLine("RETURNABLES DROPPED OFF", "None");
            }

            // Print footer
            printService.printFooter(
                    "Thank you for your business",
                    "Goods sold are not returnable",
                    "");

        } catch (Exception e) {
            Log.e("InvoiceReturnables", "Error printing invoice: " + e.getMessage());
            Toast.makeText(this, "Error printing invoice", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        // Go back to invoicing activity
        super.onBackPressed();
    }
}

