package com.zyoolah.salesblitzpro.services;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;

import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.PaymentDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.PaymentEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;

public class PaymentService {

    private Context ctx;
    DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    public PaymentService(Context context) {
        this.ctx = context;
    }

    public void receivePayment(String invoiceId, String cashbookId, double amount) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            if (cashbookId == null || cashbookId.isEmpty()) {
                throw new IllegalArgumentException("Cashbook ID cannot be empty");
            }
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }

            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
            double invoicedAmount = new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoiceId).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum();

            if (invoice.getFullyPaid())  {
                ((Activity) this.ctx).runOnUiThread(() -> {
                    Toast.makeText(this.ctx, "Cannot process the payment. The invoice is already fully paid", Toast.LENGTH_LONG).show();
                });
                return;
            }

            // capture the payment
            PaymentEntity paymentEntity = new PaymentEntity(db);
            String paymentId = UUID.randomUUID().toString();
            paymentEntity.insertPayment(
                paymentId,
                new BlitzEntity(db).getCurrentBlitz().getId(),
                new CustomerVisitEntity(db).getActiveVisit().getId(),
                invoice.getId(),
                cashbookId,
                amount,
                amount / invoicedAmount * 100);

            // check if the payment settles the invoice
            double totalPaid = paymentEntity.getPaymentsByInvoice(invoiceId).stream().mapToDouble(PaymentDTO::getAmount).sum();
            if (Math.abs(totalPaid - invoicedAmount) < 0.01) {
                new InvoiceEntity(db).markInvoiceAsFullyPaid(invoiceId);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to process cash payment: " + e.getMessage());
        }
    }

    public List<PaymentDTO> getBlitzPaymentsReceived() {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            PaymentEntity paymentEntity = new PaymentEntity(db);
            return paymentEntity.getPaymentsByBlitz(new BlitzEntity(db).getCurrentBlitz().getId());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to retrieve cashbook entries: " + e.getMessage());
        }
    }

    public List<PaymentDTO> getInvoiceCashbookEntries(String invoiceId) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            PaymentEntity paymentEntity = new PaymentEntity(db);
            return paymentEntity.getPaymentsByInvoice(invoiceId);
        } catch (Exception e) {
            e.printStackTrace();
            ((Activity) this.ctx).runOnUiThread(() -> {
                Toast.makeText(this.ctx, "Error retrieving cashbook entries: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
            throw new RuntimeException("Failed to retrieve cashbook entries for invoice: " + e.getMessage());
        }
    }

    public double getTotalPaymentsReceivedForInvoice(String invoiceId) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            PaymentEntity paymentEntity = new PaymentEntity(db);
            return paymentEntity.getPaymentsByInvoice(invoiceId).stream().mapToDouble(PaymentDTO::getAmount).sum();
        } catch (Exception e) {
            e.printStackTrace();
            ((Activity) this.ctx).runOnUiThread(() -> {
                Toast.makeText(this.ctx, "Error calculating total payments: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
            return 0.0;
        }
    }

    public double getInvoiceOutstandingAmount(String invoiceId) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            InvoiceEntity invoiceEntity = new InvoiceEntity(db);
            InvoiceEntity.Invoice invoice = invoiceEntity.getInvoiceById(invoiceId);
            if (invoice == null) {
                ((Activity) this.ctx).runOnUiThread(() -> {
                    Toast.makeText(this.ctx, "Invoice not found", Toast.LENGTH_LONG).show();
                });
            }
            double invoicedAmount = new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoiceId).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum();
            double totalPaid = new PaymentEntity(db).getPaymentsByInvoice(invoiceId).stream().mapToDouble(PaymentDTO::getAmount).sum();
            return invoicedAmount - totalPaid;
        } catch (Exception e) {
            e.printStackTrace();
            ((Activity) this.ctx).runOnUiThread(() -> {
                Toast.makeText(this.ctx, "Error calculating outstanding amount: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
            return 0.0;
        }
    }

    public List<PaymentDTO> getPaymentsForInvoice(String invoice) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            PaymentEntity paymentEntity = new PaymentEntity(db);
            return paymentEntity.getPaymentsByInvoice(invoice);
        } catch (Exception e) {
            e.printStackTrace();
            ((Activity) this.ctx).runOnUiThread(() -> {
                Toast.makeText(this.ctx, "Error retrieving payment summaries: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
            return List.of();
        }
    }

}
