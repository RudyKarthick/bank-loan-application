import { useCallback, useEffect, useMemo, useState } from 'react';

import {
  checkEligibility,
  createLoan,
  getLoan,
  markPaid
} from '../api/loanApi';
import type {
  EligibilityRequest,
  EligibilityResponse,
  LoanDraft,
  LoanRequest,
  LoanResponse
} from '../types/loan.types';

const initialDraft: LoanDraft = {
  customerName: '',
  monthlyIncome: '',
  existingDebts: '',
  principal: '',
  annualRate: '',
  tenureMonths: ''
};

function toNumber(value: string): number {
  return Number(value);
}

function toEligibilityRequest(draft: LoanDraft): EligibilityRequest {
  return {
    monthlyIncome: toNumber(draft.monthlyIncome),
    existingDebts: toNumber(draft.existingDebts),
    principal: toNumber(draft.principal),
    annualRate: toNumber(draft.annualRate),
    tenureMonths: toNumber(draft.tenureMonths)
  };
}

function toLoanRequest(draft: LoanDraft): LoanRequest {
  return {
    customerName: draft.customerName.trim(),
    ...toEligibilityRequest(draft)
  };
}

export function useLoanState() {
  const [draft, setDraft] = useState<LoanDraft>(initialDraft);
  const [eligibility, setEligibility] = useState<EligibilityResponse | null>(null);
  const [loan, setLoan] = useState<LoanResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isChecking, setIsChecking] = useState(false);
  const [isCreating, setIsCreating] = useState(false);
  const [isLoadingLoan, setIsLoadingLoan] = useState(false);
  const [payingMonth, setPayingMonth] = useState<number | null>(null);

  const canCreateLoan = Boolean(eligibility?.approved) && !isCreating;

  const isDraftComplete = useMemo(() => {
    return Object.values(draft).every((value) => value.trim() !== '');
  }, [draft]);

  const updateDraft = useCallback((field: keyof LoanDraft, value: string) => {
    setDraft((current) => ({ ...current, [field]: value }));
    setEligibility(null);
    setError(null);
  }, []);

  const loadCurrentLoan = useCallback(async () => {
    setIsLoadingLoan(true);
    try {
      const currentLoan = await getLoan();
      setLoan(currentLoan);
    } catch {
      setLoan(null);
    } finally {
      setIsLoadingLoan(false);
    }
  }, []);

  const submitEligibility = useCallback(async () => {
    setError(null);
    setIsChecking(true);
    try {
      const result = await checkEligibility(toEligibilityRequest(draft));
      setEligibility(result);
    } catch (caught) {
      setEligibility(null);
      setError(caught instanceof Error ? caught.message : 'Eligibility check failed.');
    } finally {
      setIsChecking(false);
    }
  }, [draft]);

  const submitCreateLoan = useCallback(async () => {
    setError(null);
    setIsCreating(true);
    try {
      const createdLoan = await createLoan(toLoanRequest(draft));
      setLoan(createdLoan);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : 'Loan creation failed.');
    } finally {
      setIsCreating(false);
    }
  }, [draft]);

  const submitMarkPaid = useCallback(async (monthNumber: number) => {
    setError(null);
    setPayingMonth(monthNumber);
    try {
      const updatedLoan = await markPaid({ monthNumber });
      setLoan(updatedLoan);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : 'Payment update failed.');
    } finally {
      setPayingMonth(null);
    }
  }, []);

  useEffect(() => {
    void loadCurrentLoan();
  }, [loadCurrentLoan]);

  return {
    draft,
    eligibility,
    loan,
    error,
    isChecking,
    isCreating,
    isLoadingLoan,
    isDraftComplete,
    canCreateLoan,
    payingMonth,
    updateDraft,
    submitEligibility,
    submitCreateLoan,
    submitMarkPaid
  };
}
