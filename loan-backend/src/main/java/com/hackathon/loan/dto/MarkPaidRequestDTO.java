package com.hackathon.loan.dto;

public class MarkPaidRequestDTO {

    private int monthNumber;

    public MarkPaidRequestDTO() {
    }

    public MarkPaidRequestDTO(int monthNumber) {
        this.monthNumber = monthNumber;
    }

    public int getMonthNumber() {
        return monthNumber;
    }

    public void setMonthNumber(int monthNumber) {
        this.monthNumber = monthNumber;
    }
}
