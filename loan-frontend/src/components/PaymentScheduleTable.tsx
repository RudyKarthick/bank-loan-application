import type { LoanResponse } from '../types/loan.types';
import { PaymentScheduleRow } from './PaymentScheduleRow';

interface PaymentScheduleTableProps {
  loan: LoanResponse;
  payingMonth: number | null;
  onMarkPaid: (monthNumber: number) => void;
}

export function PaymentScheduleTable({ loan, payingMonth, onMarkPaid }: PaymentScheduleTableProps) {
  const isClosed = loan.status === 'Closed';

  return (
    <div className="tableWrap">
      <table>
        <thead>
          <tr>
            <th>Month</th>
            <th>EMI</th>
            <th>Payment</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {loan.schedule.map((row, index) => (
            <PaymentScheduleRow
              key={row.month}
              row={row}
              monthNumber={index + 1}
              disabled={isClosed || row.paid || payingMonth !== null}
              isPaying={payingMonth === index + 1}
              onMarkPaid={onMarkPaid}
            />
          ))}
        </tbody>
      </table>
    </div>
  );
}
