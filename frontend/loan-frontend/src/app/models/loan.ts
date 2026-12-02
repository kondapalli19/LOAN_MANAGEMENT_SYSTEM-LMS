export type LoanStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | string;
// Replace with the exact values from your LoanStatus enum

export interface Loan {
  loanId: number;
  userId: number;
  loanAmount: number;          // BigDecimal -> number
  interestRate: number;
  tenureMonths: number;
  emiAmount?: number | null;
  status?: LoanStatus | null;
  createdDate?: string | null; // LocalDate -> "yyyy-MM-dd"
  active?: boolean | null;
  version: number;             // needed for delete (optimistic locking)
  outstandingAmount: number;
}