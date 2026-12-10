import { Routes } from '@angular/router';

import { HomeComponent } from './pages/home/home.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { CompanyRegisterComponent } from './pages/company-register/company-register.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { CompaniesComponent } from './pages/companies/companies.component';
import { CollectionPointsComponent } from './pages/collection-points/collection-points.component';
import { CollectionRequestsComponent } from './pages/collection-requests/collection-requests.component';
import { DeliveriesComponent } from './pages/deliveries/deliveries.component';
import { RewardsComponent } from './pages/rewards/rewards.component';
import { ProfileComponent } from './pages/profile/profile.component';
import { RecyclingGuideComponent } from './pages/recycling-guide/recycling-guide.component';
import { HistoryComponent } from './pages/history/history.component';
import { AdminComponent } from './pages/admin/admin.component';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  // Públicas
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'company-register', component: CompanyRegisterComponent },
  { path: 'companies', component: CompaniesComponent },
  { path: 'collection-points', component: CollectionPointsComponent },
  { path: 'recycling-guide', component: RecyclingGuideComponent },
  { path: 'rewards', component: RewardsComponent },

  // Pendientes de crear
  // { path: 'forgot-password', component: ForgotPasswordComponent },
  // { path: 'reset-password', component: ResetPasswordComponent },

  // Autenticadas (cualquier rol)
  { path: 'profile', component: ProfileComponent, canActivate: [authGuard] },

  // USER y COMPANY
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['USER', 'COMPANY'] }
  },
  {
    path: 'collection-requests',
    component: CollectionRequestsComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['USER', 'COMPANY'] }
  },

  // Solo USER
  {
    path: 'history',
    component: HistoryComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['USER'] }
  },

  // Solo COMPANY
  {
    path: 'deliveries',
    component: DeliveriesComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['COMPANY'] }
  },

  // Solo ADMIN
  {
    path: 'admin',
    component: AdminComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN'] }
    // children: ver nota abajo
  },

  { path: '**', redirectTo: '' }
];