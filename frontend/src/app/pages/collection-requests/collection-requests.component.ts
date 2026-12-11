import { Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, forkJoin, of } from 'rxjs';

import { CollectionPoint } from '../../core/models/collection-point';
import {
  CollectionRequest,
  RequestMaterialDetail,
  RequestMaterialItem,
  RequestStatus,
  RequestStatusUpdate
} from '../../core/models/collection-request';
import { Company } from '../../core/models/company';
import { Material } from '../../core/models/material';
import { AuthService } from '../../core/services/auth.service';
import { CollectionPointService } from '../../core/services/collection-point.service';
import { CollectionRequestService } from '../../core/services/collection-request.service';
import { CompanyService } from '../../core/services/company.service';
import { SidebarComponent } from '../../components/sidebar/sidebar.component';

type StatusFilter = 'ALL' | RequestStatus;
type ActionType = 'accept' | 'reject' | 'cancel';

@Component({
  selector: 'app-collection-requests',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DatePipe, DecimalPipe, SidebarComponent],
  templateUrl: './collection-requests.component.html',
  styleUrl: './collection-requests.component.scss'
})
export class CollectionRequestsComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly requestService = inject(CollectionRequestService);
  private readonly companyService = inject(CompanyService);
  private readonly pointService = inject(CollectionPointService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  // ---------- Datos ----------

  requests: CollectionRequest[] = [];
  companies: Company[] = [];
  companyNames = new Map<number, string>();
  pointNames = new Map<number, string>();

  loading = false;
  processing = false;
  errorMessage = '';
  successMessage = '';

  statusFilter: StatusFilter = 'ALL';
  private firstLoad = true;

  readonly filters: { value: StatusFilter; label: string }[] = [
    { value: 'ALL', label: 'Todas' },
    { value: 'PENDING', label: 'Pendientes' },
    { value: 'ACCEPTED', label: 'Aceptadas' },
    { value: 'COMPLETED', label: 'Completadas' },
    { value: 'REJECTED', label: 'Rechazadas' },
    { value: 'CANCELLED', label: 'Canceladas' }
  ];

  private readonly statusLabels: Record<RequestStatus, string> = {
    PENDING: 'Pendiente',
    ACCEPTED: 'Aceptada',
    REJECTED: 'Rechazada',
    COMPLETED: 'Completada',
    CANCELLED: 'Cancelada'
  };

  // ---------- Detalle (materiales de cada solicitud) ----------

  expandedId: number | null = null;
  loadingMaterialsId: number | null = null;
  materialsCache = new Map<number, RequestMaterialDetail[]>();

  // ---------- Formulario de creación (USER) ----------

  showForm = false;
  formError = '';
  companyMaterials: Material[] = [];
  companyPoints: CollectionPoint[] = [];

  /** Punto que viene en la URL; se selecciona cuando terminan de cargar los puntos. */
  private pendingPointId: number | null = null;

  requestForm = this.fb.group({

    companyId: this.fb.control<number | null>(null, Validators.required),

    pointId: this.fb.control<number | null>(null),

    address: this.fb.nonNullable.control('', [
      Validators.required,
      Validators.maxLength(255)
    ]),

    notes: this.fb.nonNullable.control('', Validators.maxLength(2000)),

    materials: this.fb.array([this.createMaterialRow()], Validators.required)

  });

  // ---------- Acciones con ventana modal ----------

  action: { type: ActionType; request: CollectionRequest } | null = null;
  actionError = '';
  minDateTime = '';

  acceptForm = this.fb.nonNullable.group({
    scheduledAt: ['', Validators.required]
  });

  rejectForm = this.fb.nonNullable.group({
    rejectionReason: ['', [Validators.required, Validators.maxLength(255)]]
  });

  // ---------- Ciclo de vida ----------

  get isUser(): boolean {
    return this.authService.getRole() === 'USER';
  }

  get isCompany(): boolean {
    return this.authService.getRole() === 'COMPANY';
  }

  ngOnInit(): void {

    // Cada vez que el usuario cambia de empresa, se recargan sus materiales y puntos.
    this.requestForm.controls.companyId.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(companyId => this.onCompanyChange(companyId));

    this.loadData();
  }

  loadData(): void {

    this.loading = true;
    this.errorMessage = '';

    forkJoin({

      requests: this.isCompany
        ? this.requestService.getReceived()
        : this.requestService.getMine(),

      // Solo sirven para mostrar nombres: si fallan, la page sigue funcionando.
      companies: this.companyService.getAll().pipe(
        catchError(() => of([] as Company[]))
      ),

      points: this.pointService.getAll().pipe(
        catchError(() => of([] as CollectionPoint[]))
      )

    }).subscribe({

      next: ({ requests, companies, points }) => {

        this.requests = requests;
        this.companies = companies;

        this.companyNames = new Map(
          companies.map((company): [number, string] => [company.id, company.businessName])
        );

        this.pointNames = new Map(
          points.map((point): [number, string] => [point.id, point.name])
        );

        this.loading = false;

        if (this.firstLoad) {
          this.firstLoad = false;
          this.applyQueryParams();
        }
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudieron cargar las solicitudes.';
      }

    });
  }

  /**
   * Llegan desde otras pages:
   *   /collection-requests?companyId=3&pointId=7  (botón "Solicitar recolección")
   *   /collection-requests?new=1                  (botón "Crear solicitud" del dashboard)
   */
  private applyQueryParams(): void {

    if (!this.isUser) {
      return;
    }

    const params = this.route.snapshot.queryParamMap;

    const companyId = Number(params.get('companyId'));
    const pointId = Number(params.get('pointId'));

    const hasCompany =
      Number.isInteger(companyId) &&
      companyId > 0 &&
      this.companies.some(company => company.id === companyId);

    if (!hasCompany && !params.has('new')) {
      return;
    }

    this.openCreateForm();

    if (hasCompany) {
      this.pendingPointId = Number.isInteger(pointId) && pointId > 0 ? pointId : null;
      this.requestForm.controls.companyId.setValue(companyId);
    }
  }

  // ---------- Lista y filtros ----------

  get filteredRequests(): CollectionRequest[] {

    if (this.statusFilter === 'ALL') {
      return this.requests;
    }

    return this.requests.filter(request => request.status === this.statusFilter);
  }

  countByStatus(filter: StatusFilter): number {

    if (filter === 'ALL') {
      return this.requests.length;
    }

    return this.requests.filter(request => request.status === filter).length;
  }

  setFilter(filter: StatusFilter): void {
    this.statusFilter = filter;
  }

  getStatusLabel(status: RequestStatus): string {
    return this.statusLabels[status];
  }

  getCompanyName(companyId: number): string {
    return this.companyNames.get(companyId) ?? `Empresa ${companyId}`;
  }

  getPointName(pointId: number | null): string | null {

    if (pointId === null) {
      return null;
    }

    return this.pointNames.get(pointId) ?? `Punto ${pointId}`;
  }

  toggleDetails(request: CollectionRequest): void {

    if (this.expandedId === request.id) {
      this.expandedId = null;
      return;
    }

    this.expandedId = request.id;

    // Los materiales se piden una sola vez por solicitud.
    if (this.materialsCache.has(request.id)) {
      return;
    }

    this.loadingMaterialsId = request.id;

    this.requestService.getMaterials(request.id).subscribe({

      next: (materials) => {
        this.materialsCache.set(request.id, materials);
        this.loadingMaterialsId = null;
      },

      error: () => {
        this.loadingMaterialsId = null;
        this.errorMessage = 'No se pudieron cargar los materiales de la solicitud.';
      }

    });
  }

  // ---------- Crear solicitud (USER) ----------

  private createMaterialRow() {
    return this.fb.group({
      materialId: this.fb.control<number | null>(null, Validators.required),
      estimatedQuantity: this.fb.control<number | null>(
        null,
        [Validators.required, Validators.min(0.01)]
      )
    });
  }

  get materialRows() {
    return this.requestForm.controls.materials.controls;
  }

  get canAddMaterial(): boolean {
    return this.companyMaterials.length > 0
      && this.materialRows.length < this.companyMaterials.length;
  }

  /** Materiales que aún se pueden elegir en una fila (sin repetir los de otras filas). */
  materialOptions(index: number): Material[] {

    const taken = this.materialRows
      .filter((_, i) => i !== index)
      .map(row => row.controls.materialId.value);

    return this.companyMaterials.filter(material => !taken.includes(material.id));
  }

  addMaterial(): void {
    if (this.canAddMaterial) {
      this.requestForm.controls.materials.push(this.createMaterialRow());
    }
  }

  removeMaterial(index: number): void {
    if (this.materialRows.length > 1) {
      this.requestForm.controls.materials.removeAt(index);
    }
  }

  private resetMaterials(): void {
    const array = this.requestForm.controls.materials;
    array.clear();
    array.push(this.createMaterialRow());
  }

  openCreateForm(): void {

    this.formError = '';
    this.successMessage = '';

    this.requestForm.reset({
      companyId: null,
      pointId: null,
      address: '',
      notes: ''
    });

    this.resetMaterials();
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.pendingPointId = null;
  }

  private onCompanyChange(companyId: number | null): void {

    this.companyMaterials = [];
    this.companyPoints = [];
    this.requestForm.controls.pointId.setValue(null, { emitEvent: false });
    this.resetMaterials();

    if (companyId === null) {
      return;
    }

    // El "if" compara con la empresa actual: si el usuario ya cambió de empresa
    // antes de que llegara esta respuesta, se descarta.
    this.companyService.getMaterials(companyId).subscribe({

      next: (materials) => {
        if (this.requestForm.controls.companyId.value === companyId) {
          this.companyMaterials = materials;
        }
      },

      error: () => {
        this.formError = 'No se pudieron cargar los materiales de la empresa.';
      }

    });

    this.pointService.getByCompany(companyId).subscribe({

      next: (points) => {

        if (this.requestForm.controls.companyId.value !== companyId) {
          return;
        }

        this.companyPoints = points;

        if (
          this.pendingPointId !== null &&
          points.some(point => point.id === this.pendingPointId)
        ) {
          this.requestForm.controls.pointId.setValue(this.pendingPointId);
        }

        this.pendingPointId = null;
      },

      // Los puntos son opcionales: si falla, se puede solicitar sin punto.
      error: () => {
        this.companyPoints = [];
      }

    });
  }

  submitRequest(): void {

    if (this.processing) {
      return;
    }

    if (this.requestForm.invalid) {
      this.requestForm.markAllAsTouched();
      return;
    }

    const value = this.requestForm.getRawValue();

    if (value.companyId === null) {
      return;
    }

    // Descarta los null de cada fila: desde aquí TypeScript sabe que son números.
    const materials: RequestMaterialItem[] = [];

    for (const row of value.materials) {
      if (row.materialId !== null && row.estimatedQuantity !== null) {
        materials.push({
          materialId: row.materialId,
          estimatedQuantity: row.estimatedQuantity
        });
      }
    }

    this.processing = true;
    this.formError = '';

    this.requestService.create({
      companyId: value.companyId,
      pointId: value.pointId,
      address: value.address.trim(),
      notes: value.notes.trim() || undefined,
      materials
    }).subscribe({

      next: (created) => {
        this.processing = false;
        this.showForm = false;
        this.successMessage = 'Solicitud enviada. La empresa la revisará pronto.';
        this.statusFilter = 'ALL';

        // Se agrega al inicio sin volver a pedir toda la lista.
        this.requests = [created, ...this.requests];
      },

      error: (error) => {
        this.processing = false;
        this.formError = error.error?.message || 'No se pudo crear la solicitud.';
      }

    });
  }

  // ---------- Aceptar, rechazar y cancelar ----------

  openAction(type: ActionType, request: CollectionRequest): void {

    this.actionError = '';
    this.successMessage = '';
    this.errorMessage = '';

    this.acceptForm.reset();
    this.rejectForm.reset();

    // Atributo min del selector de fecha: ahora mismo, en hora local.
    this.minDateTime = this.toLocalInput(new Date());

    this.action = { type, request };
  }

  closeAction(): void {
    if (!this.processing) {
      this.action = null;
    }
  }

  confirmAction(): void {

    if (!this.action || this.processing) {
      return;
    }

    const { type, request } = this.action;

    if (type === 'cancel') {
      this.cancelRequest(request);
    } else if (type === 'accept') {
      this.acceptRequest(request);
    } else {
      this.rejectRequest(request);
    }
  }

  private acceptRequest(request: CollectionRequest): void {

    if (this.acceptForm.invalid) {
      this.acceptForm.markAllAsTouched();
      return;
    }

    const value = this.acceptForm.getRawValue().scheduledAt;

    if (new Date(value).getTime() <= Date.now()) {
      this.actionError = 'Elige una fecha y hora futuras.';
      return;
    }

    this.sendStatus(
      request,
      {
        status: 'ACCEPTED',
        // El selector entrega "2026-12-15T10:30"; el backend acepta también los segundos.
        scheduledAt: value.length === 16 ? `${value}:00` : value
      },
      'Solicitud aceptada y recolección programada.'
    );
  }

  private rejectRequest(request: CollectionRequest): void {

    if (this.rejectForm.invalid) {
      this.rejectForm.markAllAsTouched();
      return;
    }

    this.sendStatus(
      request,
      {
        status: 'REJECTED',
        rejectionReason: this.rejectForm.getRawValue().rejectionReason.trim()
      },
      'Solicitud rechazada.'
    );
  }

  private sendStatus(
    request: CollectionRequest,
    update: RequestStatusUpdate,
    successMessage: string
  ): void {

    this.processing = true;
    this.actionError = '';

    this.requestService.updateStatus(request.id, update).subscribe({

      next: (updated) => {
        this.processing = false;
        this.action = null;
        this.successMessage = successMessage;
        this.replaceRequest(updated);
      },

      error: (error) => {
        this.processing = false;
        this.actionError = error.error?.message || 'No se pudo actualizar la solicitud.';
      }

    });
  }

  private cancelRequest(request: CollectionRequest): void {

    this.processing = true;
    this.actionError = '';

    this.requestService.cancel(request.id).subscribe({

      next: () => {
        this.processing = false;
        this.action = null;
        this.successMessage = 'Solicitud cancelada.';

        // El backend responde 204 sin cuerpo: se actualiza el estado a mano.
        this.replaceRequest({ ...request, status: 'CANCELLED' });
      },

      error: (error) => {
        this.processing = false;
        this.actionError = error.error?.message || 'No se pudo cancelar la solicitud.';
      }

    });
  }

  /** Reemplaza una solicitud creando un arreglo nuevo (así Angular detecta el cambio). */
  private replaceRequest(updated: CollectionRequest): void {
    this.requests = this.requests.map(request =>
      request.id === updated.id ? updated : request
    );
  }

  /** Date → "2026-12-10T15:30", la hora local que espera <input type="datetime-local">. */
  private toLocalInput(date: Date): string {

    const pad = (value: number) => String(value).padStart(2, '0');

    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
      + `T${pad(date.getHours())}:${pad(date.getMinutes())}`;
  }
}