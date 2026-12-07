import {
  Component,
  OnInit,
  EventEmitter,
  Output,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';

import {
  AdminDashboard
} from '../../../core/models/admin-dashboard';

import {
  AdminDashboardService
} from '../../../core/services/admin-dashboard.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.scss'
})
export class AdminDashboardComponent implements OnInit {

  private readonly dashboardService =
    inject(AdminDashboardService);

  @Output() sectionChange = new EventEmitter<string>();

  statistics: AdminDashboard | null = null;

  loading = false;

  errorMessage = '';

  ngOnInit(): void {
    this.loadStatistics();
  }

  loadStatistics(): void {

    this.loading = true;
    this.errorMessage = '';

    this.dashboardService.getStatistics().subscribe({

      next: (statistics) => {

        this.statistics = statistics;
        this.loading = false;

      },

      error: (error) => {

        this.loading = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudieron cargar los indicadores.';

      }

    });
  }

  get cards() {

    const data = this.statistics;

    return [

      {
        title: 'Usuarios registrados',
        value: data?.totalUsers ?? '—',
        icon: '👥',
        section: 'users'
      },

      {
        title: 'Empresas aprobadas',
        value: data?.approvedCompanies ?? '—',
        icon: '🏢',
        section: 'companies'
      },

      {
        title: 'Materiales aprovechables',
        value: data?.activeMaterials ?? '—',
        icon: '♻️',
        section: 'materials'
      },

      {
        title: 'Recompensas activas',
        value: data?.activeRewards ?? '—',
        icon: '🎁',
        section: 'rewards'
      },

      {
        title: 'Contenido educativo',
        value: data?.activeEducationalContents ?? '—',
        icon: '📚',
        section: 'education'
      },

      {
        title: 'Empresas pendientes',
        value: data?.pendingCompanies ?? '—',
        icon: '⏳',
        section: 'companies'
      }

    ];
  }

  get userDistribution() {

    return [

      {
        label: 'Ciudadanos',
        value: this.statistics?.citizens ?? 0,
        color: '#B9DC9C'
      },

      {
        label: 'Empresas',
        value: this.statistics?.companyUsers ?? 0,
        color: '#438A5E'
      },

      {
        label: 'Administradores',
        value: this.statistics?.administrators ?? 0,
        color: '#163D2D'
      }

    ];
  }

  getPercentage(value: number): number {

    const total = this.statistics?.totalUsers ?? 0;

    return total > 0
      ? Math.round((value / total) * 100)
      : 0;
  }

  navigateTo(section: string): void {

    this.sectionChange.emit(section);

  }
}