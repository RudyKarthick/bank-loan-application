import type { LoanResponse } from '../types/loan.types';

interface LoanSummaryPanelProps {
  loan: LoanResponse;
}

function formatCurrency(value: number): string {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2
  }).format(value);
}

export function LoanSummaryPanel({ loan }: LoanSummaryPanelProps) {
  return (
    <div className="summaryPanel">
      <div>
        <div className="sectionLabel">Current Account</div>
        <h2>{loan.customerName}</h2>
      </div>

      <div className="summaryMetrics">
        <div>
          <span>Total amount</span>
          <strong>{formatCurrency(loan.principal)}</strong>
        </div>
        <div>
          <span>Outstanding balance</span>
          <strong>{formatCurrency(loan.outstandingBalance)}</strong>
        </div>
        <div>
          <span>EMI</span>
          <strong>{formatCurrency(loan.emi)}</strong>
        </div>
        <div>
          <span>Status</span>
          <strong className={loan.status === 'Closed' ? 'status closed' : 'status active'}>{loan.status}</strong>
        </div>
      </div>
    </div>
  );
}
