import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Company } from '../../core/models/company';
import { Material } from '../../core/models/material';
import { CompanyService } from '../../core/services/company.service';
import { MaterialService } from '../../core/services/material.service';

@Component({
  selector: 'app-companies',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './companies.component.html',
  styleUrl: './companies.component.scss'
})
export class CompaniesComponent implements OnInit {

  private readonly companyService = inject(CompanyService);
  private readonly materialService = inject(MaterialService);

  companies: Company[] = [];
  materials: Material[] = [];

  loading = false;
  errorMessage = '';

  searchTerm = '';
  selectedMaterialId: number | null = null;

  ngOnInit(): void {
    this.loadMaterials();
    this.loadCompanies();
  }

  loadMaterials(): void {

    this.materialService.getAll().subscribe({

      next: (response) => {
        this.materials = response.filter(material => material.active);
      },

      // Si falla, la página sigue funcionando sin los chips de filtro.
      error: () => {
        this.materials = [];
      }

    });
  }

  loadCompanies(): void {

    this.loading = true;
    this.errorMessage = '';

    const request = this.selectedMaterialId === null
      ? this.companyService.getAll()
      : this.companyService.getByMaterial(this.selectedMaterialId);

    request.subscribe({

      next: (response) => {
        this.companies = response.filter(
          company => company.active && company.status === 'APPROVED'
        );
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudieron cargar las empresas.';
      }

    });
  }

  selectMaterial(id: number | null): void {

    if (this.selectedMaterialId === id) {
      return;
    }

    this.selectedMaterialId = id;
    this.loadCompanies();
  }

  get filteredCompanies(): Company[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.companies.filter(company =>
      company.businessName.toLowerCase().includes(search) ||
      (company.address ?? '').toLowerCase().includes(search)
    );
  }

  getInitials(name: string): string {
    return name
      .split(' ')
      .filter(word => word.length > 0)
      .slice(0, 2)
      .map(word => word[0].toUpperCase())
      .join('');
  }

  getMapUrl(company: Company): string {
    return `https://www.google.com/maps?q=${company.latitude},${company.longitude}`;
  }
}