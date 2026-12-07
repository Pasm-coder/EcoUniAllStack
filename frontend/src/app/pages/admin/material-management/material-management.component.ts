import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  Material,
  MaterialRequest
} from '../../../core/models/material';

import {
  MaterialService
} from '../../../core/services/material.service';

@Component({
  selector: 'app-material-management',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule
  ],
  templateUrl: './material-management.component.html',
  styleUrl: './material-management.component.scss'
})
export class MaterialManagementComponent implements OnInit {

  private readonly materialService = inject(MaterialService);
  private readonly fb = inject(FormBuilder);

  materials: Material[] = [];

  searchTerm = '';
  loading = false;
  processing = false;
  showForm = false;

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';

  materialForm = this.fb.nonNullable.group({

    name: ['', Validators.required],

    description: ['', Validators.required],

    pointsPerKg: [
      0,
      [Validators.required, Validators.min(0)]
    ]

  });

  ngOnInit(): void {
    this.loadMaterials();
  }

  loadMaterials(): void {

    this.loading = true;
    this.errorMessage = '';

    this.materialService.getAll().subscribe({

      next: (response) => {
        this.materials = response;
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage =
          'No se pudieron cargar los materiales.';
      }

    });
  }

  get filteredMaterials(): Material[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.materials.filter(material =>
      material.name.toLowerCase().includes(search) ||
      material.description.toLowerCase().includes(search)
    );
  }

  get activeCount(): number {

    return this.materials.filter(
      material => material.active
    ).length;
  }

  get inactiveCount(): number {

    return this.materials.filter(
      material => !material.active
    ).length;
  }

  openCreateForm(): void {

    this.editingId = null;
    this.errorMessage = '';
    this.successMessage = '';

    this.materialForm.reset({
      name: '',
      description: '',
      pointsPerKg: 0
    });

    this.showForm = true;
  }

  openEditForm(material: Material): void {

    this.editingId = material.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.materialForm.setValue({
      name: material.name,
      description: material.description,
      pointsPerKg: material.pointsPerKg
    });

    this.showForm = true;
  }

  closeForm(): void {

    this.showForm = false;
    this.editingId = null;
    this.materialForm.reset();
  }

  saveMaterial(): void {

    if (this.processing) {
      return;
    }

    if (this.materialForm.invalid) {
      this.materialForm.markAllAsTouched();
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    const material: MaterialRequest =
      this.materialForm.getRawValue();

    const isEditing = this.editingId !== null;

    const request = this.editingId !== null
      ? this.materialService.update(
          this.editingId,
          material
        )
      : this.materialService.create(material);

    request.subscribe({

      next: () => {

        this.processing = false;

        this.successMessage = isEditing
          ? 'Material actualizado correctamente.'
          : 'Material creado correctamente.';

        this.closeForm();
        this.loadMaterials();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo guardar el material.';
      }

    });
  }

  deactivateMaterial(material: Material): void {

    if (this.processing) {
      return;
    }

    if (!confirm(
      `¿Deseas desactivar el material ${material.name}?`
    )) {
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.materialService.deactivate(material.id).subscribe({

      next: () => {

        this.processing = false;

        this.successMessage =
          'Material desactivado correctamente.';

        this.loadMaterials();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo desactivar el material.';
      }

    });
  }
}