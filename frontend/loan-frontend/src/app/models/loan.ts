export interface Loan {
  loanId?: number;
  userId: number;
  loanAmount: number;
  interestRate: number;
  tenureMonths: number;
  emiAmount?: number;
  status?: string;
  createdDate?: string;
  active?: boolean;
}