import { Component, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';

import { History, HistoryMovement, MovementType } from '../../core/models/history';
import { HistoryService } from '../../core/services/history.service';
import { SidebarComponent } from '../../components/sidebar/sidebar.component';

type MovementFilter = 'ALL' | MovementType;

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [DatePipe, DecimalPipe, RouterLink, SidebarComponent],
  templateUrl: './history.component.html',
  styleUrl: './history.component.scss'
})
export class HistoryComponent implements OnInit {

  private readonly historyService = inject(HistoryService);

  history: History | null = null;

  loading = false;
  errorMessage = '';

  filter: MovementFilter = 'ALL';

  readonly filters: { value: MovementFilter; label: string }[] = [
    { value: 'ALL', label: 'Todo' },
    { value: 'COLLECTION_REQUEST', label: 'Solicitudes' },
    { value: 'DELIVERY', label: 'Entregas' },
    { value: 'REDEMPTION', label: 'Canjes' }
  ];

  private readonly typeInfo: Record<MovementType, { icon: string; label: string }> = {
    COLLECTION_REQUEST: { icon: '📋', label: 'Solicitud de recolección' },
    DELIVERY: { icon: '♻️', label: 'Entrega de materiales' },
    REDEMPTION: { icon: '🎁', label: 'Canje de recompensa' }
  };

  private readonly statusLabels: Record<string, string> = {
    PENDING: 'Pendiente',
    ACCEPTED: 'Aceptada',
    REJECTED: 'Rechazada',
    COMPLETED: 'Completada',
    CANCELLED: 'Cancelada'
  };

  ngOnInit(): void {
    this.loadHistory();
  }

  loadHistory(): void {

    this.loading = true;
    this.errorMessage = '';

    this.historyService.getMine().subscribe({

      next: (response) => {
        this.history = response;
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudo cargar tu historial.';
      }

    });
  }

  get filteredMovements(): HistoryMovement[] {

    const movements = this.history?.movements ?? [];

    if (this.filter === 'ALL') {
      return movements;
    }

    return movements.filter(movement => movement.type === this.filter);
  }

  setFilter(value: MovementFilter): void {
    this.filter = value;
  }

  getIcon(type: MovementType): string {
    return this.typeInfo[type].icon;
  }

  getTypeLabel(type: MovementType): string {
    return this.typeInfo[type].label;
  }

  /** En las solicitudes la descripción es el estado; se traduce. En el resto se muestra tal cual. */
  getDescription(movement: HistoryMovement): string {

    if (movement.type === 'COLLECTION_REQUEST') {
      return this.statusLabels[movement.description] ?? movement.description;
    }

    return movement.description;
  }

  /** Clase CSS para colorear el estado de una solicitud. */
  getStatusClass(movement: HistoryMovement): string {
    return movement.type === 'COLLECTION_REQUEST'
      ? movement.description.toLowerCase()
      : '';
  }
}