import type { EligibilityResponse } from '../types/loan.types';

interface EligibilityResultBoxProps {
  eligibility: EligibilityResponse | null;
}

function formatCurrency(value: number): string {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2
  }).format(value);
}

export function EligibilityResultBox({ eligibility }: EligibilityResultBoxProps) {
  if (!eligibility) {
    return <div className="resultBox neutral">Eligibility not checked.</div>;
  }

  return (
    <div className={eligibility.approved ? 'resultBox approved' : 'resultBox rejected'}>
      <strong>{eligibility.approved ? 'Approved' : 'Rejected'}</strong>
      <span>EMI {formatCurrency(eligibility.emi)}</span>
      {!eligibility.approved ? <span>Overage {formatCurrency(eligibility.overageAmount)}</span> : null}
    </div>
  );
}
