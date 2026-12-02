import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Loan } from '../models/loan';
import { LoanRequest } from '../models/loan-request';
import { ApiResponse } from '../models/api-response';
import { EligibilityRequest, EligibilityResponse } from '../models/eligibility';

export interface LoanData {
  userName: any;
  loanId?: number;
  userId: number;
  loanAmount: number;
  interestRate: number;
  tenureMonths: number;
  emiAmount?: number;
  status?: string;
  createdDate?: string;
  active?: boolean;
  paymentsMade?: number;
  totalPayments?: number;
  purpose?: string;
  disbursedDate?: string;
  nextPaymentDate?: string;
  outstandingBalance?: number;
}

/** Spring Data Page<T> shape */
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;   // current page (0-based)
  size: number;
  first: boolean;
  last: boolean;
}

export interface LoanSearchParams {
  userId?: number | null;
  status?: string | null;
  active?: boolean | null;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class LoanService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/api/loans`;

  /**
   * Pass the same idempotencyKey when retrying the same submission.
   * Generate a new one only after a successful create.
   */
  createLoan(loanRequest: LoanRequest, idempotencyKey = crypto.randomUUID()): Observable<ApiResponse<Loan>> {
    return this.http.post<ApiResponse<Loan>>(this.baseUrl, loanRequest, {
      headers: new HttpHeaders({ 'Idempotency-Key': idempotencyKey })
    });
  }

  getLoansByUser(
    userId: number,
    page = 0,
    size = 10
  ): Observable<ApiResponse<Page<Loan>>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<ApiResponse<Page<Loan>>>(
      `${this.baseUrl}/user/${userId}`,
      { params }
    );
  }

  getLoanById(loanId: number): Observable<ApiResponse<Loan>> {
    return this.http.get<ApiResponse<Loan>>(`${this.baseUrl}/${loanId}`);
  }

  // Your backend expects LoanUpdateRequest; send only the fields it accepts
  updateLoanById(loanId: number, loan: Partial<Loan>): Observable<ApiResponse<Loan>> {
    return this.http.put<ApiResponse<Loan>>(`${this.baseUrl}/${loanId}`, loan);
  }

  // `version` is required for optimistic locking; take it from the loan you loaded
  deleteLoanById(loanId: number, version: number): Observable<ApiResponse<void>> {
    const params = new HttpParams().set('version', version);
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${loanId}`, { params });
  }

  // Returns a bare Page<Loan>, not wrapped in ApiResponse
  searchLoans(filters: LoanSearchParams): Observable<Page<Loan>> {
    let params = new HttpParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== null && value !== undefined) {
        params = params.set(key, String(value));
      }
    });
    return this.http.get<Page<Loan>>(`${this.baseUrl}/search`, { params });
  }

  approveLoan(loanId: number): Observable<ApiResponse<Loan>> {
    return this.http.patch<ApiResponse<Loan>>(`${this.baseUrl}/${loanId}/approve`, {});
  }

  rejectLoan(loanId: number): Observable<ApiResponse<Loan>> {
    return this.http.patch<ApiResponse<Loan>>(`${this.baseUrl}/${loanId}/reject`, {});
  }

  checkEligibility(request: EligibilityRequest): Observable<ApiResponse<EligibilityResponse>> {
    return this.http.post<ApiResponse<EligibilityResponse>>(`${this.baseUrl}/eligibility`, request);
  }
}