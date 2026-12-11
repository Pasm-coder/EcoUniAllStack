import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators
} from '@angular/forms';

import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink
  ],
  templateUrl: './register.component.html',
  styleUrl: './register.component.scss'
})
export class RegisterComponent {

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  loading = false;
  registered = false;

  showPassword = false;
  showConfirmPassword = false;

  errorMessage = '';
  successMessage = '';

  registerForm = this.fb.nonNullable.group({

    firstName: [
      '',
      [Validators.required, Validators.minLength(2)]
    ],

    lastName: [
      '',
      [Validators.required, Validators.minLength(2)]
    ],

    email: [
      '',
      [Validators.required, Validators.email]
    ],

    phone: [
      '',
      [
        Validators.required,
        Validators.pattern(/^[0-9]{10}$/)
      ]
    ],

    address: [
      '',
      Validators.required
    ],

    password: [
      '',
      [
        Validators.required,
        Validators.minLength(8),
        Validators.maxLength(64),
        Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9\s])\S+$/)
      ]
    ],

    confirmPassword: [
      '',
      Validators.required
    ],

    acceptTerms: [
      false,
      Validators.requiredTrue
    ]

  }, {
    validators: this.passwordMatchValidator
  });

  passwordMatchValidator(
    control: AbstractControl
  ): ValidationErrors | null {

    const password = control.get('password')?.value;

    const confirmPassword =
      control.get('confirmPassword')?.value;

    return password === confirmPassword
      ? null
      : { passwordMismatch: true };
  }

  togglePassword(): void {

    this.showPassword = !this.showPassword;

  }

  toggleConfirmPassword(): void {

    this.showConfirmPassword =
      !this.showConfirmPassword;

  }

  onSubmit(): void {

    if (this.loading || this.registered) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    if (this.registerForm.invalid) {

      this.registerForm.markAllAsTouched();

      this.errorMessage =
        'Verifica los campos del formulario.';

      return;
    }

    const form = this.registerForm.getRawValue();

    this.loading = true;

    this.authService.register({

      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim(),
      password: form.password,
      phone: form.phone,
      address: form.address.trim()

    }).subscribe({

      next: () => {

        this.loading = false;
        this.registered = true;

        this.successMessage =
          '¡Cuenta creada correctamente! Ya puedes iniciar sesión.';

        this.registerForm.reset();

      },

      error: (error) => {

        this.loading = false;

        if (error.status === 409) {

          this.errorMessage =
            'El correo electrónico ya está registrado.';

        } else if (error.status === 0) {

          this.errorMessage =
            'No se pudo conectar con el servidor.';

        } else {

          this.errorMessage =
            error.error?.message ||
            'No se pudo completar el registro.';

        }
      }

    });
  }

  goToLogin(): void {

    this.router.navigate(['/login']);

  }
}