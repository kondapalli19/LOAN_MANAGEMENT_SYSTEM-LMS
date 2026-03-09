import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { LoanService } from '../../services/loan-service.service';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-loan-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './loan-create.component.html',
  styleUrls: ['./loan-create.component.css']
})
export class LoanCreateComponent implements OnInit, OnDestroy {

  loanForm: FormGroup;
  estimatedEmi = 0;                        // ← NEW
  private sub = new Subscription();        // ← NEW

  constructor(
    private fb: FormBuilder,
    private loanService: LoanService
  ) {
    this.loanForm = this.fb.group({
      userId:       [1,  Validators.required],
      loanAmount:   ['', Validators.required],
      interestRate: ['', Validators.required],
      tenureMonths: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    // Live EMI recalculates on every keystroke   ← NEW
    this.sub.add(
      this.loanForm.valueChanges.subscribe(() => this.calculateEmi())
    );
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();                 // ← NEW
  }

  // EMI = P × r(1+r)^n / ((1+r)^n − 1)   ← NEW
  calculateEmi(): void {
    const { loanAmount, interestRate, tenureMonths } = this.loanForm.value;
    if (loanAmount > 0 && interestRate > 0 && tenureMonths > 0) {
      const r = interestRate / 1200;
      const n = tenureMonths;
      this.estimatedEmi = Math.round(
        (loanAmount * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1)
      );
    } else {
      this.estimatedEmi = 0;
    }
  }

  // Shows error only after user has touched the field   ← NEW
  isInvalid(field: string): boolean {
    const ctrl = this.loanForm.get(field);
    return !!(ctrl && ctrl.invalid && ctrl.touched);
  }

  createLoan(): void {
    if (this.loanForm.invalid) {
      this.loanForm.markAllAsTouched();     // ← shows all errors on bad submit
      return;
    }

    this.loanService.createLoan(this.loanForm.value).subscribe({
      next: (res) => {
        console.log('Loan created', res);
        alert('Loan Created Successfully');
        this.loanForm.reset();
        this.estimatedEmi = 0;             // ← reset preview too
      },
      error: (err) => console.error(err)
    });
  }
}