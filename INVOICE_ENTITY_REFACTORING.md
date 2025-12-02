# Invoice Entity Refactoring Summary

## Date
December 1, 2025

## Overview
Fixed all Invoice-related methods in `InvoiceEntity` to properly reference cashbook, payment method, and currency information instead of just currency. The refactoring ensures that invoices now have complete information about the cashbook (including payment method and currency details).

## Changes Made

### 1. CashbookDTO Enhancement (`CashbookDTO.java`)

**Added detailed fields:**
- `paymentMethodId` - ID of the payment method
- `paymentMethodName` - Name of the payment method
- `currencyId` - ID of the currency
- `currencyName` - Name of the currency
- `currencySymbol` - Symbol of the currency

**New Constructor:**
```java
public CashbookDTO(String id, String name, String paymentMethodId, String paymentMethodName, 
                   String currencyId, String currencyName, String currencySymbol)
```

**Backward Compatibility:**
- Kept legacy constructor that accepts only IDs
- Added `@Deprecated` legacy getters (`getPaymentMethod()`, `getCurrency()`)
- Added convenience method `getSymbol()` that returns `currencySymbol` for compatibility with existing code expecting Currency object

### 2. InvoiceEntity.Invoice Class (`InvoiceEntity.java`)

**Changed Field:**
- Changed `private CurrencyEntity.Currency currency;` to `private CashbookDTO cashbook;`

**Updated Getters:**
- Replaced `getCurrency()` that returned `Currency` with `getCashbook()` that returns `CashbookDTO`
- Added deprecated `getCurrency()` method that returns `CashbookDTO` for backward compatibility

**Removed Import:**
- Removed unused `import java.util.UUID;`

### 3. Fixed Invoice Query Methods

All the following methods were updated to properly join with cashbook, payment method, and currency tables:

#### a. `getInvoicesForSync()`
**Purpose:** Get all unsynced invoices

**Changes:**
- Added joins to `CashbookEntity`, `PaymentMethodEntity`, and `CurrencyEntity` tables
- Changed column reference from `COLUMN_CURRENCY_ID` to `COLUMN_CASH_BOOK_ID`
- Now selects payment method and currency details via aliases
- Creates `CashbookDTO` with full details instead of `Currency` object
- Used `getColumnIndexOrThrow()` instead of `getColumnIndex()` to fix error checking

**SQL Structure:**
```sql
SELECT i.*, b.channel AS blitz_channel,
       cb.name AS cashbook_name,
       pm._id AS payment_method_id,
       pm.name AS payment_method_name,
       cur._id AS currency_id,
       cur.name AS currency_name,
       cur.symbol AS currency_symbol
FROM invoices i
JOIN blitzes b ON i.blitz_id = b._id
JOIN cashbook cb ON i.cashbook_id = cb._id
JOIN payment_methods pm ON cb.payment_method = pm._id
JOIN currencies cur ON cb.currency = cur._id
JOIN customer_visits v ON i.visit_id = v._id
WHERE NOT v.end_time IS NULL
```

#### b. `getCurrentInvoice()`
**Purpose:** Get the current active (uncompleted, uncancelled) invoice

**Changes:**
- Same SQL join structure as `getInvoicesForSync()`
- Fixed column references
- Creates `CashbookDTO` with full details
- Used `getColumnIndexOrThrow()` for proper error handling

#### c. `getInvoiceById(String invoiceId)`
**Purpose:** Get a specific invoice by its ID

**Changes:**
- Same SQL join structure
- Added WHERE clause to filter by invoice ID
- Creates `CashbookDTO` with full details
- Used `getColumnIndexOrThrow()` for proper error handling

#### d. `getInvoiceByBlitz(String id)`
**Purpose:** Get all invoices for a specific blitz

**Changes:**
- Same SQL join structure
- Filters by blitz ID
- Returns list of invoices with full cashbook details
- Used `getColumnIndexOrThrow()` for proper error handling

### 4. CashbookEntity Updates (`CashbookEntity.java`)

#### `getCashbook(String id)`
**Changes:**
- Updated query to select from joined tables with aliases
- Now returns payment method and currency details
- Creates `CashbookDTO` with full constructor

#### `getCashbooks()`
**Changes:**
- Same join structure as `getCashbook()`
- Returns list of cashbooks with complete details

### 5. CustomerViewActivity Fix (`CustomerViewActivity.java`)

**Issue:** Referenced undefined variable `currencies` 

**Fix:**
- Changed `currencies.get(...)` to `cashbooks.get(...)`
- Added `UUID.fromString()` conversion for cashbook ID
- Added `import java.util.UUID;`

## Database Schema Reference

The refactoring correctly reflects the actual database schema:

```
invoices
  - _id (TEXT)
  - blitz_id (TEXT) -> FK to blitzes
  - visit_id (TEXT) -> FK to customer_visits
  - cashbook_id (TEXT) -> FK to cashbook
  - printed (INTEGER)
  - total (REAL)
  - completed (INTEGER)
  - cancelled (INTEGER)

cashbook
  - _id (TEXT)
  - name (TEXT)
  - payment_method (INTEGER) -> FK to payment_methods
  - currency (INTEGER) -> FK to currencies

payment_methods
  - _id (TEXT)
  - name (TEXT)

currencies
  - _id (TEXT)
  - name (TEXT)
  - symbol (TEXT)
```

## Benefits

1. **Correctness:** Fixed incorrect column references (was using non-existent `COLUMN_CURRENCY_ID`)
2. **Completeness:** Invoices now have full cashbook information including payment method and currency details
3. **Performance:** Single query with joins instead of multiple queries
4. **Maintainability:** Better structured code with proper DTOs
5. **Backward Compatibility:** Deprecated methods ensure existing code continues to work
6. **Error Handling:** Using `getColumnIndexOrThrow()` instead of `getColumnIndex()` for proper error detection

## Testing

✅ Build successful (Debug variant)
✅ No compilation errors
✅ All deprecated API warnings are expected and documented

## Migration Notes

**For developers using this code:**

1. **Accessing Currency Symbol:**
   - Old: `invoice.getCurrency().getSymbol()`
   - New: Still works (backward compatible), but internally uses `CashbookDTO`
   - Better: `invoice.getCashbook().getCurrencySymbol()` or `invoice.getCashbook().getSymbol()`

2. **Accessing Cashbook Info:**
   - New: `invoice.getCashbook()` returns `CashbookDTO` with all details
   - Access payment method: `invoice.getCashbook().getPaymentMethodName()`
   - Access currency name: `invoice.getCashbook().getCurrencyName()`
   - Access currency symbol: `invoice.getCashbook().getSymbol()`

3. **Creating Invoices:**
   - Requires cashbook ID (UUID), not currency ID
   - Cashbook already contains currency and payment method information

## Files Modified

1. `/app/src/main/java/com/zyoolah/salesblitzpro/persistence/dtos/CashbookDTO.java`
2. `/app/src/main/java/com/zyoolah/salesblitzpro/persistence/entities/InvoiceEntity.java`
3. `/app/src/main/java/com/zyoolah/salesblitzpro/persistence/entities/CashbookEntity.java`
4. `/app/src/main/java/com/zyoolah/salesblitzpro/activities/CustomerViewActivity.java`

## Related Documentation

- See `OOM_FIX_SUMMARY.md` for the OutOfMemoryError fix in `TopHeaderLayout`

