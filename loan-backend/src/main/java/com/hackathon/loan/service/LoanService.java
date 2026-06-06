package com.hackathon.loan.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class LoanService {

    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_CLOSED = "Closed";
    private static final double CLOSE_TOLERANCE = 1.0;

    public double calculateEMI(double principal, double annualRate, int tenureMonths) {
        validateLoanNumbers(principal, annualRate, tenureMonths);

        if (annualRate == 0) {
            return principal / tenureMonths;
        }

        double monthlyRate = annualRate / 1200;
        double multiplier = Math.pow(1 + monthlyRate, tenureMonths);
        return principal * monthlyRate * multiplier / (multiplier - 1);
    }

    public EligibilityResult evaluateEligibility(EligibilityRequest request) {
        validateEligibilityRequest(request);

        double emi = calculateEMI(request.getPrincipal(), request.getAnnualRate(), request.getTenureMonths());
        double allowedDebtBurden = request.getMonthlyIncome() * 0.5;
        double actualDebtBurden = emi + request.getExistingDebts();
        double overageAmount = Math.max(0, actualDebtBurden - allowedDebtBurden);
        boolean approved = actualDebtBurden <= allowedDebtBurden;

        return new EligibilityResult(
                approved,
                emi,
                overageAmount,
                approved ? "Approved" : "Rejected by " + overageAmount);
    }

    public Loan createLoan(LoanRequest request) {
        validateLoanRequest(request);

        EligibilityResult eligibility = evaluateEligibility(new EligibilityRequest(
                request.getMonthlyIncome(),
                request.getExistingDebts(),
                request.getPrincipal(),
                request.getAnnualRate(),
                request.getTenureMonths()));

        if (!eligibility.isApproved()) {
            throw new IllegalStateException("Loan cannot be created because eligibility is rejected.");
        }

        double emi = eligibility.getEmi();
        Loan loan = new Loan();
        loan.setCustomerName(request.getCustomerName());
        loan.setMonthlyIncome(request.getMonthlyIncome());
        loan.setExistingDebts(request.getExistingDebts());
        loan.setPrincipal(request.getPrincipal());
        loan.setAnnualRate(request.getAnnualRate());
        loan.setTenureMonths(request.getTenureMonths());
        loan.setEmi(emi);
        loan.setOutstandingBalance(request.getPrincipal());
        loan.setStatus(STATUS_ACTIVE);
        loan.setSchedule(generateSchedule(request.getTenureMonths(), emi));
        return loan;
    }

    public List<ScheduleRow> generateSchedule(int tenureMonths, double emi) {
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("tenureMonths must be greater than zero.");
        }
        if (emi < 0) {
            throw new IllegalArgumentException("emi cannot be negative.");
        }

        List<ScheduleRow> schedule = new ArrayList<>();
        for (int month = 1; month <= tenureMonths; month++) {
            schedule.add(new ScheduleRow("Month " + month, emi, false));
        }
        return schedule;
    }

    public Loan markPaid(Loan loan, int monthNumber) {
        validateLoanForPayment(loan, monthNumber);

        ScheduleRow row = loan.getSchedule().get(monthNumber - 1);
        if (row.isPaid()) {
            throw new IllegalStateException("This payment row is already paid.");
        }

        row.setPaid(true);
        double updatedBalance = Math.max(0, loan.getOutstandingBalance() - loan.getEmi());
        loan.setOutstandingBalance(updatedBalance);

        if (updatedBalance < CLOSE_TOLERANCE) {
            loan.setOutstandingBalance(0);
            loan.setStatus(STATUS_CLOSED);
        }

        return loan;
    }

    private void validateEligibilityRequest(EligibilityRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Eligibility request is required.");
        }
        validateLoanNumbers(request.getPrincipal(), request.getAnnualRate(), request.getTenureMonths());
        if (request.getMonthlyIncome() < 0) {
            throw new IllegalArgumentException("monthlyIncome cannot be negative.");
        }
        if (request.getExistingDebts() < 0) {
            throw new IllegalArgumentException("existingDebts cannot be negative.");
        }
    }

    private void validateLoanRequest(LoanRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Loan request is required.");
        }
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("customerName is required.");
        }
        validateEligibilityRequest(new EligibilityRequest(
                request.getMonthlyIncome(),
                request.getExistingDebts(),
                request.getPrincipal(),
                request.getAnnualRate(),
                request.getTenureMonths()));
    }

    private void validateLoanNumbers(double principal, double annualRate, int tenureMonths) {
        if (principal < 0) {
            throw new IllegalArgumentException("principal cannot be negative.");
        }
        if (annualRate < 0) {
            throw new IllegalArgumentException("annualRate cannot be negative.");
        }
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("tenureMonths must be greater than zero.");
        }
    }

    private void validateLoanForPayment(Loan loan, int monthNumber) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan is required.");
        }
        if (STATUS_CLOSED.equals(loan.getStatus())) {
            throw new IllegalStateException("Closed loans cannot accept payments.");
        }
        if (loan.getSchedule() == null || loan.getSchedule().isEmpty()) {
            throw new IllegalArgumentException("Loan schedule is required.");
        }
        if (monthNumber < 1 || monthNumber > loan.getSchedule().size()) {
            throw new IllegalArgumentException("monthNumber must match an existing schedule row.");
        }
    }

    public static class EligibilityRequest {
        private double monthlyIncome;
        private double existingDebts;
        private double principal;
        private double annualRate;
        private int tenureMonths;

        public EligibilityRequest() {
        }

        public EligibilityRequest(double monthlyIncome, double existingDebts, double principal, double annualRate,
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

    public static class EligibilityResult {
        private boolean approved;
        private double emi;
        private double overageAmount;
        private String message;

        public EligibilityResult() {
        }

        public EligibilityResult(boolean approved, double emi, double overageAmount, String message) {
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

    public static class LoanRequest {
        private String customerName;
        private double monthlyIncome;
        private double existingDebts;
        private double principal;
        private double annualRate;
        private int tenureMonths;

        public LoanRequest() {
        }

        public LoanRequest(String customerName, double monthlyIncome, double existingDebts, double principal,
                double annualRate, int tenureMonths) {
            this.customerName = customerName;
            this.monthlyIncome = monthlyIncome;
            this.existingDebts = existingDebts;
            this.principal = principal;
            this.annualRate = annualRate;
            this.tenureMonths = tenureMonths;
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
    }

    public static class Loan {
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

    public static class ScheduleRow {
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
}
