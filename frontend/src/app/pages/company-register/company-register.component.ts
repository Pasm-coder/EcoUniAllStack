import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';

import { CompanyRequest } from '../../core/models/company';
import { Material } from '../../core/models/material';
import { CompanyService } from '../../core/services/company.service';
import { MaterialService } from '../../core/services/material.service';

// Mismas reglas que las validaciones del backend (CompanyRequest).
const PASSWORD_PATTERN = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9\s])\S+$/;
const PHONE_PATTERN = /^\+?[1-9]\d{6,14}$/;
const NIT_PATTERN = /^[0-9]+(-[0-9])?$/;
const COORDINATE_PATTERN = /^-?\d{1,3}(\.\d{1,7})?$/;

function passwordMatchValidator(
  control: AbstractControl
): ValidationErrors | null {

  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  return password === confirmPassword ? null : { passwordMismatch: true };
}

@Component({
  selector: 'app-company-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './company-register.component.html',
  styleUrl: './company-register.component.scss'
})
export class CompanyRegisterComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly companyService = inject(CompanyService);
  private readonly materialService = inject(MaterialService);
  private readonly router = inject(Router);

  materials: Material[] = [];
  loadingMaterials = false;
  materialsError = '';

  loading = false;
  registered = false;

  showPassword = false;
  showConfirmPassword = false;

  errorMessage = '';
  locationError = '';

  companyForm = this.fb.nonNullable.group({

    // Persona de contacto (será el usuario de la empresa)
    firstName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(50)]],

    password: [
      '',
      [
        Validators.required,
        Validators.minLength(8),
        Validators.maxLength(64),
        Validators.pattern(PASSWORD_PATTERN)
      ]
    ],

    confirmPassword: ['', Validators.required],

    // Empresa
    businessName: ['', [Validators.required, Validators.maxLength(150)]],
    nit: ['', [Validators.required, Validators.maxLength(25), Validators.pattern(NIT_PATTERN)]],
    address: ['', [Validators.required, Validators.maxLength(255)]],
    phone: ['', [Validators.required, Validators.pattern(PHONE_PATTERN)]],
    contactEmail: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],

    // Ubicación (null al inicio: 0,0 sería una coordenada válida pero absurda)
    latitude: [
      null as number | null,
      [Validators.required, Validators.min(-90), Validators.max(90), Validators.pattern(COORDINATE_PATTERN)]
    ],

    longitude: [
      null as number | null,
      [Validators.required, Validators.min(-180), Validators.max(180), Validators.pattern(COORDINATE_PATTERN)]
    ],

    // Materiales: un arreglo de ids. Validators.required también falla con []
    materialIds: [[] as number[], Validators.required],

    acceptTerms: [false, Validators.requiredTrue]

  }, {
    validators: passwordMatchValidator
  });

  ngOnInit(): void {
    this.loadMaterials();
  }

  loadMaterials(): void {

    this.loadingMaterials = true;
    this.materialsError = '';

    this.materialService.getAll().subscribe({

      next: (response) => {
        this.materials = response.filter(material => material.active);
        this.loadingMaterials = false;
      },

      error: () => {
        this.loadingMaterials = false;
        this.materialsError = 'No se pudieron cargar los materiales.';
      }

    });
  }

  /** ¿Mostrar el error de este campo? Solo si ya lo tocó y es inválido. */
  hasError(name: string): boolean {
    const control = this.companyForm.get(name);
    return !!control && control.touched && control.invalid;
  }

  isSelected(materialId: number): boolean {
    return this.companyForm.controls.materialIds.value.includes(materialId);
  }

  toggleMaterial(materialId: number): void {

    const control = this.companyForm.controls.materialIds;
    const current = control.value;

    control.setValue(
      current.includes(materialId)
        ? current.filter(id => id !== materialId)
        : [...current, materialId]
    );

    // Este control no es un <input>, así que nadie lo marca "tocado" solo.
    control.markAsTouched();
  }

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPassword(): void {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  useMyLocation(): void {

    this.locationError = '';

    if (typeof navigator === 'undefined' || !navigator.geolocation) {
      this.locationError = 'Tu navegador no permite obtener la ubicación.';
      return;
    }

    navigator.geolocation.getCurrentPosition(

      (position) => {
        this.companyForm.patchValue({
          latitude: Number(position.coords.latitude.toFixed(7)),
          longitude: Number(position.coords.longitude.toFixed(7))
        });
      },

      () => {
        this.locationError =
          'No pudimos obtener tu ubicación. Escribe las coordenadas a mano.';
      },

      { timeout: 10000 }
    );
  }

  onSubmit(): void {

    if (this.loading || this.registered) {
      return;
    }

    this.errorMessage = '';

    if (this.companyForm.invalid) {
      this.companyForm.markAllAsTouched();
      this.errorMessage = 'Verifica los campos del formulario.';
      return;
    }

    const form = this.companyForm.getRawValue();

    // Descarta el null: desde aquí TypeScript sabe que son números.
    if (form.latitude === null || form.longitude === null) {
      return;
    }

    const request: CompanyRequest = {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim(),
      password: form.password,
      businessName: form.businessName.trim(),
      nit: form.nit.trim(),
      address: form.address.trim(),
      latitude: form.latitude,
      longitude: form.longitude,
      phone: form.phone,
      contactEmail: form.contactEmail.trim(),
      materialIds: form.materialIds
    };

    this.loading = true;

    this.companyService.create(request).subscribe({

      next: () => {
        this.loading = false;
        this.registered = true;
        this.companyForm.reset();
      },

      error: (error) => {

        this.loading = false;

        if (error.status === 409) {
          this.errorMessage =
            error.error?.message ||
            'El correo o el NIT ya están registrados.';
        } else if (error.status === 0) {
          this.errorMessage = 'No se pudo conectar con el servidor.';
        } else {
          this.errorMessage =
            error.error?.message ||
            'No se pudo completar el registro.';
        }
      }

    });
  }

  goToLogin(): void {
    this.router.navigate(['/login']);
  }
}