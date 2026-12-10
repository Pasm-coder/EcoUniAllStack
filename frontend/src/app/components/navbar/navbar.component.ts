import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss'
})
export class NavbarComponent {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  menuOpen = false;

  get isLoggedIn(): boolean {
    return this.authService.isAuthenticated();
  }

  /** El administrador tiene su propio panel; los demás roles usan /dashboard. */
  get panelRoute(): string {
    return this.authService.getRole() === 'ADMIN' ? '/admin' : '/dashboard';
  }

  toggleMenu(): void {
    this.menuOpen = !this.menuOpen;
  }

  closeMenu(): void {
    this.menuOpen = false;
  }

  logout(): void {
    this.authService.logout();
    this.closeMenu();
    this.router.navigate(['/']);
  }
}