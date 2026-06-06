package com.hackathon.loan.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackathon.loan.dto.EligibilityRequestDTO;
import com.hackathon.loan.dto.EligibilityResponseDTO;
import com.hackathon.loan.dto.LoanRequestDTO;
import com.hackathon.loan.dto.LoanResponseDTO;
import com.hackathon.loan.dto.MarkPaidRequestDTO;
import com.hackathon.loan.model.LoanRecord;
import com.hackathon.loan.model.ScheduleRow;
import com.hackathon.loan.repository.LoanRepository;
import com.hackathon.loan.service.LoanService;

@RestController
@RequestMapping("/api")
public class LoanController {

    private final LoanService loanService;
    private final LoanRepository loanRepository;
    private final ObjectMapper objectMapper;

    public LoanController(LoanService loanService, LoanRepository loanRepository, ObjectMapper objectMapper) {
        this.loanService = loanService;
        this.loanRepository = loanRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/eligibility")
    public EligibilityResponseDTO checkEligibility(@RequestBody EligibilityRequestDTO request) {
        requireRequest(request, "Eligibility request is required.");

        LoanService.EligibilityResult result = loanService.evaluateEligibility(toServiceEligibilityRequest(request));
        return new EligibilityResponseDTO(
                result.isApproved(),
                result.getEmi(),
                result.getOverageAmount(),
                result.getMessage());
    }

    @PostMapping("/loan")
    public LoanResponseDTO createLoan(@RequestBody LoanRequestDTO request) {
        requireRequest(request, "Loan request is required.");

        LoanService.Loan loan = loanService.createLoan(toServiceLoanRequest(request));
        loanRepository.deleteAll();
        LoanRecord record = new LoanRecord();
        copyLoanToRecord(loan, record);
        return toResponse(loanRepository.save(record));
    }

    @PostMapping("/loan/pay")
    public LoanResponseDTO markPaid(@RequestBody MarkPaidRequestDTO request) {
        requireRequest(request, "Mark paid request is required.");

        LoanRecord record = findCurrentLoan();

        LoanService.Loan loan = toServiceLoan(record);
        LoanService.Loan updatedLoan = loanService.markPaid(loan, request.getMonthNumber());
        copyLoanToRecord(updatedLoan, record);
        return toResponse(loanRepository.save(record));
    }

    @GetMapping("/loan")
    public LoanResponseDTO getLoan() {
        return toResponse(findCurrentLoan());
    }

    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    public ResponseEntity<String> handleBadRequest(RuntimeException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    private void requireRequest(Object request, String message) {
        if (request == null) {
            throw new IllegalArgumentException(message);
        }
    }

    private LoanRecord findCurrentLoan() {
        return loanRepository.findFirstByStatusOrderByInternalIdAsc(LoanService.STATUS_ACTIVE)
                .or(() -> loanRepository.findFirstByOrderByInternalIdAsc())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No loan found."));
    }

    private LoanService.EligibilityRequest toServiceEligibilityRequest(EligibilityRequestDTO request) {
        return new LoanService.EligibilityRequest(
                request.getMonthlyIncome(),
                request.getExistingDebts(),
                request.getPrincipal(),
                request.getAnnualRate(),
                request.getTenureMonths());
    }

    private LoanService.LoanRequest toServiceLoanRequest(LoanRequestDTO request) {
        return new LoanService.LoanRequest(
                request.getCustomerName(),
                request.getMonthlyIncome(),
                request.getExistingDebts(),
                request.getPrincipal(),
                request.getAnnualRate(),
                request.getTenureMonths());
    }

    private LoanResponseDTO toResponse(LoanRecord record) {
        return new LoanResponseDTO(
                record.getCustomerName(),
                record.getMonthlyIncome(),
                record.getExistingDebts(),
                record.getPrincipal(),
                record.getAnnualRate(),
                record.getTenureMonths(),
                record.getEmi(),
                record.getOutstandingBalance(),
                record.getStatus(),
                readSchedule(record.getScheduleJson()));
    }

    private LoanService.Loan toServiceLoan(LoanRecord record) {
        LoanService.Loan loan = new LoanService.Loan();
        loan.setCustomerName(record.getCustomerName());
        loan.setMonthlyIncome(record.getMonthlyIncome());
        loan.setExistingDebts(record.getExistingDebts());
        loan.setPrincipal(record.getPrincipal());
        loan.setAnnualRate(record.getAnnualRate());
        loan.setTenureMonths(record.getTenureMonths());
        loan.setEmi(record.getEmi());
        loan.setOutstandingBalance(record.getOutstandingBalance());
        loan.setStatus(record.getStatus());
        loan.setSchedule(toServiceSchedule(readSchedule(record.getScheduleJson())));
        return loan;
    }

    private void copyLoanToRecord(LoanService.Loan loan, LoanRecord record) {
        record.setCustomerName(loan.getCustomerName());
        record.setMonthlyIncome(loan.getMonthlyIncome());
        record.setExistingDebts(loan.getExistingDebts());
        record.setPrincipal(loan.getPrincipal());
        record.setAnnualRate(loan.getAnnualRate());
        record.setTenureMonths(loan.getTenureMonths());
        record.setEmi(loan.getEmi());
        record.setOutstandingBalance(loan.getOutstandingBalance());
        record.setStatus(loan.getStatus());
        record.setScheduleJson(writeSchedule(toModelSchedule(loan.getSchedule())));
    }

    private List<ScheduleRow> readSchedule(String scheduleJson) {
        if (scheduleJson == null || scheduleJson.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(scheduleJson, new TypeReference<List<ScheduleRow>>() {
            });
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read loan schedule.",
                    exception);
        }
    }

    private String writeSchedule(List<ScheduleRow> schedule) {
        try {
            return objectMapper.writeValueAsString(schedule);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save loan schedule.",
                    exception);
        }
    }

    private List<ScheduleRow> toModelSchedule(List<LoanService.ScheduleRow> serviceRows) {
        List<ScheduleRow> rows = new ArrayList<>();
        for (LoanService.ScheduleRow serviceRow : serviceRows) {
            rows.add(new ScheduleRow(serviceRow.getMonth(), serviceRow.getEmi(), serviceRow.isPaid()));
        }
        return rows;
    }

    private List<LoanService.ScheduleRow> toServiceSchedule(List<ScheduleRow> modelRows) {
        List<LoanService.ScheduleRow> rows = new ArrayList<>();
        for (ScheduleRow modelRow : modelRows) {
            rows.add(new LoanService.ScheduleRow(modelRow.getMonth(), modelRow.getEmi(), modelRow.isPaid()));
        }
        return rows;
    }
}
