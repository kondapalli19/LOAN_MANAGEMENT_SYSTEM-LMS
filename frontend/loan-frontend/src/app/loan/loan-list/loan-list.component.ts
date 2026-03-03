import { Component, OnInit } from '@angular/core';
import { LoanService } from '../../services/loan-service.service';
import { Loan } from '../../models/loan';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-loan-list',
  templateUrl: './loan-list.component.html',
  standalone: true,
  imports: [CommonModule]
})
export class LoanListComponent implements OnInit {

  loans: Loan[] = [];
  userId = 1;

  constructor(private loanService: LoanService) {}

  ngOnInit(): void {
    this.loadLoans();
  }

  loadLoans() {
    this.loanService.getLoansByUser(1, 0, 10)
      .subscribe(res => {
        this.loans = res.content;
        console.log('Loans:', this.loans);
      });
  }
}