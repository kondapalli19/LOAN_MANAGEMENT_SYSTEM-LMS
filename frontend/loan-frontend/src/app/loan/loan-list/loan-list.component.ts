import { Component, HostListener, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { LoanService } from '../../services/loan-service.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-loan-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './loan-list.component.html',
  styleUrls: ['./loan-list.component.css']
})
export class LoanListComponent implements OnInit {

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.closeModal();
  }

  // ── Data ──────────────────────────────────────────────────────
  loans: any[] = [];
  totalRecords = 0;
  totalPages = 0;
  isModalOpen = false;
  loanForm!: FormGroup;

  // ── Pagination state ──────────────────────────────────────────
  page = 0;
  size = 10;

  // ── UI state ──────────────────────────────────────────────────
  isDark = false;
  isLoading = false;
  searchQuery = '';
  statusFilter = '';
  skeletonRows = [1, 2, 3, 4, 5];

  // ── Avatar colors ─────────────────────────────────────────────
  private readonly avatarPalette = [
    '#1d4ed8', '#7c3aed', '#0891b2',
    '#059669', '#b45309', '#dc2626', '#9333ea'
  ];

  constructor(private loanService: LoanService, private router: Router, private fb: FormBuilder ) { }

  ngOnInit(): void {
    this.loanForm = this.fb.group({
    userId:       [1, [Validators.required, Validators.min(1)]],
    loanAmount:   [null, [Validators.required, Validators.min(1)]],
    tenureMonths: [null, [Validators.required, Validators.min(1)]],
  });
    this.loadLoans();
  }

  // ── Computed getters ──────────────────────────────────────────
  get totalLoans(): number { return this.totalRecords; }
  get totalAmount(): number { return this.loans.reduce((s, l) => s + (l.loanAmount ?? 0), 0); }
  get approvedCount(): number { return this.loans.filter(l => l.status === 'APPROVED').length; }
  get approvedPct(): number {
    return this.loans.length
      ? Math.round((this.approvedCount / this.loans.length) * 100)
      : 0;
  }
  get avgEmi(): number {
    return this.loans.length
      ? this.loans.reduce((s, l) => s + (l.emiAmount ?? 0), 0) / this.loans.length
      : 0;
  }

  get pageRange(): number[] {
    const total = this.totalPages;
    if (total <= 7) return Array.from({ length: total }, (_, i) => i);
    const pages = new Set<number>();
    pages.add(0);
    pages.add(total - 1);
    for (let i = Math.max(1, this.page - 2); i <= Math.min(total - 2, this.page + 2); i++) {
      pages.add(i);
    }
    return Array.from(pages).sort((a, b) => a - b);
  }

  get estimatedEmi(): number {
  const { loanAmount, tenureMonths } = this.loanForm.value;
  if (!loanAmount || !tenureMonths) return 0;
  const r = 8.5 / 12 / 100;
  const n = tenureMonths;
  return loanAmount * r * Math.pow(1 + r, n) / (Math.pow(1 + r, n) - 1);
}

isInvalid(field: string): boolean {
  const c = this.loanForm.get(field);
  return !!(c && c.invalid && (c.dirty || c.touched));
}

submitLoan(): void {
  if (this.loanForm.invalid) {
    this.loanForm.markAllAsTouched();
    return;
  }
  this.loanService.createLoan(this.loanForm.value).subscribe({
    next: (res) => {
      console.log('Loan created', res);
      this.closeModal();
      this.loadLoans();
    },
    error: (err) => console.error(err)
  });
}

  // ── Data loading ──────────────────────────────────────────────
  loadLoans(): void {
    this.isLoading = true;
    this.loanService.getLoansByUser(1, this.page, this.size).subscribe({
      next: (res) => {
        this.loans = res.content ?? [];
        this.totalPages = res.totalPages ?? 0;
        this.totalRecords = res.totalElements ?? res.totalRecords ?? this.loans.length;
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  // ── Pagination ────────────────────────────────────────────────
  nextPage(): void {
    if (this.page < this.totalPages - 1) { this.page++; this.loadLoans(); }
  }
  prevPage(): void {
    if (this.page > 0) { this.page--; this.loadLoans(); }
  }
  goToPage(p: number): void {
    if (p >= 0 && p < this.totalPages) { this.page = p; this.loadLoans(); }
  }
  onPageSizeChange(): void {
    this.page = 0;
    this.loadLoans();
  }

  // ── Filters ───────────────────────────────────────────────────
  onSearch(): void { this.page = 0; this.loadLoans(); }
  onFilterChange(): void { this.page = 0; this.loadLoans(); }

  // ── Actions ───────────────────────────────────────────────────
  openCreateModal(): void {
    this.loanForm.reset();
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
  }

  handleOverlayClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeModal();
  }

  viewLoan(loan: any): void { console.log('View', loan); }
  editLoan(loan: any): void { console.log('Edit', loan); }
  exportData(): void { console.log('Export'); }

  // ── Theme ─────────────────────────────────────────────────────
  toggleTheme(): void {
    this.isDark = !this.isDark;
    document.documentElement.classList.toggle('dark', this.isDark);
  }

  // ── Helpers ───────────────────────────────────────────────────
  trackById(_: number, loan: any): any { return loan.loanId; }
  min(a: number, b: number): number { return Math.min(a, b); }

  getAvatarColor(userId: string): string {
    const idx = (userId?.length ?? 0) % this.avatarPalette.length;
    return this.avatarPalette[idx];
  }

  getInitials(userId: string): string {
    if (!userId) return '?';
    if (/^\d+$/.test(String(userId))) return String(userId).slice(0, 2);
    return userId.split(' ')
      .map((n: string) => n[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }
}