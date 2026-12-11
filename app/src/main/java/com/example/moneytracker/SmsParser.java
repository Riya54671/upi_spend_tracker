package com.example.moneytracker;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.math.BigDecimal;
public class SmsParser {

    private final String firstLine;

    private static final Pattern PATTERN =
            Pattern.compile("(?i)^Sent\\s*Rs\\.\\s*(\\d[\\d,]*(?:\\.\\d{1,2})?)");
    public SmsParser(String sms) {
        String trimmed = (sms == null) ? "" : sms.trim();
        if (trimmed.isEmpty()) {
            this.firstLine = "";
        } else {
            this.firstLine = trimmed.split("\\R")[0].trim();
        }
    }

    public boolean isDebit(){
        return firstLine.split(" ")[0].equals("Sent");
    }

    public BigDecimal getAmount(){
        BigDecimal amount = null;
        if(isDebit()){
            Matcher match = PATTERN.matcher(firstLine);
            if(match.find()){
                String s = match.group(1).replace(",","");
                BigDecimal bd = new BigDecimal(s);
                amount = bd;
            }
            return amount;
        }else{
            return null;
        }
    }




}
