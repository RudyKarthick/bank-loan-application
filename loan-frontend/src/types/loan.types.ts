export type LoanStatus = 'Active' | 'Closed';

export interface LoanDraft {
  customerName: string;
  monthlyIncome: string;
  existingDebts: string;
  principal: string;
  annualRate: string;
  tenureMonths: string;
}

export interface EligibilityRequest {
  monthlyIncome: number;
  existingDebts: number;
  principal: number;
  annualRate: number;
  tenureMonths: number;
}

export interface EligibilityResponse {
  approved: boolean;
  emi: number;
  overageAmount: number;
  message: string;
}

export interface LoanRequest extends EligibilityRequest {
  customerName: string;
}

export interface ScheduleRow {
  month: string;
  emi: number;
  paid: boolean;
}

export interface LoanResponse {
  customerName: string;
  monthlyIncome: number;
  existingDebts: number;
  principal: number;
  annualRate: number;
  tenureMonths: number;
  emi: number;
  outstandingBalance: number;
  status: LoanStatus;
  schedule: ScheduleRow[];
}

export interface MarkPaidRequest {
  monthNumber: number;
}
