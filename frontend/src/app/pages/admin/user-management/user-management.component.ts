import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  FormsModule,
  ReactiveFormsModule,
  FormBuilder,
  Validators
} from '@angular/forms';

import { User } from '../../../core/models/user';
import { UserRole } from '../../../core/models/auth';
import { UserService } from '../../../core/services/user.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule
  ],
  templateUrl: './user-management.component.html',
  styleUrl: './user-management.component.scss'
})
export class UserManagementComponent implements OnInit {

  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  users: User[] = [];

  currentUserId =
    this.authService.getSession()?.userId;

  searchTerm = '';
  selectedRole = 'ALL';
  selectedStatus = 'ALL';

  loading = false;
  processing = false;

  selectedUser: User | null = null;
  editingUser: User | null = null;

  successMessage = '';
  errorMessage = '';

  userForm = this.fb.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    phone: [''],
    address: ['']
  });

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {

    this.loading = true;
    this.errorMessage = '';

    this.userService.getAll().subscribe({

      next: (users) => {
        this.users = users;
        this.loading = false;
      },

      error: (error) => {
        this.loading = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudieron cargar los usuarios.';
      }

    });
  }

  get filteredUsers(): User[] {

    const search =
      this.searchTerm.toLowerCase().trim();

    return this.users.filter(user => {

      const fullName =
        `${user.firstName} ${user.lastName}`.toLowerCase();

      const matchesSearch =
        fullName.includes(search) ||
        user.email.toLowerCase().includes(search);

      const matchesRole =
        this.selectedRole === 'ALL' ||
        user.role === this.selectedRole;

      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        (this.selectedStatus === 'ACTIVE' && user.active) ||
        (this.selectedStatus === 'INACTIVE' && !user.active);

      return matchesSearch &&
        matchesRole &&
        matchesStatus;
    });
  }

  get citizenCount(): number {
    return this.users.filter(
      user => user.role === 'USER'
    ).length;
  }

  get companyCount(): number {
    return this.users.filter(
      user => user.role === 'COMPANY'
    ).length;
  }

  get adminCount(): number {
    return this.users.filter(
      user => user.role === 'ADMIN'
    ).length;
  }

  get activeCount(): number {
    return this.users.filter(
      user => user.active
    ).length;
  }

  getRoleLabel(role: UserRole): string {

    const labels: Record<UserRole, string> = {
      USER: 'Ciudadano',
      COMPANY: 'Empresa recicladora',
      ADMIN: 'Administrador'
    };

    return labels[role];
  }

  viewUser(user: User): void {
    this.selectedUser = user;
    this.editingUser = null;
  }

  closeDetails(): void {
    this.selectedUser = null;
  }

  openEditForm(user: User): void {

    this.selectedUser = null;
    this.editingUser = user;
    this.errorMessage = '';
    this.successMessage = '';

    this.userForm.setValue({
      firstName: user.firstName,
      lastName: user.lastName,
      phone: user.phone || '',
      address: user.address || ''
    });
  }

  closeEditForm(): void {
    this.editingUser = null;
    this.userForm.reset();
  }

  saveUser(): void {

    if (!this.editingUser || this.processing) {
      return;
    }

    if (this.userForm.invalid) {
      this.userForm.markAllAsTouched();
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    const form = this.userForm.getRawValue();

    this.userService.update(
      this.editingUser.id,
      {
        firstName: form.firstName,
        lastName: form.lastName,
        phone: form.phone || null,
        address: form.address || null
      }
    ).subscribe({

      next: () => {

        this.processing = false;

        this.successMessage =
          'Usuario actualizado correctamente.';

        this.closeEditForm();
        this.loadUsers();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo actualizar el usuario.';
      }

    });
  }

  deactivateUser(user: User): void {

    if (
      this.processing ||
      user.role === 'ADMIN' ||
      user.id === this.currentUserId ||
      !user.active
    ) {
      return;
    }

    if (!confirm(
      `¿Deseas desactivar la cuenta de ${user.firstName} ${user.lastName}?`
    )) {
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.userService.deactivate(user.id).subscribe({

      next: () => {

        this.processing = false;

        this.successMessage =
          'Usuario desactivado correctamente.';

        this.selectedUser = null;
        this.loadUsers();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo desactivar el usuario.';
      }

    });
  }
}