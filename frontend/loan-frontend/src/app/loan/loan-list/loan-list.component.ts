import { Component, HostListener, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { LoanService } from '../../services/loan-service.service';
import { AuthService } from '../../core/auth.service';
import { ConfirmModalComponent } from '../../shared/confirm-modal/confirm-modal.component';
import { Loan } from '../../models/loan';

@Component({
  selector: 'app-loan-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, ConfirmModalComponent],
  templateUrl: './loan-list.component.html',
  styleUrls: ['./loan-list.component.css']
})
export class LoanListComponent implements OnInit {
  private loanService = inject(LoanService);
  private auth = inject(AuthService);
  private router = inject(Router);
  private fb = inject(FormBuilder);

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.closeModal();
  }

  // ── Data ──────────────────────────────────────────────────────
  loans: Loan[] = [];
  totalRecords = 0;
  totalPages = 0;
  isModalOpen = false;
  isDeleteModalOpen = false;
  selectedLoan: Loan | null = null;
  loanForm!: FormGroup;
  isStatusModalOpen = false;
  statusAction: 'approve' | 'reject' | null = null;
  isProcessingStatus = false;
  errorMessage: string | null = null;

  // Create-loan retry safety: same key for retries, new key after success
  private idempotencyKey = crypto.randomUUID();

  // ── Pagination state ──────────────────────────────────────────
  page = 0;
  size = 10;

  // ── UI state ──────────────────────────────────────────────────
  isDark = false;
  isLoading = false;
  searchQuery = '';
  statusFilter = '';
  skeletonRows = [1, 2, 3, 4, 5];

  private readonly avatarPalette = [
    '#1d4ed8', '#7c3aed', '#0891b2',
    '#059669', '#b45309', '#dc2626', '#9333ea'
  ];

  // ── Auth helpers ──────────────────────────────────────────────
  get currentUserId(): number | null {
    return this.auth.currentUser()?.id ?? null;
  }

  /** Handles both "ADMIN" and "ROLE_ADMIN" */
  get isStaff(): boolean {
    const role = (this.auth.currentUser()?.role ?? '').replace('ROLE_', '');
    return role === 'ADMIN' || role === 'LOAN_OFFICER';
  }

  ngOnInit(): void {
    this.loanForm = this.fb.group({
      userId:       [this.currentUserId, [Validators.required, Validators.min(1)]],
      loanAmount:   [null, [Validators.required, Validators.min(0.01)]],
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
    const pages = new Set<number>([0, total - 1]);
    for (let i = Math.max(1, this.page - 2); i <= Math.min(total - 2, this.page + 2); i++) {
      pages.add(i);
    }
    return Array.from(pages).sort((a, b) => a - b);
  }

  /** Estimate only: the server sets the real interest rate and EMI */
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

  // ── Create ────────────────────────────────────────────────────
  submitLoan(): void {
    if (this.loanForm.invalid) {
      this.loanForm.markAllAsTouched();
      return;
    }
    this.errorMessage = null;

    this.loanService.createLoan(this.loanForm.value, this.idempotencyKey).subscribe({
      next: () => {
        this.idempotencyKey = crypto.randomUUID(); // new key only after success
        this.closeModal();
        this.loadLoans();
      },
      error: (err) => {
        this.errorMessage = err.status === 403
          ? 'You do not have permission to create loans.'
          : 'Could not create the loan. Please try again.';
        console.error(err);
      }
    });
  }

  // ── Data loading ──────────────────────────────────────────────
  loadLoans(): void {
    this.isLoading = true;
    this.errorMessage = null;

    if (this.isStaff) {
      // Staff: all loans, with optional status filter (bare Page<Loan>, no wrapper)
      this.loanService.searchLoans({
        status: this.statusFilter || null,
        page: this.page,
        size: this.size
      }).subscribe({
        next: (res) => {
          this.loans = res.content ?? [];
          this.totalPages = res.totalPages ?? 0;
          this.totalRecords = res.totalElements ?? this.loans.length;
          this.isLoading = false;
        },
        error: (err) => this.handleLoadError(err)
      });
    } else {
      const userId = this.currentUserId;
      if (!userId) { this.isLoading = false; return; }

      // Customers: only their own loans (wrapped in ApiResponse)
      this.loanService.getLoansByUser(userId, this.page, this.size).subscribe({
        next: (res) => {
          const pageData = res.data;
          this.loans = pageData?.content ?? [];
          this.totalPages = pageData?.totalPages ?? 0;
          this.totalRecords = pageData?.totalElements ?? this.loans.length;
          this.isLoading = false;
        },
        error: (err) => this.handleLoadError(err)
      });
    }
  }

  private handleLoadError(err: any): void {
    this.isLoading = false;
    this.errorMessage = err.status === 403
      ? 'You do not have permission to view these loans.'
      : 'Could not load loans. Please try again.';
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
  onPageSizeChange(): void { this.page = 0; this.loadLoans(); }

  // ── Filters ───────────────────────────────────────────────────
  onSearch(): void { this.page = 0; this.loadLoans(); }
  onFilterChange(): void { this.page = 0; this.loadLoans(); }

  // ── Actions ───────────────────────────────────────────────────
  openCreateModal(): void {
    this.loanForm.reset({ userId: this.currentUserId, loanAmount: null, tenureMonths: null });
    this.errorMessage = null;
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.isDeleteModalOpen = false;
  }

  handleOverlayClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeModal();
  }

  viewLoan(loan: Loan): void { this.router.navigate(['/view-loan', loan.loanId]); }
  editLoan(loan: Loan): void { this.router.navigate(['/edit-loan', loan.loanId]); }

  openDeleteModal(loan: Loan): void {
    this.selectedLoan = loan;
    this.isDeleteModalOpen = true;
  }

  /** Called by the confirm modal; pass no argument, it uses selectedLoan */
  deleteLoan(loan: Loan | null = this.selectedLoan): void {
    if (!loan) return;
    this.loanService.deleteLoanById(loan.loanId, loan.version).subscribe({
      next: () => {
        this.closeModal();
        this.selectedLoan = null;
        this.loadLoans();
      },
      error: (err) => {
        this.closeModal();
        // 409 = someone else changed the loan (optimistic locking)
        this.errorMessage = err.status === 409
          ? 'This loan was changed by someone else. The list has been refreshed.'
          : 'Could not delete the loan.';
        this.loadLoans();
      }
    });
  }

  exportData(): void { console.log('Export'); }

  // ── Approve / reject ──────────────────────────────────────────
  openApproveModal(loan: Loan): void {
    this.selectedLoan = loan;
    this.statusAction = 'approve';
    this.isStatusModalOpen = true;
  }

  openRejectModal(loan: Loan): void {
    this.selectedLoan = loan;
    this.statusAction = 'reject';
    this.isStatusModalOpen = true;
  }

  confirmStatusChange(): void {
    if (!this.selectedLoan || !this.statusAction) return;

    this.isProcessingStatus = true;
    const loanId = this.selectedLoan.loanId;
    const req$ = this.statusAction === 'approve'
      ? this.loanService.approveLoan(loanId)
      : this.loanService.rejectLoan(loanId);

    req$.subscribe({
      next: (res) => {
        const updated = res.data;               // unwrap ApiResponse
        const idx = this.loans.findIndex(l => l.loanId === updated.loanId);
        if (idx > -1) this.loans[idx] = updated;
        this.isProcessingStatus = false;
        this.closeStatusModal();
      },
      error: (err) => {
        this.isProcessingStatus = false;
        this.errorMessage = 'Status update failed. Please try again.';
        console.error('Status update failed', err);
      }
    });
  }

  closeStatusModal(): void {
    this.isStatusModalOpen = false;
    this.statusAction = null;
    this.selectedLoan = null;
  }

  // ── Theme ─────────────────────────────────────────────────────
  toggleTheme(): void {
    this.isDark = !this.isDark;
    document.documentElement.classList.toggle('dark', this.isDark);
  }

  // ── Helpers ───────────────────────────────────────────────────
  trackById(_: number, loan: Loan): number { return loan.loanId; }
  min(a: number, b: number): number { return Math.min(a, b); }

  getAvatarColor(userId: number | string): string {
    const idx = String(userId ?? '').length % this.avatarPalette.length;
    return this.avatarPalette[idx];
  }

  getInitials(userId: number | string): string {
    if (userId === null || userId === undefined || userId === '') return '?';
    return String(userId).slice(0, 2).toUpperCase();
  }

  get username(): string {
    return this.auth.currentUser()?.username ?? '';
  }

  logout(): void {
    this.auth.logout().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => {
        // Even if the call fails (e.g. session already expired), clear local state and leave
        this.auth.currentUser.set(null);
        this.router.navigate(['/login']);
      }
    });
  }

  goToEligibility(): void { this.router.navigate(['/eligibility']); }
}