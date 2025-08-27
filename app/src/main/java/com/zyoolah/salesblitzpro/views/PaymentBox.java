package com.zyoolah.salesblitzpro.views;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.zyoolah.salesblitzpro.R;
import com.zyoolah.salesblitzpro.activities.TransactionCompletedActivity;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PaymentMethodEntity;
import com.zyoolah.salesblitzpro.services.CashbookService;
import com.zyoolah.salesblitzpro.services.DBService;

import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;

public class PaymentBox extends LinearLayout {

    Spinner paymentMethodSpinner;
    EditText amountEditText;
    LinearLayout paymentReceivedButton;
    Context context;

    public PaymentBox(Context context) {
        super(context);
        init(context);
    }

    public PaymentBox(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public PaymentBox(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public PaymentBox(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    private void init(Context ctx) {
        this.context = ctx;
        View view = LayoutInflater.from(ctx).inflate(R.layout.payment_box, this, true);
        paymentMethodSpinner = view.findViewById(R.id.payment_method_spinner);
        amountEditText = view.findViewById(R.id.amount);
        paymentReceivedButton = view.findViewById(R.id.payment_received_button);

        amountEditText.setEnabled(false);

        paymentReceivedButton.setOnClickListener(v -> {
            this.setEnabled(false);
            try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
                DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
                String amount = amountEditText.getText().toString();
                amount = amount.replace(",", ".").replace(" ", "");
                Log.d("PaymentBox", "Processing payment of amount: " + amount);
                new CashbookService(ctx).receiveCash(new InvoiceEntity(db).getCurrentInvoice().getId(),
                        paymentMethodSpinner.getSelectedItem().toString(),
                        Double.parseDouble(decimalFormat.format(Double.parseDouble(amount))));
                Toast.makeText(ctx, "Payment processed successfully", Toast.LENGTH_SHORT).show();
                paymentReceived();
            } catch (Exception exc) {
                exc.printStackTrace();
                ((Activity) ctx).runOnUiThread(() -> {
                    Toast.makeText(ctx, "Failed to process payment: " + exc.getMessage(), Toast.LENGTH_SHORT).show();
                });
                this.setEnabled(true);
            }
        });

        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            List<IdNameDTO> paymentMethods = new PaymentMethodEntity(db).getAllPaymentMethods();
            ArrayAdapter<String> adapter = new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_item,
                    paymentMethods.stream().map(IdNameDTO::getName).collect(Collectors.toList()));
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            paymentMethodSpinner.setAdapter(adapter);

            DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            double total = new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoice.getId()).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum();
            amountEditText.setEnabled(false);
            amountEditText.setText(decimalFormat.format(total));

        } catch (Exception ignored) {
            ((Activity) ctx).runOnUiThread(() -> {
                Toast.makeText(ctx, "Failed to load payment methods", Toast.LENGTH_SHORT).show();
            });
        }
    }

    public void processPayment(String invoice) {

    }

    public void paymentReceived() {
        Intent intent = new Intent(getContext(), TransactionCompletedActivity.class);
        ((Activity) context).startActivity(intent);
        ((Activity) context).finish();
    }

}
