import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { forkJoin } from 'rxjs';

import {
  EducationalContent,
  EducationalContentRequest
} from '../../../core/models/educational-content';

import {
  Material
} from '../../../core/models/material';

import {
  EducationalContentService
} from '../../../core/services/educational-content.service';

import {
  MaterialService
} from '../../../core/services/material.service';

@Component({
  selector: 'app-educational-content-management',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule
  ],
  templateUrl: './educational-content-management.component.html',
  styleUrl: './educational-content-management.component.scss'
})
export class EducationalContentManagementComponent
  implements OnInit {

  private readonly contentService =
    inject(EducationalContentService);

  private readonly materialService =
    inject(MaterialService);

  private readonly fb = inject(FormBuilder);

  contents: EducationalContent[] = [];
  materials: Material[] = [];

  searchTerm = '';
  selectedMaterial = 0;

  loading = false;
  processing = false;
  showForm = false;

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';

  contentForm = this.fb.nonNullable.group({

    materialId: [
      0,
      [Validators.required, Validators.min(1)]
    ],

    title: ['', Validators.required],

    description: ['', Validators.required],

    instructions: ['', Validators.required],

    environmentalImpact: ['', Validators.required]

  });

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {

    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      contents: this.contentService.getAll(),
      materials: this.materialService.getAll()
    }).subscribe({

      next: (response) => {

        this.contents = response.contents;

        this.materials = response.materials.filter(
          material => material.active
        );

        this.loading = false;
      },

      error: () => {

        this.loading = false;

        this.errorMessage =
          'No se pudo cargar el contenido educativo.';
      }

    });
  }

  get filteredContents(): EducationalContent[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.contents.filter(content => {

      const matchesSearch =
        content.title.toLowerCase().includes(search) ||
        content.description.toLowerCase().includes(search) ||
        content.material.name.toLowerCase().includes(search);

      const matchesMaterial =
        this.selectedMaterial === 0 ||
        content.material.id === this.selectedMaterial;

      return matchesSearch && matchesMaterial;
    });
  }

  get activeCount(): number {

    return this.contents.filter(
      content => content.active
    ).length;
  }

  get coveredMaterialsCount(): number {

    return new Set(
      this.contents
        .filter(content => content.active)
        .map(content => content.material.id)
    ).size;
  }

  openCreateForm(): void {

    this.editingId = null;
    this.errorMessage = '';
    this.successMessage = '';

    this.contentForm.reset({
      materialId: 0,
      title: '',
      description: '',
      instructions: '',
      environmentalImpact: ''
    });

    this.showForm = true;
  }

  openEditForm(content: EducationalContent): void {

    this.editingId = content.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.contentForm.setValue({
      materialId: content.material.id,
      title: content.title,
      description: content.description,
      instructions: content.instructions,
      environmentalImpact: content.environmentalImpact
    });

    this.showForm = true;
  }

  closeForm(): void {

    this.showForm = false;
    this.editingId = null;
    this.contentForm.reset();
  }

  saveContent(): void {

    if (this.processing) {
      return;
    }

    if (this.contentForm.invalid) {
      this.contentForm.markAllAsTouched();
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    const content: EducationalContentRequest =
      this.contentForm.getRawValue();

    const isEditing = this.editingId !== null;

    const request = this.editingId !== null
      ? this.contentService.update(
          this.editingId,
          content
        )
      : this.contentService.create(content);

    request.subscribe({

      next: () => {

        this.processing = false;

        this.successMessage = isEditing
          ? 'Publicación actualizada correctamente.'
          : 'Publicación creada correctamente.';

        this.closeForm();
        this.loadData();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo guardar la publicación.';
      }

    });
  }

  deactivateContent(content: EducationalContent): void {

    if (this.processing) {
      return;
    }

    if (!confirm(
      `¿Deseas desactivar la publicación "${content.title}"?`
    )) {
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.contentService.deactivate(content.id).subscribe({

      next: () => {

        this.processing = false;

        this.successMessage =
          'Publicación desactivada correctamente.';

        this.loadData();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo desactivar la publicación.';
      }

    });
  }
}