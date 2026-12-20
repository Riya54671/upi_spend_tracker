package com.example.moneytracker;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionRepository {

    // Lets async methods hand their result back
    public interface Callback<T> {
        void onResult(T result);
    }

    // Returned when nothing was saved (duplicate, or skipped by a rule)
    public static final long NOT_SAVED = -1;

    // One shared background thread for all database work
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final TransactionDao dao;
    private final AppSettings settings;

    public TransactionRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).transactionDao();
        this.settings = new AppSettings(context);
    }

    // ================= Synchronous (call these OFF the main thread) =================

    // Returns the new row id, or NOT_SAVED
    public long record(BigDecimal amount, String type, String source, long timestamp) {
        if (amount == null) return NOT_SAVED;

        long rupees = amount.setScale(0, RoundingMode.HALF_UP).longValue();
        if (rupees <= 0) return NOT_SAVED;
        if (!shouldRecord(source, rupees)) return NOT_SAVED;

        TransactionEntity t = new TransactionEntity();
        t.setAmount(rupees);
        t.setTimestamp(timestamp);
        t.setType(type);
        t.setSource(source);
        t.setStatus(statusFor(type, rupees));

        return dao.insert(t);   // -1 if the unique index rejected a duplicate
    }

    // Debits minus credits you approved, since the current period start
    public long getNetSpent() {
        long since = PeriodCalculator.getPeriodStart(
                System.currentTimeMillis(),
                settings.getLastReset(),
                settings.getResetDay(),
                ZoneId.systemDefault());

        return dao.getDebitTotalSince(since) - dao.getDeductedCreditTotalSince(since);
    }

    // Used by the Deduct / Ignore notification buttons
    public void markCredit(long id, String status) {
        dao.updateStatus(id, status);
    }

    // ================= Async versions (result arrives on the main thread) =================

    public void recordAsync(BigDecimal amount, String type, String source,
                            long timestamp, Callback<Long> callback) {
        EXECUTOR.execute(() -> {
            long id = record(amount, type, source, timestamp);
            if (callback != null) MAIN.post(() -> callback.onResult(id));
        });
    }

    public void getNetSpentAsync(Callback<Long> callback) {
        EXECUTOR.execute(() -> {
            long net = getNetSpent();
            if (callback != null) MAIN.post(() -> callback.onResult(net));
        });
    }

    // ================= Rules (all in one place) =================

    // SMS counts from the threshold upwards, email covers the smaller ones
    private boolean shouldRecord(String source, long rupees) {
        long threshold = settings.getSmsThreshold();
        switch (source) {
            case TransactionEntity.SOURCE_SMS:
                return rupees >= threshold;
            case TransactionEntity.SOURCE_EMAIL:
                return rupees < threshold;
            default:   // manual entries are always recorded
                return true;
        }
    }

    // Debits need no status. Small credits wait for your answer, big ones are ignored
    private String statusFor(String type, long rupees) {
        if (TransactionEntity.TYPE_DEBIT.equals(type)) return TransactionEntity.STATUS_NONE;
        return rupees < settings.getCreditCap()
                ? TransactionEntity.STATUS_PENDING
                : TransactionEntity.STATUS_IGNORED;
    }
}