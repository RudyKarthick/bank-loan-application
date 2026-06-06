package com.hackathon.loan.dto;

public class EligibilityRequestDTO {

    private double monthlyIncome;
    private double existingDebts;
    private double principal;
    private double annualRate;
    private int tenureMonths;

    public EligibilityRequestDTO() {
    }

    public EligibilityRequestDTO(double monthlyIncome, double existingDebts, double principal, double annualRate,
            int tenureMonths) {
        this.monthlyIncome = monthlyIncome;
        this.existingDebts = existingDebts;
        this.principal = principal;
        this.annualRate = annualRate;
        this.tenureMonths = tenureMonths;
    }

    public double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public double getExistingDebts() {
        return existingDebts;
    }

    public void setExistingDebts(double existingDebts) {
        this.existingDebts = existingDebts;
    }

    public double getPrincipal() {
        return principal;
    }

    public void setPrincipal(double principal) {
        this.principal = principal;
    }

    public double getAnnualRate() {
        return annualRate;
    }

    public void setAnnualRate(double annualRate) {
        this.annualRate = annualRate;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(int tenureMonths) {
        this.tenureMonths = tenureMonths;
    }
}
