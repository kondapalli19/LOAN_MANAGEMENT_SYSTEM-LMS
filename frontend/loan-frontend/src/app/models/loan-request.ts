export interface LoanRequest {
  userId: number;
  loanAmount: number;   // min 0.01
  tenureMonths: number; // min 1
}