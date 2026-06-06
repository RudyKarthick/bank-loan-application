package com.hackathon.loan.model;

public class ScheduleRow {

    private String month;
    private double emi;
    private boolean paid;

    public ScheduleRow() {
    }

    public ScheduleRow(String month, double emi, boolean paid) {
        this.month = month;
        this.emi = emi;
        this.paid = paid;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getEmi() {
        return emi;
    }

    public void setEmi(double emi) {
        this.emi = emi;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }
}
