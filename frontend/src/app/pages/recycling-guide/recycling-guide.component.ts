import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { EducationalContent } from '../../core/models/educational-content';
import { EducationalContentService } from '../../core/services/educational-content.service';

@Component({
  selector: 'app-recycling-guide',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './recycling-guide.component.html',
  styleUrl: './recycling-guide.component.scss'
})
export class RecyclingGuideComponent implements OnInit {

  private readonly contentService = inject(EducationalContentService);

  contents: EducationalContent[] = [];

  loading = false;
  errorMessage = '';

  searchTerm = '';
  selectedMaterial = 'ALL';
  expandedId: number | null = null;

  ngOnInit(): void {
    this.loadContents();
  }

  loadContents(): void {

    this.loading = true;
    this.errorMessage = '';

    this.contentService.getAll().subscribe({

      next: (response) => {
        this.contents = response.filter(content => content.active);
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudo cargar la guía de reciclaje.';
      }

    });
  }

  /** Nombres de materiales sin repetir, para los chips de filtro. */
  get materials(): string[] {
    return [...new Set(this.contents.map(content => content.material.name))];
  }

  get filteredContents(): EducationalContent[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.contents.filter(content => {

      const matchesMaterial =
        this.selectedMaterial === 'ALL' ||
        content.material.name === this.selectedMaterial;

      const matchesSearch =
        content.title.toLowerCase().includes(search) ||
        content.description.toLowerCase().includes(search);

      return matchesMaterial && matchesSearch;
    });
  }

  selectMaterial(name: string): void {
    this.selectedMaterial = name;
    this.expandedId = null;
  }

  toggle(id: number): void {
    this.expandedId = this.expandedId === id ? null : id;
  }

  getIcon(materialName: string): string {

    const name = materialName
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();

    if (name.includes('plastic')) return '🧴';
    if (name.includes('papel')) return '📄';
    if (name.includes('carton')) return '📦';
    if (name.includes('vidrio')) return '🍾';
    if (name.includes('metal')) return '🥫';

    return '♻️';
  }
}