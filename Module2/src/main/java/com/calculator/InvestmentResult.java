package com.calculator;

public class InvestmentResult {
    private String timestamp;
    private double principal, rate, monthly, finalValue;
    private int years;

    public InvestmentResult(String timestamp, double principal, double rate, int years, double monthly, double finalValue) {
        this.timestamp = timestamp;
        this.principal = principal;
        this.rate = rate;
        this.years = years;
        this.monthly = monthly;
        this.finalValue = finalValue;
    }

    public String getTimestamp() { return timestamp; }
    public double getPrincipal() { return principal; }
    public double getRate() { return rate; }
    public int getYears() { return years; }
    public double getMonthly() { return monthly; }
    public double getFinalValue() { return finalValue; }

    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setPrincipal(double principal) { this.principal = principal; }
    public void setRate(double rate) { this.rate = rate; }
    public void setYears(int years) { this.years = years; }
    public void setMonthly(double monthly) { this.monthly = monthly; }
    public void setFinalValue(double finalValue) { this.finalValue = finalValue; }
}
