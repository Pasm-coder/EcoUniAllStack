import { Component, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import {
  NavbarComponent
} from './components/navbar/navbar.component';
import {
  FooterComponent
} from './components/footer/footer.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    NavbarComponent,
    FooterComponent
  ],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {

  private readonly router = inject(Router);

  /** Rutas que usan el layout con sidebar (sin navbar ni footer públicos). */
  private readonly sidebarRoutes = [
    '/dashboard',
    '/history',
    '/profile',
    '/collection-requests',
    '/deliveries',
    '/admin'
  ];

  get isDashboardRoute(): boolean {

    // Se quitan los query params y el fragmento: /history?x=1 → /history
    const path = this.router.url.split(/[?#]/)[0];

    return this.sidebarRoutes.some(route =>
      path === route || path.startsWith(`${route}/`)
    );
  }
}