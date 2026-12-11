package com.example.moneytracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;

import org.junit.Test;

public class SmsParserTest {

    // Compares amounts by value, so 40 and 40.00 count as equal
    private void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    // ---------- Happy path ----------

    @Test
    public void simpleDebit_extractsAmount() {
        SmsParser p = new SmsParser("Sent Rs. 40.00 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void amountWithCommas_extractsFullAmount() {
        SmsParser p = new SmsParser("Sent Rs. 1,250.50 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertAmount("1250.50", p.getAmount());
    }

    @Test
    public void amountWithoutDecimals_works() {
        SmsParser p = new SmsParser("Sent Rs. 500 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertAmount("500", p.getAmount());
    }

    @Test
    public void singleDigitAmount_works() {
        SmsParser p = new SmsParser("Sent Rs. 5 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertAmount("5", p.getAmount());
    }

    @Test
    public void noSpaceAfterRs_works() {
        SmsParser p = new SmsParser("Sent Rs.40.00 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertAmount("40.00", p.getAmount());
    }

    // ---------- Messages that must be ignored ----------

    @Test
    public void creditMessage_isNotDebit() {
        SmsParser p = new SmsParser("Received Rs. 500.00 in A/c XX1234 from FRIEND");
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    @Test
    public void otpMessage_isNotDebit() {
        SmsParser p = new SmsParser("123456 is your OTP. Do not share it with anyone.");
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    @Test
    public void promoMessage_isNotDebit() {
        SmsParser p = new SmsParser("Get 20% cashback up to Rs. 100 on your next recharge!");
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    // ---------- First-line-only behaviour ----------

    @Test
    public void onlyFirstLineIsUsed_laterAmountsIgnored() {
        String sms = "Sent Rs. 40.00 from A/c XX1234 to SHOP\n"
                + "UPI Ref 998877\n"
                + "Bal Rs. 9,999.00";
        SmsParser p = new SmsParser(sms);
        assertTrue(p.isDebit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void debitOnSecondLine_isIgnored() {
        String sms = "Account update\nSent Rs. 40.00 from A/c XX1234 to SHOP";
        SmsParser p = new SmsParser(sms);
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    @Test
    public void windowsLineBreaks_areHandled() {
        String sms = "Sent Rs. 40.00 from A/c XX1234 to SHOP\r\nBal Rs. 9,999.00";
        SmsParser p = new SmsParser(sms);
        assertTrue(p.isDebit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void leadingWhitespaceAndNewline_areHandled() {
        SmsParser p = new SmsParser("\n  Sent Rs. 40.00 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertAmount("40.00", p.getAmount());
    }

    // ---------- Bad input must never crash ----------

    @Test
    public void nullMessage_isNotDebit() {
        SmsParser p = new SmsParser(null);
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    @Test
    public void emptyMessage_isNotDebit() {
        SmsParser p = new SmsParser("");
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    @Test
    public void onlyLineBreaks_isNotDebit() {
        SmsParser p = new SmsParser("\n\r\n");
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }
}