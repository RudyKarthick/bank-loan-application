package com.hackathon.loan.dto;

public class EligibilityResponseDTO {

    private boolean approved;
    private double emi;
    private double overageAmount;
    private String message;

    public EligibilityResponseDTO() {
    }

    public EligibilityResponseDTO(boolean approved, double emi, double overageAmount, String message) {
        this.approved = approved;
        this.emi = emi;
        this.overageAmount = overageAmount;
        this.message = message;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public double getEmi() {
        return emi;
    }

    public void setEmi(double emi) {
        this.emi = emi;
    }

    public double getOverageAmount() {
        return overageAmount;
    }

    public void setOverageAmount(double overageAmount) {
        this.overageAmount = overageAmount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
