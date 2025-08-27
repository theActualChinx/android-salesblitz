package com.zyoolah.salesblitzpro.services;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CashbookEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;

public class CashbookService {

    private Context ctx;
    DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");

    public CashbookService(Context context) {
        this.ctx = context;
    }

    public void receiveCash(String invoiceId, String paymentMethod, double amount) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            if (paymentMethod == null || paymentMethod.isEmpty()) {
                throw new IllegalArgumentException("Payment method cannot be empty");
            }
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }

            InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();

            if (Double.parseDouble(this.decimalFormat.format(amount)) >= Double.parseDouble(decimalFormat.format(new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoiceId).stream().mapToDouble(InvoiceLineEntity.InvoiceLine::getLinePrice).sum()))) {
                CashbookEntity cashbookEntity = new CashbookEntity(db);
                String cashbookId = new InvoiceEntity(db).getCurrentInvoice().getId() + "-" + UUID.randomUUID();
                cashbookEntity.insertCashbookEntry(
                    cashbookId,
                    new BlitzEntity(db).getCurrentBlitz().getId(),
                    new CustomerVisitEntity(db).getActiveVisit().getId(),
                    paymentMethod,
                    invoice.getId(),
                    amount, 0d);
                /// This should be computed based on the total amount of the invoice
                new InvoiceEntity(db).markInvoiceAsCompleted(invoiceId);
            } else {
                throw new IllegalArgumentException("Amount must be equal to or greater than the total invoice amount");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to process cash payment: " + e.getMessage());
        }
    }

    public List<CashbookEntity.CashbookEntry> getBlitzCashbookEntries() {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            CashbookEntity cashbookEntity = new CashbookEntity(db);
            return cashbookEntity.getCashbookEntriesByBlitz(new BlitzEntity(db).getCurrentBlitz().getId());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to retrieve cashbook entries: " + e.getMessage());
        }
    }

    public List<CashbookEntity.CashbookEntry> getInvoiceCashbookEntries(String invoiceId) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            CashbookEntity cashbookEntity = new CashbookEntity(db);
            return cashbookEntity.getCashbookEntriesByInvoice(invoiceId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to retrieve cashbook entries for invoice: " + e.getMessage());
        }
    }

}
