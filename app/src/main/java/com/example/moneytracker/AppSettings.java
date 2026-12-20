package com.example.moneytracker;

import android.content.Context;
import android.content.SharedPreferences;

public class AppSettings {

    private static final String FILE_NAME = "money_tracker_prefs";

    // Keys: the names the values are saved under (they must be Strings)
    private static final String KEY_BUDGET = "budget";
    private static final String KEY_CREDIT_CAP = "credit_cap";
    private static final String KEY_DEBIT_CAP = "debit_cap";
    private static final String KEY_SMS_THRESHOLD = "sms_threshold";
    private static final String KEY_RESET_DAY = "reset_day";
    private static final String KEY_LAST_RESET = "last_reset";

    // Defaults: used until you save a value
    private static final long DEFAULT_BUDGET = 12000;
    private static final long DEFAULT_CREDIT_CAP = 2000;
    private static final long DEFAULT_DEBIT_CAP = 8000;
    private static final long DEFAULT_SMS_THRESHOLD = 500;
    private static final int DEFAULT_RESET_DAY = 10;
    private static final long DEFAULT_LAST_RESET = 0;

    private final SharedPreferences sharedPreferences;

    public AppSettings(Context context) {
        this.sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    // ---------- Monthly budget ----------

    public long getBudget() {
        return sharedPreferences.getLong(KEY_BUDGET, DEFAULT_BUDGET);
    }

    public void setBudget(long value) {
        if (value < 0) return;
        sharedPreferences.edit().putLong(KEY_BUDGET, value).apply();
    }

    // ---------- Credit cap (credits below this ask you; at or above are ignored) ----------

    public long getCreditCap() {
        return sharedPreferences.getLong(KEY_CREDIT_CAP, DEFAULT_CREDIT_CAP);
    }

    public void setCreditCap(long value) {
        if (value < 0) return;
        sharedPreferences.edit().putLong(KEY_CREDIT_CAP, value).apply();
    }

    // ---------- Debit cap (not used by anything yet) ----------

    public long getDebitCap() {
        return sharedPreferences.getLong(KEY_DEBIT_CAP, DEFAULT_DEBIT_CAP);
    }

    public void setDebitCap(long value) {
        if (value < 0) return;
        sharedPreferences.edit().putLong(KEY_DEBIT_CAP, value).apply();
    }

    // ---------- SMS threshold (SMS counts at or above this amount) ----------

    public long getSmsThreshold() {
        return sharedPreferences.getLong(KEY_SMS_THRESHOLD, DEFAULT_SMS_THRESHOLD);
    }

    public void setSmsThreshold(long value) {
        if (value < 0) return;
        sharedPreferences.edit().putLong(KEY_SMS_THRESHOLD, value).apply();
    }

    // ---------- Reset day (1 to 31) ----------

    public int getResetDay() {
        return sharedPreferences.getInt(KEY_RESET_DAY, DEFAULT_RESET_DAY);
    }

    public void setResetDay(int day) {
        if (day < 1 || day > 31) return;
        sharedPreferences.edit().putInt(KEY_RESET_DAY, day).apply();
    }

    // ---------- Manual reset ----------

    public long getLastReset() {
        return sharedPreferences.getLong(KEY_LAST_RESET, DEFAULT_LAST_RESET);
    }

    // Called by the widget's reset button
    public void resetPeriodNow(long now) {
        sharedPreferences.edit().putLong(KEY_LAST_RESET, now).apply();
    }
}