import type {
  EligibilityRequest,
  EligibilityResponse,
  LoanRequest,
  LoanResponse,
  MarkPaidRequest
} from '../types/loan.types';

const API_BASE_URL = 'http://localhost:8080';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...init?.headers
    },
    ...init
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || `Request failed with status ${response.status}`);
  }

  return response.json() as Promise<T>;
}

export function checkEligibility(payload: EligibilityRequest): Promise<EligibilityResponse> {
  return request<EligibilityResponse>('/api/eligibility', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export function createLoan(payload: LoanRequest): Promise<LoanResponse> {
  return request<LoanResponse>('/api/loan', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}

export function getLoan(): Promise<LoanResponse> {
  return request<LoanResponse>('/api/loan');
}

export function markPaid(payload: MarkPaidRequest): Promise<LoanResponse> {
  return request<LoanResponse>('/api/loan/pay', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
}
