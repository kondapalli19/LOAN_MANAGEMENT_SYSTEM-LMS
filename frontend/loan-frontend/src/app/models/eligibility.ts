export interface EligibilityRequest {
    userId: number;
    requestedAmount: number;       // min 1000
    tenureMonths: number;          // 3 to 360
    monthlyIncome: number;         // min 0
    existingMonthlyObligations: number;
    creditScore?: number | null;   // 300 to 900
  }
  
  // Adjust to match your Java EligibilityResponse
  export interface EligibilityResponse {
    eligible?: boolean;
    maxEligibleAmount?: number;
    estimatedEmi?: number;
    reason?: string;
    message?: string;
    [key: string]: unknown;
  }