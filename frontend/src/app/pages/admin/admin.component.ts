import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import {
  CompanyManagementComponent
} from './company-management/company-management.component';
import {
  MaterialManagementComponent
} from './material-management/material-management.component';
import {
  RewardManagementComponent
} from './reward-management/reward-management.component';
import {
  EducationalContentManagementComponent
} from './educational-content-management/educational-content-management.component';
import {
  UserManagementComponent
} from './user-management/user-management.component';
import {
  AdminDashboardComponent
} from './admin-dashboard/admin-dashboard.component';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, RouterLink, CompanyManagementComponent, MaterialManagementComponent, RewardManagementComponent, EducationalContentManagementComponent, UserManagementComponent, AdminDashboardComponent],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  session = this.authService.getSession();

  activeSection = 'dashboard';
  sidebarOpen = false;

  menuItems = [
    { id: 'dashboard', label: 'Panel principal', icon: '📊' },
    { id: 'users', label: 'Usuarios', icon: '👥' },
    { id: 'companies', label: 'Empresas recicladoras', icon: '🏢' },
    { id: 'materials', label: 'Materiales', icon: '♻️' },
    { id: 'rewards', label: 'Recompensas', icon: '🎁' },
    { id: 'education', label: 'Contenido educativo', icon: '📚' }
  ];

  stats = [
    { label: 'Usuarios registrados', value: '—', icon: '👥' },
    { label: 'Empresas recicladoras', value: '—', icon: '🏢' },
    { label: 'Tipos de materiales', value: '—', icon: '♻️' },
    { label: 'Recompensas', value: '—', icon: '🎁' }
  ];

  selectSection(section: string): void {
    this.activeSection = section;
    this.sidebarOpen = false;
  }

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}