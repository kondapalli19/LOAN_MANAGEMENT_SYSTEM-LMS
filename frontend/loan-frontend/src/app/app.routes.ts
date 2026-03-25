import { Routes } from '@angular/router';
import { LoanListComponent } from './loan/loan-list/loan-list.component';
import { LoanCreateComponent } from './loan/loan-create/loan-create.component';
import { LoanUpdateComponent } from './loan/loan-update/loan-update.component';

export const routes: Routes = [
    { path: '', component: LoanListComponent },
    { path: 'create-loan', component: LoanCreateComponent},
    { path: 'update-loan', component: LoanUpdateComponent}
];
  