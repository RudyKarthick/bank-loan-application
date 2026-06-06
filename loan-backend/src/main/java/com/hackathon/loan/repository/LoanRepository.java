package com.hackathon.loan.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hackathon.loan.model.LoanRecord;

@Repository
public interface LoanRepository extends JpaRepository<LoanRecord, Long> {

    Optional<LoanRecord> findFirstByOrderByInternalIdAsc();

    Optional<LoanRecord> findFirstByStatusOrderByInternalIdAsc(String status);
}
