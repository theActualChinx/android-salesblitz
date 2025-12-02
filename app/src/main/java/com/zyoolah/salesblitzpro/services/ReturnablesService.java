package com.zyoolah.salesblitzpro.services;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

import com.zyoolah.salesblitzpro.persistence.dtos.IdNameDTO;
import com.zyoolah.salesblitzpro.persistence.dtos.IdNameValueDTO;
import com.zyoolah.salesblitzpro.persistence.entities.BlitzEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableEntity;
import com.zyoolah.salesblitzpro.persistence.entities.ReturnableMovementEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReturnablesService {

    private Context context;

    public ReturnablesService(Context ctx) {
        this.context = ctx;
    }

    public double createReturnableTransaction(UUID returnable, String customer, double quantity) {
        try (SQLiteDatabase db = new DBService(this.context).getWritableDatabase()) {
            ReturnableEntity.Returnable returnableEntity = new ReturnableEntity(db).getReturnableById(returnable.toString());
            if (returnableEntity == null) {
                return -1;
            }
            new ReturnableMovementEntity(db).insertReturnableMovement(
                UUID.randomUUID().toString(),
                new BlitzEntity(db).getCurrentBlitz().getId(),
                customer,
                returnable.toString(),
                quantity
            );
            return quantity;
        } catch (Exception exc) {
            ((Activity) this.context).runOnUiThread(() -> {
                Toast.makeText(this.context, "An error occurred whilst inserting the returnable movement.", Toast.LENGTH_LONG).show();
                Log.e("ReturnablesService", "Error inserting returnable movement : " + exc.getMessage());
            });
            return 0;
        }
    }

    public List<IdNameValueDTO<String>> getCustomerReturnableMovements(String customerId) {
        try (SQLiteDatabase db = new DBService(this.context).getReadableDatabase()) {
            return new ReturnableMovementEntity(db).getReturnableMovementsByCustomer(customerId).stream()
                    .map(a -> {
                        return new IdNameValueDTO<>(
                                a.getReturnable().getId(),
                                a.getReturnable().getName(),
                                String.valueOf(a.getQuantity())
                        );
                    }).collect(Collectors.toList());
        } catch (Exception exc) {
            ((Activity) this.context).runOnUiThread(() -> {
                Toast.makeText(this.context, "An error occurred whilst fetching returnable movements for the customer.", Toast.LENGTH_LONG).show();
            });
            Log.e("ReturnablesService", "Error fetching returnable movements for customer " + customerId + " : " + exc.getMessage());
            return List.of();
        }
    }

    public void deleteMovement(UUID movementId, boolean inInvoice) {
        try (SQLiteDatabase db = new DBService(this.context).getWritableDatabase()) {
            ReturnableMovementEntity rme = new ReturnableMovementEntity(db);
            IdNameValueDTO<Double> mvt = rme.getReturnableMovementById(movementId);
            if (mvt.getValue() < 0 && !inInvoice) {
                ((Activity) this.context).runOnUiThread(() -> {
                    Toast.makeText(this.context, "Cannot delete returnable issue movements.", Toast.LENGTH_LONG).show();
                });
                return;
            }
            rme.deleteById(movementId);
        } catch (Exception exc) {
            ((Activity) this.context).runOnUiThread(() -> {
                Toast.makeText(this.context, "An error occurred whilst deleting the returnable movement.", Toast.LENGTH_LONG).show();
            });
            Log.e("ReturnablesService", "Error deleting returnable movement " + movementId + " : " + exc.getMessage());
        }
    }

    public List<IdNameValueDTO<Double>> getReturnableMovementSummaryByBlitz() {
        try (SQLiteDatabase db = new DBService(this.context).getReadableDatabase()) {
            BlitzEntity.Blitz bz = new BlitzEntity(db).getCurrentBlitz();
            List<ReturnableMovementEntity.ReturnableMovement> mvts = new ReturnableMovementEntity(db).getReturnableMovementsByBlitz(bz.getId());

            List<IdNameValueDTO<Double>> toReturn = new ArrayList<>();

            for (ReturnableEntity.Returnable returnable : new ReturnableEntity(db).getAllReturnables()) {
                double totalQuantity = mvts.stream()
                        .filter(a -> a.getReturnable().getId().equals(returnable.getId()))
                        .mapToDouble(ReturnableMovementEntity.ReturnableMovement::getQuantity)
                        .sum();
                toReturn.add(new IdNameValueDTO<>(
                        returnable.getId(),
                        returnable.getName(),
                        totalQuantity
                ));
            }
            return toReturn;

        } catch (Exception exc) {
            ((Activity) this.context).runOnUiThread(() -> {
                Toast.makeText(this.context, "An error occurred whilst fetching returnable movement summary.", Toast.LENGTH_LONG).show();
            });
            Log.e("ReturnablesService", "Error fetching returnable movement summary : " + exc.getMessage());
            return List.of();
        }
    }

    /**
     * Get the balance of a specific returnable for a customer
     * Positive balance means customer has returnables to return
     * Negative balance would mean customer owes returnables (shouldn't happen in normal flow)
     */
    public double getCustomerReturnableBalance(String customerId, UUID returnableId) {
        try (SQLiteDatabase db = new DBService(this.context).getReadableDatabase()) {
            List<ReturnableMovementEntity.ReturnableMovement> movements =
                new ReturnableMovementEntity(db).getReturnableMovementsByCustomer(customerId);

            return movements.stream()
                    .filter(a -> a.getReturnable().getId().equals(returnableId))
                    .mapToDouble(ReturnableMovementEntity.ReturnableMovement::getQuantity)
                    .sum();
        } catch (Exception exc) {
            Log.e("ReturnablesService", "Error fetching customer returnable balance: " + exc.getMessage());
            return 0;
        }
    }

    /**
     * Get all returnable balances for a customer
     */
    public List<IdNameValueDTO<Double>> getCustomerReturnableBalances(String customerId) {
        try (SQLiteDatabase db = new DBService(this.context).getReadableDatabase()) {
            List<IdNameValueDTO<Double>> balances = new ArrayList<>();

            for (ReturnableEntity.Returnable returnable : new ReturnableEntity(db).getAllReturnables()) {
                double balance = getCustomerReturnableBalance(customerId, returnable.getId());
                balances.add(new IdNameValueDTO<>(
                        returnable.getId(),
                        returnable.getName(),
                        balance
                ));
            }
            return balances;
        } catch (Exception exc) {
            Log.e("ReturnablesService", "Error fetching customer returnable balances: " + exc.getMessage());
            return List.of();
        }
    }

}
