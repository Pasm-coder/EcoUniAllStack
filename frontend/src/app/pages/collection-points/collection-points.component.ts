import { Component, OnInit, inject } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, forkJoin, of, switchMap } from 'rxjs';

import {
  CollectionPoint,
  CollectionPointRequest
} from '../../core/models/collection-point';
import { Company } from '../../core/models/company';
import { AuthService } from '../../core/services/auth.service';
import { CollectionPointService } from '../../core/services/collection-point.service';
import { CompanyService } from '../../core/services/company.service';

/** Hasta 3 enteros y 7 decimales, igual que @Digits del backend. */
const COORDINATE_PATTERN = /^-?\d{1,3}(\.\d{1,7})?$/;

@Component({
  selector: 'app-collection-points',
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule, RouterLink, DecimalPipe],
  templateUrl: './collection-points.component.html',
  styleUrl: './collection-points.component.scss'
})
export class CollectionPointsComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly pointService = inject(CollectionPointService);
  private readonly companyService = inject(CompanyService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  // Lista pública

  points: CollectionPoint[] = [];
  distances = new Map<number, number>();
  companyNames = new Map<number, string>();

  loading = false;
  locating = false;
  nearbyMode = false;
  errorMessage = '';

  searchTerm = '';
  selectedCompanyId: number | null = null;
  radiusKm = 10;

  readonly radiusOptions = [2, 5, 10, 25, 50];

  // Gestión de puntos (solo COMPANY)

  myPoints: CollectionPoint[] = [];
  showForm = false;
  processing = false;
  editingId: number | null = null;
  manageError = '';
  successMessage = '';

  pointForm = this.fb.nonNullable.group({

    name: ['', [Validators.required, Validators.maxLength(150)]],

    address: ['', [Validators.required, Validators.maxLength(255)]],

    latitude: [
      null as number | null,
      [
        Validators.required,
        Validators.min(-90),
        Validators.max(90),
        Validators.pattern(COORDINATE_PATTERN)
      ]
    ],

    longitude: [
      null as number | null,
      [
        Validators.required,
        Validators.min(-180),
        Validators.max(180),
        Validators.pattern(COORDINATE_PATTERN)
      ]
    ],

    openingHours: ['', [Validators.required, Validators.maxLength(150)]]

  });

  get isCompany(): boolean {
    return this.authService.getRole() === 'COMPANY';
  }

  get isUser(): boolean {
    return this.authService.getRole() === 'USER';
  }

  ngOnInit(): void {

    // /collection-points?companyId=3 (viene del botón "Ver puntos" de empresas)
    const companyId = Number(this.route.snapshot.queryParamMap.get('companyId'));

    this.selectedCompanyId =
      Number.isInteger(companyId) && companyId > 0 ? companyId : null;

    this.loadPoints();

    if (this.isCompany) {
      this.loadMyPoints();
    }
  }

  // ---------- Lista pública ----------

  loadPoints(): void {

    this.loading = true;
    this.errorMessage = '';
    this.nearbyMode = false;
    this.distances = new Map();

    forkJoin({
      points: this.pointService.getAll(),

      // Si falla la lista de empresas, los puntos se muestran igual.
      companies: this.companyService.getAll().pipe(
        catchError(() => of([] as Company[]))
      )
    }).subscribe({

      next: ({ points, companies }) => {
        this.points = points;
        this.companyNames = new Map(
          companies.map((company): [number, string] => [
            company.id,
            company.businessName
          ])
        );
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudieron cargar los puntos de reciclaje.';
      }

    });
  }

  findNearby(): void {

    this.errorMessage = '';
    this.locating = true;

    this.getPosition()
      .then(position => {
        this.searchNearby(
          position.coords.latitude,
          position.coords.longitude
        );
      })
      .catch(() => {
        this.locating = false;
        this.errorMessage =
          'No pudimos obtener tu ubicación. Revisa el permiso del navegador.';
      });
  }

  private searchNearby(latitude: number, longitude: number): void {

    this.pointService
      .getNearby(latitude, longitude, this.radiusKm)
      .subscribe({

        next: (response) => {
          this.points = response.map(point => ({ ...point, active: true }));

          this.distances = new Map(
            response.map((point): [number, number] => [
              point.id,
              point.distanceKm
            ])
          );

          this.nearbyMode = true;
          this.locating = false;
        },

        error: (error) => {
          this.locating = false;
          this.errorMessage =
            error.error?.message ||
            'No se pudieron buscar los puntos cercanos.';
        }

      });
  }

  /** Convierte el callback de geolocalización en una Promise. */
  private getPosition(): Promise<GeolocationPosition> {

    return new Promise((resolve, reject) => {

      if (typeof navigator === 'undefined' || !navigator.geolocation) {
        reject(new Error('Geolocalización no disponible'));
        return;
      }

      navigator.geolocation.getCurrentPosition(resolve, reject, {
        timeout: 10000
      });
    });
  }

  get filteredPoints(): CollectionPoint[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.points.filter(point => {

      const matchesCompany =
        this.selectedCompanyId === null ||
        point.companyId === this.selectedCompanyId;

      const matchesSearch =
        point.name.toLowerCase().includes(search) ||
        point.address.toLowerCase().includes(search) ||
        this.getCompanyName(point.companyId).toLowerCase().includes(search);

      return matchesCompany && matchesSearch;
    });
  }

  /** Empresas que tienen al menos un punto, para el selector. */
  get companyOptions(): { id: number; name: string }[] {

    const ids = [...new Set(this.points.map(point => point.companyId))];

    return ids
      .map(id => ({ id, name: this.getCompanyName(id) }))
      .sort((a, b) => a.name.localeCompare(b.name));
  }

  getCompanyName(companyId: number): string {
    return this.companyNames.get(companyId) ?? `Empresa ${companyId}`;
  }

  getDirectionsUrl(point: CollectionPoint): string {
    return `https://www.google.com/maps/dir/?api=1&destination=${point.latitude},${point.longitude}`;
  }

  // ---------- Gestión (COMPANY) ----------

  loadMyPoints(): void {

    this.manageError = '';

    this.companyService.getMine().pipe(
      switchMap(company => this.pointService.getByCompany(company.id))
    ).subscribe({

      next: (points) => {
        this.myPoints = points;
      },

      error: (error) => {
        this.manageError =
          error.error?.message || 'No se pudieron cargar tus puntos.';
      }

    });
  }

  openCreateForm(): void {
    this.editingId = null;
    this.manageError = '';
    this.successMessage = '';
    this.pointForm.reset();
    this.showForm = true;
  }

  openEditForm(point: CollectionPoint): void {

    this.editingId = point.id;
    this.manageError = '';
    this.successMessage = '';

    this.pointForm.setValue({
      name: point.name,
      address: point.address,
      latitude: point.latitude,
      longitude: point.longitude,
      openingHours: point.openingHours
    });

    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.editingId = null;
    this.pointForm.reset();
  }

  /** Rellena latitud y longitud con la ubicación actual. */
  useMyLocation(): void {

    this.getPosition()
      .then(position => {
        this.pointForm.patchValue({
          latitude: Number(position.coords.latitude.toFixed(7)),
          longitude: Number(position.coords.longitude.toFixed(7))
        });
      })
      .catch(() => {
        this.manageError = 'No pudimos obtener tu ubicación.';
      });
  }

  savePoint(): void {

    if (this.processing) {
      return;
    }

    if (this.pointForm.invalid) {
      this.pointForm.markAllAsTouched();
      return;
    }

    const { name, address, latitude, longitude, openingHours } =
      this.pointForm.getRawValue();

    // Descarta el null: a partir de aquí TypeScript sabe que son números.
    if (latitude === null || longitude === null) {
      return;
    }

    const point: CollectionPointRequest = {
      name,
      address,
      latitude,
      longitude,
      openingHours
    };

    const isEditing = this.editingId !== null;

    const request = this.editingId !== null
      ? this.pointService.update(this.editingId, point)
      : this.pointService.create(point);

    this.processing = true;
    this.manageError = '';
    this.successMessage = '';

    request.subscribe({

      next: () => {
        this.processing = false;
        this.successMessage = isEditing
          ? 'Punto actualizado correctamente.'
          : 'Punto creado correctamente.';

        this.closeForm();
        this.loadMyPoints();
        this.loadPoints();
      },

      error: (error) => {
        this.processing = false;
        this.manageError =
          error.error?.message || 'No se pudo guardar el punto.';
      }

    });
  }

  deactivatePoint(point: CollectionPoint): void {

    if (this.processing) {
      return;
    }

    if (!confirm(`¿Deseas desactivar el punto ${point.name}?`)) {
      return;
    }

    this.processing = true;
    this.manageError = '';
    this.successMessage = '';

    this.pointService.deactivate(point.id).subscribe({

      next: () => {
        this.processing = false;
        this.successMessage = 'Punto desactivado correctamente.';
        this.loadMyPoints();
        this.loadPoints();
      },

      error: (error) => {
        this.processing = false;
        this.manageError =
          error.error?.message || 'No se pudo desactivar el punto.';
      }

    });
  }
}