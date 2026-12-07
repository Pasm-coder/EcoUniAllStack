import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  Reward,
  RewardRequest
} from '../../../core/models/reward';

import {
  RewardService
} from '../../../core/services/reward.service';

@Component({
  selector: 'app-reward-management',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule
  ],
  templateUrl: './reward-management.component.html',
  styleUrl: './reward-management.component.scss'
})
export class RewardManagementComponent implements OnInit {

  private readonly rewardService = inject(RewardService);
  private readonly fb = inject(FormBuilder);

  rewards: Reward[] = [];

  searchTerm = '';
  loading = false;
  processing = false;
  showForm = false;

  editingId: number | null = null;

  errorMessage = '';
  successMessage = '';

  rewardForm = this.fb.nonNullable.group({

    name: ['', Validators.required],

    description: ['', Validators.required],

    pointsCost: [
      1,
      [
        Validators.required,
        Validators.min(1),
        Validators.pattern(/^\d+$/)
      ]
    ],

    stock: [
      0,
      [
        Validators.required,
        Validators.min(0),
        Validators.pattern(/^\d+$/)
      ]
    ]

  });

  ngOnInit(): void {
    this.loadRewards();
  }

  loadRewards(): void {

    this.loading = true;
    this.errorMessage = '';

    this.rewardService.getAll().subscribe({

      next: (response) => {
        this.rewards = response;
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage =
          'No se pudieron cargar las recompensas.';
      }

    });
  }

  get filteredRewards(): Reward[] {

    const search = this.searchTerm.toLowerCase().trim();

    return this.rewards.filter(reward =>
      reward.name.toLowerCase().includes(search) ||
      reward.description.toLowerCase().includes(search)
    );
  }

  get activeCount(): number {

    return this.rewards.filter(
      reward => reward.active
    ).length;
  }

  get outOfStockCount(): number {

    return this.rewards.filter(
      reward => reward.active && reward.stock === 0
    ).length;
  }

  get totalStock(): number {

    return this.rewards
      .filter(reward => reward.active)
      .reduce(
        (total, reward) => total + reward.stock,
        0
      );
  }

  openCreateForm(): void {

    this.editingId = null;
    this.errorMessage = '';
    this.successMessage = '';

    this.rewardForm.reset({
      name: '',
      description: '',
      pointsCost: 1,
      stock: 0
    });

    this.showForm = true;
  }

  openEditForm(reward: Reward): void {

    this.editingId = reward.id;
    this.errorMessage = '';
    this.successMessage = '';

    this.rewardForm.setValue({
      name: reward.name,
      description: reward.description,
      pointsCost: reward.pointsCost,
      stock: reward.stock
    });

    this.showForm = true;
  }

  closeForm(): void {

    this.showForm = false;
    this.editingId = null;
    this.rewardForm.reset();
  }

  saveReward(): void {

    if (this.processing) {
      return;
    }

    if (this.rewardForm.invalid) {
      this.rewardForm.markAllAsTouched();
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    const reward: RewardRequest =
      this.rewardForm.getRawValue();

    const isEditing = this.editingId !== null;

    const request = this.editingId !== null
      ? this.rewardService.update(
          this.editingId,
          reward
        )
      : this.rewardService.create(reward);

    request.subscribe({

      next: () => {

        this.processing = false;

        this.successMessage = isEditing
          ? 'Recompensa actualizada correctamente.'
          : 'Recompensa creada correctamente.';

        this.closeForm();
        this.loadRewards();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo guardar la recompensa.';
      }

    });
  }

  deactivateReward(reward: Reward): void {

    if (this.processing) {
      return;
    }

    if (!confirm(
      `¿Deseas desactivar la recompensa ${reward.name}?`
    )) {
      return;
    }

    this.processing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.rewardService.deactivate(reward.id).subscribe({

      next: () => {

        this.processing = false;

        this.successMessage =
          'Recompensa desactivada correctamente.';

        this.loadRewards();
      },

      error: (error) => {

        this.processing = false;

        this.errorMessage =
          error.error?.message ||
          'No se pudo desactivar la recompensa.';
      }

    });
  }
}