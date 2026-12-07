import { Component } from '@angular/core';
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

  title = 'EcoUni';

  private dashboardRoutes = [
    '/dashboard',
    '/admin'
  ];

  constructor(private router: Router) {}

  get isDashboardRoute(): boolean {

    const currentRoute = this.router.url.split('?')[0];

    return this.dashboardRoutes.some(
      route =>
        currentRoute === route ||
        currentRoute.startsWith(route + '/')
    );
  }
}