# Customer Visit Sync Issues - Investigation Report

## Critical Issues Found and Fixed

### 1. **SQL Syntax Error in `getUnsyncedVisits()` (CRITICAL)**
**Location:** `CustomerVisitEntity.java`, line 264

**Problem:**
```sql
WHERE cv.synced = 0 OR cv.synced IS NULL AND NOT end_time IS NULL
```
This query had incorrect operator precedence and malformed NULL check syntax. Due to operator precedence, it would return:
- Records where `synced = 0` (regardless of end_time), OR
- Records where `synced IS NULL AND end_time IS NULL`

This meant **active visits (without end_time) could be included in sync attempts**, causing sync failures.

**Fix:**
```sql
WHERE (cv.synced = 0 OR cv.synced IS NULL) AND cv.end_time IS NOT NULL
```
Now properly ensures only completed visits (with end_time) that are unsynced are returned.

---

### 2. **Time Unit Inconsistency in `endActiveVisit()` (CRITICAL)**
**Location:** `CustomerVisitEntity.java`, line 236

**Problem:**
- `insertCustomerVisit()` was storing `System.currentTimeMillis()` (milliseconds)
- `insertBlitz()` stores `System.currentTimeMillis() / 1000` (seconds)
- `endActiveVisit()` was storing `System.currentTimeMillis()` (milliseconds)

This inconsistency caused:
- Incorrect time calculations when syncing
- Potential overflow issues when calculating minutes duration
- Mismatched timestamps between start and end times

**Fix:**
- Changed `endActiveVisit()` to store seconds: `System.currentTimeMillis() / 1000`
- Changed `CustomerVisitActivity.java` to store start time in seconds
- Now consistent with BlitzEntity time storage

---

### 3. **Missing Minutes Calculation (HIGH)**
**Location:** `CustomerVisitEntity.java`, `endActiveVisit()` method

**Problem:**
The `minutes` column was never populated when ending a visit. This field is sent to the server during sync and likely used for analytics/reporting.

**Fix:**
```java
long currentTimeSeconds = System.currentTimeMillis() / 1000;
long durationMinutes = (currentTimeSeconds - activeVisit.getStartTime()) / 60;
values.put(COLUMN_MINUTES, (int) durationMinutes);
```
Now properly calculates visit duration in minutes.

---

### 4. **Date Conversion Error (MEDIUM)**
**Location:** `CustomerVisitEntity.java`, `CustomerVisit` class

**Problem:**
```java
public Date getStartTimeAsDate() {
    return startTime != null ? new Date(startTime) : null;
}
```
The `Date` constructor expects milliseconds, but `startTime` is stored in seconds. This caused dates to display as 1970 (epoch time).

**Fix:**
```java
public Date getStartTimeAsDate() {
    return startTime != null ? new Date(startTime * 1000) : null;
}
```
Now properly converts seconds to milliseconds for Date objects.

---

## Summary of Changes

### Files Modified:
1. **CustomerVisitEntity.java**
   - Fixed SQL WHERE clause in `getUnsyncedVisits()`
   - Fixed `endActiveVisit()` to use seconds and calculate minutes
   - Fixed `getStartTimeAsDate()` and `getEndTimeAsDate()` for proper conversion

2. **CustomerVisitActivity.java**
   - Fixed `insertCustomerVisit()` call to use seconds instead of milliseconds

---

## Why Invoices Synced But Visits Didn't

Invoices were syncing successfully because:
1. Their sync logic didn't have the SQL syntax error
2. They don't have the time unit inconsistency issues
3. Invoice creation doesn't depend on timing calculations

Customer visits failed to sync because:
1. **Active visits were incorrectly included** in sync queries (no end_time)
2. **Time mismatches** between start (milliseconds) and end (milliseconds when should be seconds)
3. **Missing minutes calculation** could cause server validation failures

---

## Testing Recommendations

1. **Test visit creation and completion:**
   - Start a customer visit
   - End the visit
   - Verify start_time, end_time, and minutes are correctly calculated

2. **Test sync after fixes:**
   - Create and complete multiple visits
   - Trigger sync
   - Verify all completed visits sync successfully
   - Verify active visits are NOT included in sync

3. **Check database values:**
   ```sql
   SELECT _id, start_time, end_time, minutes, synced 
   FROM customer_visits 
   WHERE currently_active = 0;
   ```
   - Verify times are in seconds (should be ~10 digits, not 13)
   - Verify minutes = (end_time - start_time) / 60

4. **Monitor logs:**
   - Look for "Found X unsynced customer visits" messages
   - Verify only completed visits are included
   - Check for successful sync confirmations

---

## Additional Notes

- All time storage in the app should use **seconds** (Unix timestamp / 1000) for consistency
- Only convert to milliseconds when creating Date objects for display
- The SQL fix is the most critical - it prevents incomplete data from being sent to the server

