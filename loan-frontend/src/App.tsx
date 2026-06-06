import { CreateLoanButton } from './components/CreateLoanButton';
import { EligibilityResultBox } from './components/EligibilityResultBox';
import { LoanInputForm } from './components/LoanInputForm';
import { LoanSummaryPanel } from './components/LoanSummaryPanel';
import { PaymentScheduleTable } from './components/PaymentScheduleTable';
import { useLoanState } from './hooks/useLoanState';

export default function App() {
  const loanState = useLoanState();

  return (
    <main className="appShell">
      <section className="pageBand inputBand">
        <div className="sectionInner inputGrid">
          <div>
            <div className="sectionLabel">Loan Servicing</div>
            <h1>Bank Loan Application</h1>
          </div>

          <div className="workflowPanel">
            <LoanInputForm
              draft={loanState.draft}
              isChecking={loanState.isChecking}
              isDraftComplete={loanState.isDraftComplete}
              onChange={loanState.updateDraft}
              onCheckEligibility={loanState.submitEligibility}
            />

            <div className="actionColumn">
              <EligibilityResultBox eligibility={loanState.eligibility} />
              <CreateLoanButton
                disabled={!loanState.canCreateLoan}
                isCreating={loanState.isCreating}
                onCreateLoan={loanState.submitCreateLoan}
              />
              {loanState.error ? <div className="errorBox">{loanState.error}</div> : null}
            </div>
          </div>
        </div>
      </section>

      <section className="pageBand accountBand">
        <div className="sectionInner">
          {loanState.loan ? (
            <>
              <LoanSummaryPanel loan={loanState.loan} />
              <PaymentScheduleTable
                loan={loanState.loan}
                payingMonth={loanState.payingMonth}
                onMarkPaid={loanState.submitMarkPaid}
              />
            </>
          ) : (
            <div className="emptyState">
              {loanState.isLoadingLoan ? 'Loading loan account...' : 'No loan account created.'}
            </div>
          )}
        </div>
      </section>
    </main>
  );
}
