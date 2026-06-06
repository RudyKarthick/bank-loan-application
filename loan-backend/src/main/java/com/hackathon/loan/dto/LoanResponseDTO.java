package com.hackathon.loan.dto;

import java.util.ArrayList;
import java.util.List;

import com.hackathon.loan.model.ScheduleRow;

public class LoanResponseDTO {

    private String customerName;
    private double monthlyIncome;
    private double existingDebts;
    private double principal;
    private double annualRate;
    private int tenureMonths;
    private double emi;
    private double outstandingBalance;
    private String status;
    private List<ScheduleRow> schedule = new ArrayList<>();

    public LoanResponseDTO() {
    }

    public LoanResponseDTO(String customerName, double monthlyIncome, double existingDebts, double principal,
            double annualRate, int tenureMonths, double emi, double outstandingBalance, String status,
            List<ScheduleRow> schedule) {
        this.customerName = customerName;
        this.monthlyIncome = monthlyIncome;
        this.existingDebts = existingDebts;
        this.principal = principal;
        this.annualRate = annualRate;
        this.tenureMonths = tenureMonths;
        this.emi = emi;
        this.outstandingBalance = outstandingBalance;
        this.status = status;
        this.schedule = schedule;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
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

    public double getEmi() {
        return emi;
    }

    public void setEmi(double emi) {
        this.emi = emi;
    }

    public double getOutstandingBalance() {
        return outstandingBalance;
    }

    public void setOutstandingBalance(double outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ScheduleRow> getSchedule() {
        return schedule;
    }

    public void setSchedule(List<ScheduleRow> schedule) {
        this.schedule = schedule;
    }
}
