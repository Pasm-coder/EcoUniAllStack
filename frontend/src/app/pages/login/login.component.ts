import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  loading = false;
  errorMessage = '';
  showPassword = false;

  loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  });

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }

  onSubmit(): void {

    this.errorMessage = '';

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    if (this.loading) {
      return;
    }

    this.loading = true;

    this.authService.login(
      this.loginForm.getRawValue()
    ).subscribe({

      next: (response) => {
        this.loading = false;

        switch (response.role) {

          case 'ADMIN':
            this.router.navigate(['/admin']);
            break;

          case 'COMPANY':
            this.router.navigate(['/dashboard']);
            break;

          case 'USER':
            this.router.navigate(['/dashboard']);
            break;

          default:
            this.authService.logout();
            this.errorMessage = 'Rol no reconocido.';
        }
      },

      error: (error) => {
        this.loading = false;

        if (error.status === 401) {
          this.errorMessage =
            'Correo o contraseña incorrectos.';
        } else if (error.status === 0) {
          this.errorMessage =
            'No se pudo conectar con el servidor.';
        } else {
          this.errorMessage =
            'Ocurrió un error. Inténtalo nuevamente.';
        }
      }
    });
  }
}