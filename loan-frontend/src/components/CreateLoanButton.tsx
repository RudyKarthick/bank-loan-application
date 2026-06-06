interface CreateLoanButtonProps {
  disabled: boolean;
  isCreating: boolean;
  onCreateLoan: () => void;
}

export function CreateLoanButton({ disabled, isCreating, onCreateLoan }: CreateLoanButtonProps) {
  return (
    <button type="button" className="createButton" disabled={disabled || isCreating} onClick={onCreateLoan}>
      {isCreating ? 'Creating...' : 'Create Loan'}
    </button>
  );
}
