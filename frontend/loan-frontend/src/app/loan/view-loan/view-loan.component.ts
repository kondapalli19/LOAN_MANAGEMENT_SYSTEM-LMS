import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { finalize } from 'rxjs/operators';
import { Loan } from '../../models/loan';
import { LoanService } from '../../services/loan-service.service';

@Component({
  selector: 'app-view-loan',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './view-loan.component.html',
  styleUrls: ['./view-loan.component.css']
})
export class ViewLoanComponent implements OnInit {
  loan: Loan | null = null;
  isLoading = true;
  errorMessage: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private loanService: LoanService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    const loanId = idParam ? Number(idParam) : NaN;

    if (!idParam || Number.isNaN(loanId)) {
      this.isLoading = false;
      this.errorMessage = 'No valid loan ID was provided.';
      return;
    }
    this.fetchLoan(loanId);
  }

  fetchLoan(loanId: number): void {
    this.isLoading = true;
    this.errorMessage = null;

    this.loanService
      .getLoanById(loanId)
      .pipe(finalize(() => (this.isLoading = false)))
      .subscribe({
        next: (res) => (this.loan = res.data),   // unwrap ApiResponse
        error: (err) => {
          this.loan = null;
          this.errorMessage = err.status === 403
            ? 'You do not have permission to view this loan.'
            : "We couldn't load this loan. Please try again.";
        }
      });
  }

  retry(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) this.fetchLoan(Number(idParam));
  }

  goBack(): void {
    this.router.navigate(['/']);
  }

  /** No username in the backend response yet, so use the user id */
  get initials(): string {
    return this.loan ? String(this.loan.userId).slice(0, 2) : '?';
  }

  /** Percent of the principal already repaid, from the real fields */
  get progressPercent(): number {
    if (!this.loan || !this.loan.loanAmount) return 0;
    const repaid = this.loan.loanAmount - (this.loan.outstandingAmount ?? this.loan.loanAmount);
    return Math.max(0, Math.min(100, Math.round((repaid / this.loan.loanAmount) * 100)));
  }

  get statusClass(): string {
    switch (this.loan?.status) {
      case 'APPROVED': return 'status-approved';
      case 'REJECTED': return 'status-rejected';
      case 'CLOSED':   return 'status-closed';
      default:         return 'status-pending';
    }
  }

  editLoan(): void {
    if (this.loan) this.router.navigate(['/edit-loan', this.loan.loanId]);
  }
}