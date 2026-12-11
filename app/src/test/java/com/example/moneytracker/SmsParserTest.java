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
        String sms = "Sent Rs.245.00\n" +
                "From HDFC Bank A/C *1234\n" +
                "To Alice\n" +
                "On 05/12/26\n" +
                "Ref 123456789\n" +
                "Not You?\n" +
                "Call 18002586161/SMS BLOCK UPI to 7308080808\n";
        SmsParser p = new SmsParser(sms);
        assertTrue(p.isDebit());
        assertAmount("245.00", p.getAmount());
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
    // ---------- Credit messages ----------

    @Test
    public void credit_amountOnly_extractsAmount() {
        SmsParser p = new SmsParser("Credit Alert!\nRs.1001.00");
        assertTrue(p.isCredit());
        assertFalse(p.isDebit());
        assertAmount("1001.00", p.getAmount());
    }

    @Test
    public void credit_withCreditedWord_extractsAmount() {
        SmsParser p = new SmsParser("Credit Alert!\n" +
                "Rs.600.00 credited\n" + "to HDFC Bank A/c\n"+ "XX1234 on 08-12-26 from VPA *1234@ybl (UPI XXXXXXXXX226)\n");
        assertTrue(p.isCredit());
        assertAmount("600.00", p.getAmount());
    }

    @Test
    public void credit_amountWithCommas_extractsFullAmount() {
        SmsParser p = new SmsParser("Credit Alert!\nRs.1,200.50 credited");
        assertTrue(p.isCredit());
        assertAmount("1200.50", p.getAmount());
    }

    @Test
    public void credit_amountWithoutDecimals_works() {
        SmsParser p = new SmsParser("Credit Alert!\nRs.600 credited");
        assertTrue(p.isCredit());
        assertAmount("600", p.getAmount());
    }

    @Test
    public void credit_spaceAfterRs_works() {
        SmsParser p = new SmsParser("Credit Alert!\nRs. 40.00 credited");
        assertTrue(p.isCredit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void credit_headerInLowercase_works() {
        SmsParser p = new SmsParser("credit alert!\nRs.40.00 credited");
        assertTrue(p.isCredit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void credit_laterLinesAreIgnored() {
        String sms = "Credit Alert!\n"
                + "Rs.40.00 credited to A/c XX1234\n"
                + "UPI Ref 998877\n"
                + "Bal Rs. 9,999.00";
        SmsParser p = new SmsParser(sms);
        assertTrue(p.isCredit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void credit_windowsLineBreaks_areHandled() {
        String sms = "Credit Alert!\r\nRs.40.00 credited\r\nBal Rs. 9,999.00";
        SmsParser p = new SmsParser(sms);
        assertTrue(p.isCredit());
        assertAmount("40.00", p.getAmount());
    }

    @Test
    public void credit_leadingNewline_isHandled() {
        SmsParser p = new SmsParser("\n  Credit Alert!\nRs.40.00 credited");
        assertTrue(p.isCredit());
        assertAmount("40.00", p.getAmount());
    }

    // ---------- Things that look like credits but aren't ----------

    @Test
    public void credit_headerOnly_isOther() {
        SmsParser p = new SmsParser("Credit Alert!");
        assertFalse(p.isCredit());
        assertFalse(p.isDebit());
        assertNull(p.getAmount());
    }

    @Test
    public void credit_headerWithoutAmount_isOther() {
        SmsParser p = new SmsParser("Credit Alert!\nYour statement is ready");
        assertFalse(p.isCredit());
        assertNull(p.getAmount());
    }

    @Test
    public void credit_amountOnFirstLine_isOther() {
        SmsParser p = new SmsParser("Rs.40.00 credited\nCredit Alert!");
        assertFalse(p.isCredit());
        assertNull(p.getAmount());
    }

    @Test
    public void debit_isNotCredit() {
        SmsParser p = new SmsParser("Sent Rs. 40.00 from A/c XX1234 to SHOP");
        assertTrue(p.isDebit());
        assertFalse(p.isCredit());
    }
}