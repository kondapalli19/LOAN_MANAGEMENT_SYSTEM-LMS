import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';
import { Loan } from '../../models/loan';
import { LoanService } from '../../services/loan-service.service';

@Component({
  selector: 'app-edit-loan',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule],
  templateUrl: './edit-loan.component.html',
  styleUrls: ['./edit-loan.component.css']
})
export class EditLoanComponent implements OnInit {
  loan: Loan | null = null;
  form!: FormGroup;

  loanIdNum!: number;
  isLoading = true;
  isSaving = false;
  loadError: string | null = null;
  saveError: string | null = null;
  saveSuccess = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
    private loanService: LoanService
  ) {}

  ngOnInit(): void {
    this.buildForm();

    const idParam = this.route.snapshot.paramMap.get('id');
    const loanId = idParam ? Number(idParam) : NaN;

    if (!idParam || Number.isNaN(loanId)) {
      this.isLoading = false;
      this.loadError = 'No valid loan ID was provided.';
      return;
    }

    this.loanIdNum = loanId;
    this.fetchLoan(loanId);
  }

  private buildForm(): void {
    this.form = this.fb.group({
      // Editable
      loanAmount:   [null, [Validators.required, Validators.min(0.01)]],
      tenureMonths: [null, [Validators.required, Validators.min(1)]],

      // Read-only (set by the server)
      userId:            [{ value: null, disabled: true }],
      interestRate:      [{ value: null, disabled: true }],
      emiAmount:         [{ value: null, disabled: true }],
      status:            [{ value: '', disabled: true }],
      outstandingAmount: [{ value: null, disabled: true }]
    });
  }

  fetchLoan(loanId: number): void {
    this.isLoading = true;
    this.loadError = null;

    this.loanService
      .getLoanById(loanId)
      .pipe(finalize(() => (this.isLoading = false)))
      .subscribe({
        next: (res) => {
          const loan = res.data;               // unwrap ApiResponse
          this.loan = loan;
          this.form.patchValue({
            loanAmount: loan.loanAmount,
            tenureMonths: loan.tenureMonths,
            userId: loan.userId,
            interestRate: loan.interestRate,
            emiAmount: loan.emiAmount ?? null,
            status: loan.status ?? '',
            outstandingAmount: loan.outstandingAmount
          });
        },
        error: (err) => {
          this.loan = null;
          this.loadError = err.status === 403
            ? 'You do not have permission to view this loan.'
            : "We couldn't load this loan. Please try again.";
        }
      });
  }

  /** Preview only: the server calculates the real EMI on save */
  get estimatedEmi(): number {
    const amount = Number(this.form.get('loanAmount')?.value) || 0;
    const tenure = Number(this.form.get('tenureMonths')?.value) || 0;
    const rate = Number(this.loan?.interestRate) || 0;

    if (amount <= 0 || tenure <= 0) return 0;

    const r = rate / 100 / 12;
    const emi = r === 0
      ? amount / tenure
      : (amount * r * Math.pow(1 + r, tenure)) / (Math.pow(1 + r, tenure) - 1);

    return Math.round(emi * 100) / 100;
  }

  onSubmit(): void {
    this.saveError = null;
    this.saveSuccess = false;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (!this.loan) return;

    const { loanAmount, tenureMonths } = this.form.getRawValue();

    // Send only what the backend should accept, plus version for optimistic locking
    const payload: Partial<Loan> = {
      loanAmount,
      tenureMonths,
      version: this.loan.version
    };

    this.isSaving = true;

    this.loanService
      .updateLoanById(this.loanIdNum, payload)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.saveSuccess = true;
          this.router.navigate(['/']);
        },
        error: (err) => {
          if (err.status === 409) {
            this.saveError = 'This loan was changed by someone else. Reloading the latest version.';
            this.fetchLoan(this.loanIdNum);
          } else if (err.status === 403) {
            this.saveError = 'You do not have permission to edit loans.';
          } else {
            this.saveError = "We couldn't save your changes. Please try again.";
          }
        }
      });
  }

  cancel(): void {
    this.router.navigate(['/']);
  }

  retry(): void {
    if (this.loanIdNum) this.fetchLoan(this.loanIdNum);
  }

  get f() {
    return this.form.controls;
  }
}