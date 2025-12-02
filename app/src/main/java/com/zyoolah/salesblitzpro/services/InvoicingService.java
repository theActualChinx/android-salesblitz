package com.zyoolah.salesblitzpro.services;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.CustomerVisitEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceEntity;
import com.zyoolah.salesblitzpro.persistence.entities.InvoiceLineEntity;
import com.zyoolah.salesblitzpro.persistence.entities.SellerEntity;
import com.zyoolah.salesblitzpro.persistence.entities.StockMovementEntity;

import java.util.List;
import java.util.UUID;

public class InvoicingService {

    private Context ctx;

    public InvoicingService(Context ctx) {
        this.ctx = ctx;
    }

    public void createInvoice(UUID cashbook) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            db.beginTransaction();
            try {
                BlitzEntity.Blitz blitz = new BlitzEntity(db).getCurrentBlitz();
                CustomerVisitEntity.CustomerVisit visit = new CustomerVisitEntity(db).getActiveVisit();
                String invoiceNumber = new SellerEntity(db).getSeller().getId() + '-' + UUID.randomUUID();
                new InvoiceEntity(db).insertInvoice(invoiceNumber, blitz.getId().toString(), visit.getId().toString(), cashbook.toString());
                db.setTransactionSuccessful();
            } catch (Exception exc) {
                exc.printStackTrace();
            } finally {
                db.endTransaction();
            }
        }
    }

    public void cancelInvoice(String invoiceId) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            try {
                for (InvoiceLineEntity.InvoiceLine line : new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoiceId)) {
                    new StockMovementService(ctx).removeStockMovement(line.getId());
                }
                new InvoiceLineEntity(db).deleteByInvoice(invoiceId);
                new InvoiceEntity(db).markInvoiceAsCancelled(invoiceId);
            } catch (Exception exc) {
                exc.printStackTrace();
            }
        }
    }

    public void finalizeInvoice(String invoiceId) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            try {
                new InvoiceEntity(db).markInvoiceAsCompleted(invoiceId);
            } catch (Exception exc) {
                exc.printStackTrace();
            }
        }
    }

    public void closeInvoiceSession() {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            InvoiceEntity invoiceEntity = new InvoiceEntity(db);
            InvoiceEntity.Invoice invoice = invoiceEntity.getCurrentInvoice();
            if (invoice == null) {
                ((Activity) this.ctx).runOnUiThread(() -> {
                    Toast.makeText(this.ctx, "No active invoice session to close", Toast.LENGTH_LONG).show();
                });
                return;
            }
            invoiceEntity.markInvoiceAsCompleted(invoice.getId());
        } catch (Exception e) {
            e.printStackTrace();
            ((Activity) this.ctx).runOnUiThread(() -> {
                Toast.makeText(this.ctx, "Error closing invoice session: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        }
    }

    public void addInvoiceLine(String product, Double quantity) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            try {
                InvoiceEntity.Invoice invoice = new InvoiceEntity(db).getCurrentInvoice();
                Double price = new ProductService(this.ctx).getProductPrice(product, invoice.getCurrency().getId().toString(), quantity);
                String lineId = invoice.getId() + '-' + UUID.randomUUID().toString();
                new InvoiceLineEntity(db).insertInvoiceLine(lineId, invoice.getId(), product, quantity, price, price * quantity);
                new StockMovementService(ctx).insertStockMovement(lineId, new BlitzEntity(db).getCurrentBlitz().getId(), false, lineId, -1 * quantity, product);
            } catch (Exception exc) {
                exc.printStackTrace();
            }
        }
    }

    public void removeInvoiceLine(String lineId) {
        try (SQLiteDatabase db = new DBService(ctx).getWritableDatabase()) {
            try {
                new InvoiceLineEntity(db).deleteById(lineId);
                new StockMovementService(ctx).removeStockMovement(lineId);
            } catch (Exception exc) {
                exc.printStackTrace();
            }
        }
    }

    public InvoiceEntity.Invoice getCurrentInvoice() {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            return new InvoiceEntity(db).getCurrentInvoice();
        } catch (Exception exc) {
            exc.printStackTrace();
            return null;
        }
    }

    public List<InvoiceLineEntity.InvoiceLine> getInvoiceLines(String invoice) {
        try (SQLiteDatabase db = new DBService(ctx).getReadableDatabase()) {
            return new InvoiceLineEntity(db).getInvoiceLinesByInvoice(invoice);
        } catch (Exception exc) {
            exc.printStackTrace();
            return null;
        }
    }

}
