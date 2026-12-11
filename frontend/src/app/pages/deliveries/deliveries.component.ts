import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  Observable,
  catchError,
  debounceTime,
  forkJoin,
  map,
  of,
  switchMap
} from 'rxjs';

import { CollectionPoint } from '../../core/models/collection-point';
import { CollectionRequest } from '../../core/models/collection-request';
import { Company } from '../../core/models/company';
import {
  Delivery,
  DeliveryItemRequest,
  DeliveryRequest,
  DeliverySummary
} from '../../core/models/delivery';
import { AuthService } from '../../core/services/auth.service';
import { CollectionPointService } from '../../core/services/collection-point.service';
import { CollectionRequestService } from '../../core/services/collection-request.service';
import { CompanyService } from '../../core/services/company.service';
import { DeliveryService } from '../../core/services/delivery.service';
import { SidebarComponent } from '../../components/sidebar/sidebar.component';

import { CommonModule } from '@angular/common';

interface MaterialOption {
  id: number;
  name: string;
}

@Component({
  selector: 'app-deliveries',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DatePipe, DecimalPipe, SidebarComponent],
  templateUrl: './deliveries.component.html',
  styleUrl: './deliveries.component.scss'
})

export class DeliveriesComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly deliveryService = inject(DeliveryService);
  private readonly requestService = inject(CollectionRequestService);
  private readonly companyService = inject(CompanyService);
  private readonly pointService = inject(CollectionPointService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  // ---------- Lista ----------

  deliveries: Delivery[] = [];
  companyNames = new Map<number, string>();
  pointNames = new Map<number, string>();

  loading = false;
  errorMessage = '';
  successMessage = '';

  expandedId: number | null = null;
  loadingDetailsId: number | null = null;
  detailsCache = new Map<number, DeliverySummary>();

  // ---------- Datos de la empresa (para la entrega directa) ----------

  companyPoints: CollectionPoint[] = [];
  companyMaterialOptions: MaterialOption[] = [];

  // ---------- Formulario ----------

  showForm = false;
  loadingForm = false;
  processing = false;
  formError = '';

  /** Si la entrega viene de una solicitud aceptada; null si es una entrega directa. */
  fromRequest: CollectionRequest | null = null;
  materialOptions: MaterialOption[] = [];

  // Vista previa de puntos
  estimatedPoints: number | null = null;
  previewing = false;
  previewError = '';

  deliveryForm = this.fb.group({

    userId: this.fb.control<number | null>(null, [
      Validators.required,
      Validators.min(1)
    ]),

    pointId: this.fb.control<number | null>(null, Validators.required),

    notes: this.fb.nonNullable.control('', Validators.maxLength(2000)),

    materials: this.fb.array([this.createRow()], Validators.required)

  });

  // ---------- Ciclo de vida ----------

  get isCompany(): boolean {
    return this.authService.getRole() === 'COMPANY';
  }

  get isUser(): boolean {
    return this.authService.getRole() === 'USER';
  }

  ngOnInit(): void {

    this.loadDeliveries();

    if (this.isCompany) {
      this.watchPreview();
      this.loadCompanyContext();
      this.applyQueryParams();
    }
  }

  loadDeliveries(): void {

    this.loading = true;
    this.errorMessage = '';

    forkJoin({

      deliveries: this.isCompany
        ? this.deliveryService.getByCompany()
        : this.deliveryService.getMine(),

      // Solo sirven para mostrar nombres: si fallan, la page sigue funcionando.
      companies: this.companyService.getAll().pipe(
        catchError(() => of([] as Company[]))
      ),

      points: this.pointService.getAll().pipe(
        catchError(() => of([] as CollectionPoint[]))
      )

    }).subscribe({

      next: ({ deliveries, companies, points }) => {

        this.deliveries = deliveries;

        this.companyNames = new Map(
          companies.map((company): [number, string] => [company.id, company.businessName])
        );

        this.pointNames = new Map(
          points.map((point): [number, string] => [point.id, point.name])
        );

        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudieron cargar las entregas.';
      }

    });
  }

  /** Puntos y materiales de la empresa: se usan en la entrega directa (sin solicitud). */
  private loadCompanyContext(): void {

    this.companyService.getMine().pipe(
      switchMap(company => forkJoin({
        points: this.pointService.getByCompany(company.id),
        materials: this.companyService.getMaterials(company.id)
      }))
    ).subscribe({

      next: ({ points, materials }) => {
        this.companyPoints = points;
        this.companyMaterialOptions = materials.map(material => ({
          id: material.id,
          name: material.name
        }));
      },

      error: (error) => {
        this.errorMessage =
          error.error?.message || 'No se pudieron cargar los datos de tu empresa.';
      }

    });
  }

  /** Llega desde /collection-requests con ?requestId=12 (botón "Registrar entrega"). */
  private applyQueryParams(): void {

    const requestId = Number(this.route.snapshot.queryParamMap.get('requestId'));

    if (!Number.isInteger(requestId) || requestId <= 0) {
      return;
    }

    // Se limpia la URL para que al recargar la page no se reabra el formulario.
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {},
      replaceUrl: true
    });

    this.startFromRequest(requestId);
  }

  // ---------- Lista: nombres y detalle ----------

  getCompanyName(companyId: number): string {
    return this.companyNames.get(companyId) ?? `Empresa ${companyId}`;
  }

  getPointName(pointId: number | null): string | null {

    if (pointId === null) {
      return null;
    }

    return this.pointNames.get(pointId) ?? `Punto ${pointId}`;
  }

  toggleDetails(delivery: Delivery): void {

    if (this.expandedId === delivery.id) {
      this.expandedId = null;
      return;
    }

    this.expandedId = delivery.id;

    if (this.detailsCache.has(delivery.id)) {
      return;
    }

    this.loadingDetailsId = delivery.id;

    this.deliveryService.getDetails(delivery.id).subscribe({

      next: (summary) => {
        this.detailsCache.set(delivery.id, summary);
        this.loadingDetailsId = null;
      },

      error: () => {
        this.loadingDetailsId = null;
        this.errorMessage = 'No se pudo cargar el detalle de la entrega.';
      }

    });
  }

  // ---------- Formulario: filas de materiales ----------

  private createRow(materialId: number | null = null, weightKg: number | null = null) {
    return this.fb.group({
      materialId: this.fb.control<number | null>(materialId, Validators.required),
      weightKg: this.fb.control<number | null>(weightKg, [
        Validators.required,
        Validators.min(0.01)
      ])
    });
  }

  get materialRows() {
    return this.deliveryForm.controls.materials.controls;
  }

  get canAddMaterial(): boolean {
    return this.materialOptions.length > 0
      && this.materialRows.length < this.materialOptions.length;
  }

  /** Materiales que aún se pueden elegir en una fila (sin repetir los de otras filas). */
  optionsFor(index: number): MaterialOption[] {

    const taken = this.materialRows
      .filter((_, i) => i !== index)
      .map(row => row.controls.materialId.value);

    return this.materialOptions.filter(option => !taken.includes(option.id));
  }

  addMaterial(): void {
    if (this.canAddMaterial) {
      this.deliveryForm.controls.materials.push(this.createRow());
    }
  }

  removeMaterial(index: number): void {
    if (this.materialRows.length > 1) {
      this.deliveryForm.controls.materials.removeAt(index);
    }
  }

  private setRows(rows: ReturnType<typeof this.createRow>[]): void {
    const array = this.deliveryForm.controls.materials;
    array.clear();
    rows.forEach(row => array.push(row));
  }

  // ---------- Formulario: abrir y cerrar ----------

  /** Entrega directa: la empresa elige el ciudadano, un punto y los materiales. */
  openManualForm(): void {

    this.resetForm();

    this.fromRequest = null;
    this.materialOptions = this.companyMaterialOptions;
    this.showForm = true;
  }

  /** Entrega de una solicitud aceptada: ciudadano, punto y materiales vienen de ella. */
  private startFromRequest(requestId: number): void {

    this.resetForm();

    this.showForm = true;
    this.loadingForm = true;

    forkJoin({
      request: this.requestService.getById(requestId),
      materials: this.requestService.getMaterials(requestId)
    }).subscribe({

      next: ({ request, materials }) => {

        this.loadingForm = false;

        if (request.status !== 'ACCEPTED') {
          this.showForm = false;
          this.errorMessage =
            'La solicitud debe estar aceptada para registrar su entrega.';
          return;
        }

        this.fromRequest = request;

        this.materialOptions = materials.map(material => ({
          id: material.materialId,
          name: material.materialName
        }));

        const controls = this.deliveryForm.controls;

        // Un control deshabilitado no se edita ni se valida, pero getRawValue() sí lo incluye.
        controls.userId.setValue(request.userId);
        controls.userId.disable({ emitEvent: false });

        controls.pointId.clearValidators();
        controls.pointId.setValue(request.pointId);
        controls.pointId.disable({ emitEvent: false });

        // Cada fila arranca con el peso estimado por el ciudadano.
        this.setRows(
          materials.map(material =>
            this.createRow(material.materialId, material.estimatedQuantity)
          )
        );
      },

      error: (error) => {
        this.loadingForm = false;
        this.showForm = false;
        this.errorMessage =
          error.error?.message || 'No se pudo cargar la solicitud.';
      }

    });
  }

  private resetForm(): void {

    const controls = this.deliveryForm.controls;

    controls.userId.enable({ emitEvent: false });
    controls.pointId.enable({ emitEvent: false });
    controls.pointId.setValidators(Validators.required);

    this.deliveryForm.reset({ userId: null, pointId: null, notes: '' });
    this.setRows([this.createRow()]);

    this.estimatedPoints = null;
    this.previewError = '';
    this.formError = '';
    this.successMessage = '';
    this.errorMessage = '';
  }

  closeForm(): void {
    this.showForm = false;
    this.fromRequest = null;
    this.estimatedPoints = null;
  }

  // ---------- Vista previa de puntos ----------

  /**
   * Cada vez que cambia el formulario, espera 400 ms y pregunta al servidor
   * cuántos puntos recibiría el ciudadano. switchMap descarta la consulta anterior
   * si el usuario sigue escribiendo.
   */
  private watchPreview(): void {

    this.deliveryForm.valueChanges.pipe(

      debounceTime(400),

      switchMap((): Observable<number | null> => {

        this.previewError = '';

        const request = this.buildRequest();

        if (!request) {
          return of(null);
        }

        this.previewing = true;

        return this.deliveryService.preview(request).pipe(
          map(response => response.estimatedPoints),
          catchError(error => {
            this.previewError =
              error.error?.message || 'No se pudo calcular los puntos.';
            return of(null);
          })
        );
      }),

      takeUntilDestroyed(this.destroyRef)

    ).subscribe(points => {
      this.estimatedPoints = points;
      this.previewing = false;
    });
  }

  /** Arma la petición a partir del formulario; devuelve null si aún está incompleto. */
  private buildRequest(): DeliveryRequest | null {

    if (!this.showForm || this.loadingForm || this.deliveryForm.invalid) {
      return null;
    }

    const value = this.deliveryForm.getRawValue();

    if (value.userId === null) {
      return null;
    }

    // Descarta los null de cada fila: desde aquí TypeScript sabe que son números.
    const materials: DeliveryItemRequest[] = [];

    for (const row of value.materials) {
      if (row.materialId !== null && row.weightKg !== null) {
        materials.push({ materialId: row.materialId, weightKg: row.weightKg });
      }
    }

    if (materials.length === 0) {
      return null;
    }

    return {
      userId: value.userId,
      requestId: this.fromRequest?.id,
      // Con solicitud, el backend toma el punto de ella: enviar otro causaría un error.
      pointId: this.fromRequest ? undefined : (value.pointId ?? undefined),
      notes: value.notes.trim() || undefined,
      materials
    };
  }

  // ---------- Registrar ----------

  submitDelivery(): void {

    if (this.processing) {
      return;
    }

    if (this.deliveryForm.invalid) {
      this.deliveryForm.markAllAsTouched();
      return;
    }

    const request = this.buildRequest();

    if (!request) {
      return;
    }

    const points = this.estimatedPoints !== null
      ? `${this.estimatedPoints} puntos`
      : 'los puntos correspondientes';

    // La entrega no se puede deshacer: se suman puntos y se completa la solicitud.
    if (!confirm(`Se registrará la entrega y el ciudadano #${request.userId} recibirá ${points}. ¿Confirmas?`)) {
      return;
    }

    this.processing = true;
    this.formError = '';

    this.deliveryService.create(request).subscribe({

      next: (created) => {
        this.processing = false;
        this.successMessage = this.fromRequest
          ? 'Entrega registrada y solicitud completada.'
          : 'Entrega registrada correctamente.';

        this.closeForm();

        // Se agrega al inicio sin volver a pedir toda la lista.
        this.deliveries = [created, ...this.deliveries];
      },

      error: (error) => {
        this.processing = false;
        this.formError =
          error.error?.message || 'No se pudo registrar la entrega.';
      }

    });
  }
}