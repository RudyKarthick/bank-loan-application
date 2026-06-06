import type { ScheduleRow } from '../types/loan.types';

interface PaymentScheduleRowProps {
  row: ScheduleRow;
  monthNumber: number;
  disabled: boolean;
  isPaying: boolean;
  onMarkPaid: (monthNumber: number) => void;
}

function formatCurrency(value: number): string {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2
  }).format(value);
}

export function PaymentScheduleRow({
  row,
  monthNumber,
  disabled,
  isPaying,
  onMarkPaid
}: PaymentScheduleRowProps) {
  return (
    <tr className={row.paid ? 'paidRow' : undefined}>
      <td>{row.month}</td>
      <td>{formatCurrency(row.emi)}</td>
      <td>
        <span className={row.paid ? 'paidBadge' : 'unpaidBadge'}>{row.paid ? 'Paid' : 'Unpaid'}</span>
      </td>
      <td>
        <button type="button" className="payButton" disabled={disabled} onClick={() => onMarkPaid(monthNumber)}>
          {isPaying ? 'Saving...' : 'Mark Paid'}
        </button>
      </td>
    </tr>
  );
}
