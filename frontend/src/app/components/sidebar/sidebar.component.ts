
import { Component } from '@angular/core';
import {
  RouterLink,
  RouterLinkActive
} from '@angular/router';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.scss'
})
export class SidebarComponent {

  menuItems = [
    {
      label: 'Panel principal',
      icon: '▦',
      route: '/dashboard'
    },
    {
      label: 'Empresas',
      icon: '🏢',
      route: '/companies'
    },
    {
      label: 'Puntos de reciclaje',
      icon: '📍',
      route: '/collection-points'
    },
    {
      label: 'Solicitudes',
      icon: '📋',
      route: '/collection-requests'
    },
    {
      label: 'Entregas',
      icon: '📦',
      route: '/deliveries'
    },
    {
      label: 'Recompensas',
      icon: '🎁',
      route: '/rewards'
    },
    {
      label: 'Guía de reciclaje',
      icon: '♻',
      route: '/recycling-guide'
    },
    {
      label: 'Historial',
      icon: '🕒',
      route: '/history'
    },
    {
      label: 'Mi perfil',
      icon: '👤',
      route: '/profile'
    }
  ];
}
