import { Routes } from '@angular/router';
import { LoanListComponent } from './loan/loan-list/loan-list.component';
import { LoanCreateComponent } from './loan/loan-create/loan-create.component';

export const routes: Routes = [
    { path: '', component: LoanListComponent },
    { path: 'create-loan', component: LoanCreateComponent}
];
  