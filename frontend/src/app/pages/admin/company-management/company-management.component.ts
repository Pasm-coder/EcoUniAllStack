import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { CompanyService } from '../../../core/services/company.service';
import { Company } from '../../../core/models/company';

@Component({
  selector: 'app-company-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './company-management.component.html',
  styleUrl: './company-management.component.scss'
})
export class CompanyManagementComponent implements OnInit {

  private readonly companyService = inject(CompanyService);

  companies: Company[] = [];

  searchTerm = '';
  selectedStatus = 'ALL';

  loading = false;
  processing = false;

  errorMessage = '';
  successMessage = '';

  ngOnInit(): void {
    this.loadCompanies();
  }

  loadCompanies(): void {

    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      companies: this.companyService.getAll(),
      pending: this.companyService.getPending()
    }).subscribe({

      next: ({ companies, pending }) => {

        const companyMap = new Map<number, Company>();

        [...companies, ...pending].forEach(company => {
          companyMap.set(company.id, company);
        });

        this.companies = Array.from(companyMap.values());
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage =
          'No se pudieron cargar las empresas.';
      }
    });
  }

  get filteredCompanies(): Company[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.companies.filter(company => {

      const matchesSearch =
        company.businessName.toLowerCase().includes(search) ||
        company.nit.toLowerCase().includes(search);

      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        company.status === this.selectedStatus;

      return matchesSearch && matchesStatus;
    });
  }

  get pendingCount(): number {
    return this.companies.filter(
      company => company.status === 'PENDING'
    ).length;
  }

  get approvedCount(): number {
    return this.companies.filter(
      company => company.status === 'APPROVED'
    ).length;
  }

  get rejectedCount(): number {
    return this.companies.filter(
      company => company.status === 'REJECTED'
    ).length;
  }

  getStatusLabel(status: string): string {

    switch (status) {
      case 'PENDING':
        return 'Pendiente';
      case 'APPROVED':
        return 'Aprobada';
      case 'REJECTED':
        return 'Rechazada';
      default:
        return 'Desconocido';
    }
  }

  validateCompany(
    company: Company,
    status: 'APPROVED' | 'REJECTED'
  ): void {

    if (this.processing) {
      return;
    }

    const action = status === 'APPROVED'
      ? 'aprobar'
      : 'rechazar';

    if (!confirm(
      `¿Deseas ${action} a ${company.businessName}?`
    )) {
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.companyService.validate(
      company.id,
      { status }
    ).subscribe({

      next: () => {
        this.processing = false;

        this.successMessage =
          status === 'APPROVED'
            ? 'Empresa aprobada correctamente.'
            : 'Empresa rechazada correctamente.';

        this.loadCompanies();
      },

      error: () => {
        this.processing = false;
        this.errorMessage =
          'No se pudo actualizar el estado de la empresa.';
      }
    });
  }

  deactivateCompany(company: Company): void {

    if (this.processing) {
      return;
    }

    if (!confirm(
      `¿Deseas desactivar a ${company.businessName}?`
    )) {
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.companyService.deactivate(company.id).subscribe({

      next: () => {
        this.processing = false;
        this.successMessage =
          'Empresa desactivada correctamente.';

        this.loadCompanies();
      },

      error: () => {
        this.processing = false;
        this.errorMessage =
          'No se pudo desactivar la empresa.';
      }
    });
  }
}