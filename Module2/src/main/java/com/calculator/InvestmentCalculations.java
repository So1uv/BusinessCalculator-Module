package com.calculator;

public class InvestmentCalculations {

    public double calculateCompoundInterest(double principal, double annualRate, int years, 
                                           int compoundingFrequency, double monthlyContribution) {
        if (principal < 0 || annualRate < 0 || years < 0 || monthlyContribution < 0) {
            throw new IllegalArgumentException("Values cannot be negative");
        }
        if (compoundingFrequency <= 0) {
            throw new IllegalArgumentException("Compounding frequency must be positive");
        }

        double r = annualRate / 100.0;
        double principalGrowth = principal * Math.pow(1 + r / compoundingFrequency, compoundingFrequency * years);

        double contributionsGrowth = 0;
        if (monthlyContribution > 0) {
            double monthlyRate = r / 12;
            int totalMonths = years * 12;
            contributionsGrowth = monthlyContribution * ((Math.pow(1 + monthlyRate, totalMonths) - 1) / monthlyRate);
        }

        return principalGrowth + contributionsGrowth;
    }

    public double calculateSimpleInterest(double principal, double rate, int years) {
        if (principal < 0 || rate < 0 || years < 0) {
            throw new IllegalArgumentException("Values cannot be negative");
        }
        return principal * (1 + (rate / 100.0) * years);
    }

    public double calculateROI(double finalValue, double totalInvestment) {
        if (totalInvestment == 0) {
            throw new ArithmeticException("Cannot divide by zero - total investment is 0");
        }
        return ((finalValue - totalInvestment) / totalInvestment) * 100;
    }
}
