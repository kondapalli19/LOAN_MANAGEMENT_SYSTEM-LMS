import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { LoanListComponent } from './loan/loan-list/loan-list.component';
import { ViewLoanComponent } from './loan/view-loan/view-loan.component';
import { EditLoanComponent } from './loan/edit-loan/edit-loan.component';
import { authGuard } from './core/auth.guard';
import { EligibilityComponent } from './loan/eligibility/eligibility.component';
import { RegisterComponent } from './auth/register/register/register.component';

export const routes: Routes = [
    // Public routes
    { path: 'login', component: LoginComponent },
    // { path: 'register', component: RegisterComponent },  // uncomment once the register page exists

    // Protected routes
    { path: '', component: LoanListComponent, canActivate: [authGuard] },
    { path: 'view-loan/:id', component: ViewLoanComponent, canActivate: [authGuard] },
    { path: 'edit-loan/:id', component: EditLoanComponent, canActivate: [authGuard] },
    { path: 'eligibility', component: EligibilityComponent, canActivate: [authGuard] },
    { path: 'register', component: RegisterComponent },

    // Fallback
    { path: '**', redirectTo: '' }
];