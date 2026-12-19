package com.example.moneytracker;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "transactions",
        indices = {
                @Index(value = {"timestamp", "amount", "type", "source"}, unique = true)
        }
)
public class TransactionEntity {

    // Allowed values for type, status and source
    public static final String TYPE_DEBIT = "DEBIT";
    public static final String TYPE_CREDIT = "CREDIT";

    public static final String STATUS_NONE = "NONE";        // used for debits
    public static final String STATUS_PENDING = "PENDING";  // credit waiting for your answer
    public static final String STATUS_DEDUCTED = "DEDUCTED";
    public static final String STATUS_IGNORED = "IGNORED";

    public static final String SOURCE_SMS = "SMS";

    public static final String SOURCE_EMAIL = "EMAIL";


    @PrimaryKey(autoGenerate = true)
    private long id;

    private long amount;      // whole rupees
    private long timestamp;   // epoch milliseconds

    @NonNull
    private String type = TYPE_DEBIT;

    @NonNull
    private String status = STATUS_NONE;

    @NonNull
    private String source = SOURCE_SMS;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @NonNull
    public String getType() {
        return type;
    }

    public void setType(@NonNull String type) {
        this.type = type;
    }

    @NonNull
    public String getStatus() {
        return status;
    }

    public void setStatus(@NonNull String status) {
        this.status = status;
    }

    @NonNull
    public String getSource() {
        return source;
    }

    public void setSource(@NonNull String source) {
        this.source = source;
    }
}