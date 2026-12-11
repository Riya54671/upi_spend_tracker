package com.example.moneytracker;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.math.BigDecimal;
public class SmsParser {

    private final String firstLine;

    private final String secondLine;

    private static final String AMOUNT = "(\\d[\\d,]*(?:\\.\\d{1,2})?)";

    private static final Pattern DEBIT_PATTERN =
            Pattern.compile("(?i)^Sent\\s*Rs\\.\\s*" + AMOUNT);

    private static final Pattern CREDIT_HEADER =
            Pattern.compile("(?i)^Credit\\s+Alert!?");

    private static final Pattern CREDIT_AMOUNT =
            Pattern.compile("(?i)^Rs\\.\\s*" + AMOUNT);


    public SmsParser(String sms) {
        String trimmed = (sms == null) ? "" : sms.trim();
        if (trimmed.isEmpty()) {
            this.firstLine = "";
            this.secondLine = "";
        } else {
            String[] lines = trimmed.split("\\R");
            this.firstLine = lines[0].trim();
            this.secondLine = lines.length > 1 ? lines[1].trim() : "";
        }
    }

    public boolean isDebit(){
        return firstLine.split(" ")[0].equals("Sent");
    }

    public boolean isCredit() {
        return CREDIT_HEADER.matcher(firstLine).matches()
                && CREDIT_AMOUNT.matcher(secondLine).find();
    }

    public BigDecimal getAmount(){
        BigDecimal amount = null;
        if(isDebit()){
            Matcher match = DEBIT_PATTERN.matcher(firstLine);
            if(match.find()){
                String s = match.group(1).replace(",","");
                BigDecimal bd = new BigDecimal(s);
                amount = bd;
            }
        }else if(isCredit()){
            Matcher match = CREDIT_AMOUNT.matcher(secondLine);
            if(match.find()) {
                String s = match.group(1).replace(",", "");
                BigDecimal bd = new BigDecimal(s);
                amount = bd;
            }

        }else{
            return null;
        }
        return amount;

    }





}
