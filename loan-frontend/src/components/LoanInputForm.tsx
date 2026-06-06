import type { LoanDraft } from '../types/loan.types';

interface LoanInputFormProps {
  draft: LoanDraft;
  isChecking: boolean;
  isDraftComplete: boolean;
  onChange: (field: keyof LoanDraft, value: string) => void;
  onCheckEligibility: () => void;
}

export function LoanInputForm({
  draft,
  isChecking,
  isDraftComplete,
  onChange,
  onCheckEligibility
}: LoanInputFormProps) {
  return (
    <form
      className="loanForm"
      onSubmit={(event) => {
        event.preventDefault();
        onCheckEligibility();
      }}
    >
      <label>
        Customer name
        <input
          value={draft.customerName}
          onChange={(event) => onChange('customerName', event.target.value)}
          autoComplete="name"
          required
        />
      </label>

      <label>
        Monthly income
        <input
          type="number"
          min="0"
          step="0.01"
          value={draft.monthlyIncome}
          onChange={(event) => onChange('monthlyIncome', event.target.value)}
          required
        />
      </label>

      <label>
        Existing debts
        <input
          type="number"
          min="0"
          step="0.01"
          value={draft.existingDebts}
          onChange={(event) => onChange('existingDebts', event.target.value)}
          required
        />
      </label>

      <label>
        Loan amount
        <input
          type="number"
          min="0"
          step="0.01"
          value={draft.principal}
          onChange={(event) => onChange('principal', event.target.value)}
          required
        />
      </label>

      <label>
        Annual rate
        <input
          type="number"
          min="0"
          step="0.01"
          value={draft.annualRate}
          onChange={(event) => onChange('annualRate', event.target.value)}
          required
        />
      </label>

      <label>
        Tenure months
        <input
          type="number"
          min="1"
          step="1"
          value={draft.tenureMonths}
          onChange={(event) => onChange('tenureMonths', event.target.value)}
          required
        />
      </label>

      <button type="submit" className="primaryButton" disabled={!isDraftComplete || isChecking}>
        {isChecking ? 'Checking...' : 'Check Eligibility'}
      </button>
    </form>
  );
}
