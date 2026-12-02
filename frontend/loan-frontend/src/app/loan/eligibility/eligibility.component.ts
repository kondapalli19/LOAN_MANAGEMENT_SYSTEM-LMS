import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';
import { LoanService } from '../../services/loan-service.service';
import { AuthService } from '../../core/auth.service';
import { EligibilityResponse } from '../../models/eligibility';

@Component({
  selector: 'app-eligibility',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './eligibility.component.html',
  styleUrls: ['./eligibility.component.css']
})
export class EligibilityComponent implements OnInit {
  private fb = inject(FormBuilder);
  private loanService = inject(LoanService);
  private auth = inject(AuthService);
  private router = inject(Router);

  form!: FormGroup;
  isChecking = false;
  errorMessage: string | null = null;
  result: EligibilityResponse | null = null;

  ngOnInit(): void {
    this.form = this.fb.group({
      requestedAmount: [null, [Validators.required, Validators.min(1000)]],
      tenureMonths: [null, [Validators.required, Validators.min(3), Validators.max(360)]],
      monthlyIncome: [null, [Validators.required, Validators.min(0)]],
      existingMonthlyObligations: [0, [Validators.min(0)]],
      creditScore: [null, [Validators.min(300), Validators.max(900)]]
    });
  }

  isInvalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c && c.invalid && (c.dirty || c.touched));
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const userId = this.auth.currentUser()?.id;
    if (!userId) {
      this.errorMessage = 'Your session has expired. Please log in again.';
      return;
    }

    const v = this.form.value;
    this.isChecking = true;
    this.errorMessage = null;
    this.result = null;

    this.loanService.checkEligibility({
      userId,
      requestedAmount: Number(v.requestedAmount),
      tenureMonths: Number(v.tenureMonths),
      monthlyIncome: Number(v.monthlyIncome),
      existingMonthlyObligations: Number(v.existingMonthlyObligations) || 0,
      creditScore: v.creditScore ? Number(v.creditScore) : null
    })
    .pipe(finalize(() => (this.isChecking = false)))
    .subscribe({
      next: (res) => (this.result = res.data),
      error: (err) => {
        this.errorMessage =
          err.status === 400 ? 'Please check the values you entered.' :
          err.status === 403 ? 'You do not have permission to check eligibility.' :
          err.status === 429 ? 'Too many requests. Please wait a moment.' :
          'Could not check eligibility. Please try again.';
      }
    });
  }

  reset(): void {
    this.result = null;
    this.errorMessage = null;
    this.form.reset({ existingMonthlyObligations: 0 });
  }

  goBack(): void {
    this.router.navigate(['/']);
  }

  /** Fallback: list every field of the response */
  get resultEntries(): { key: string; value: unknown }[] {
    return Object.entries(this.result ?? {}).map(([key, value]) => ({
      key: key.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase()),
      value
    }));
  }
}