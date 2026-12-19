package com.example.moneytracker;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface TransactionDao {

    // Returns the new row id, or -1 if the row was ignored as a duplicate
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(TransactionEntity transaction);

    // Total of all debits from the given time onwards
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE type = 'DEBIT' AND timestamp >= :since")
    long getDebitTotalSince(long since);

    // Total of credits you marked as "deduct from spending"
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE type = 'CREDIT' AND status = 'DEDUCTED' AND timestamp >= :since")
    long getDeductedCreditTotalSince(long since);

    // Used by the Deduct / Ignore notification buttons
    @Query("UPDATE transactions SET status = :status WHERE id = :id")
    void updateStatus(long id, String status);
}