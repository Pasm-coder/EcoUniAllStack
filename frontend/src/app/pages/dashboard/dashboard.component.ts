
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import {
  SidebarComponent
} from '../../components/sidebar/sidebar.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, SidebarComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent {

  // Initial values until the backend is connected.
  userName = '';

  statistics = [
    {
      title: 'EcoPuntos',
      value: '0',
      icon: '🌱',
      description: 'Puntos acumulados'
    },
    {
      title: 'Material reciclado',
      value: '0 kg',
      icon: '♻',
      description: 'Total de residuos aprovechados'
    },
    {
      title: 'Solicitudes activas',
      value: '0',
      icon: '📋',
      description: 'Solicitudes en proceso'
    },
    {
      title: 'Recompensas',
      value: '0',
      icon: '🎁',
      description: 'Recompensas canjeadas'
    }
  ];

  quickActions = [
    {
      title: 'Buscar puntos de reciclaje',
      description: 'Encuentra lugares para entregar tus residuos.',
      icon: '📍',
      route: '/collection-points'
    },
    {
      title: 'Gestionar solicitudes',
      description: 'Consulta y solicita la recolección de materiales.',
      icon: '📋',
      route: '/collection-requests'
    },
    {
      title: 'Explorar recompensas',
      description: 'Descubre los beneficios disponibles.',
      icon: '🎁',
      route: '/rewards'
    },
    {
      title: 'Aprender a reciclar',
      description: 'Conoce cómo clasificar tus residuos.',
      icon: '♻',
      route: '/recycling-guide'
    }
  ];
}
