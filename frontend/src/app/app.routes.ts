
import { Routes } from '@angular/router';

import { HomeComponent } from './pages/home/home.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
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
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
  path: 'dashboard',
  component: DashboardComponent,
  canActivate: [authGuard, roleGuard],
  data: {
    roles: ['USER', 'COMPANY']
  }
  },
  { path: 'companies', component: CompaniesComponent },
  { path: 'collection-points', component: CollectionPointsComponent },
  { path: 'collection-requests', component: CollectionRequestsComponent },
  { path: 'deliveries', component: DeliveriesComponent },
  { path: 'rewards', component: RewardsComponent },
  { path: 'profile', component: ProfileComponent },
  { path: 'recycling-guide', component: RecyclingGuideComponent },
  { path: 'history', component: HistoryComponent },
  {
  path: 'admin',
  component: AdminComponent,
  canActivate: [authGuard, roleGuard],
  data: {
    roles: ['ADMIN']
  }
  },
  { path: '**', redirectTo: '' }
];
