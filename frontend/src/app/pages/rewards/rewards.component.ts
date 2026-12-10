import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Reward } from '../../core/models/reward';
import { AuthService } from '../../core/services/auth.service';
import { RewardService } from '../../core/services/reward.service';
import { RedemptionService } from '../../core/services/redemption.service';

@Component({
  selector: 'app-rewards',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './rewards.component.html',
  styleUrl: './rewards.component.scss'
})
export class RewardsComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly rewardService = inject(RewardService);
  private readonly redemptionService = inject(RedemptionService);

  rewards: Reward[] = [];
  balance = 0;

  loading = false;
  processing = false;

  errorMessage = '';
  successMessage = '';

  onlyAffordable = false;
  rewardToRedeem: Reward | null = null;

  get isLoggedIn(): boolean {
    return this.authService.isAuthenticated();
  }

  get isUser(): boolean {
    return this.authService.getRole() === 'USER';
  }

  ngOnInit(): void {
    this.loadRewards();

    if (this.isUser) {
      this.loadBalance();
    }
  }

  loadRewards(): void {

    this.loading = true;
    this.errorMessage = '';

    this.rewardService.getAll().subscribe({

      next: (response) => {
        this.rewards = response
          .filter(reward => reward.active)
          .sort((a, b) => a.pointsCost - b.pointsCost);
        this.loading = false;
      },

      error: () => {
        this.loading = false;
        this.errorMessage = 'No se pudieron cargar las recompensas.';
      }

    });
  }

  loadBalance(): void {

    this.redemptionService.getBalance().subscribe({

      next: (balance) => {
        this.balance = balance;
      },

      error: () => {
        this.errorMessage = 'No se pudo consultar tu saldo de puntos.';
      }

    });
  }

  get visibleRewards(): Reward[] {

    if (!this.onlyAffordable) {
      return this.rewards;
    }

    return this.rewards.filter(reward => this.canRedeem(reward));
  }

  canRedeem(reward: Reward): boolean {
    return this.isUser
      && reward.stock > 0
      && this.balance >= reward.pointsCost;
  }

  /** Porcentaje (0 a 100) del costo que el usuario ya tiene. */
  getProgress(reward: Reward): number {
    return Math.min(100, Math.round((this.balance / reward.pointsCost) * 100));
  }

  askRedeem(reward: Reward): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.rewardToRedeem = reward;
  }

  cancelRedeem(): void {
    if (!this.processing) {
      this.rewardToRedeem = null;
    }
  }

  confirmRedeem(): void {

    if (!this.rewardToRedeem || this.processing) {
      return;
    }

    const reward = this.rewardToRedeem;

    this.processing = true;
    this.errorMessage = '';

    this.redemptionService.redeem({ rewardId: reward.id }).subscribe({

      next: () => {
        this.processing = false;
        this.rewardToRedeem = null;
        this.successMessage = `¡Canjeaste "${reward.name}" correctamente!`;

        // El stock y el saldo cambiaron: se vuelven a pedir al servidor.
        this.loadRewards();
        this.loadBalance();
      },

      error: (error) => {
        this.processing = false;
        this.rewardToRedeem = null;
        this.errorMessage =
          error.error?.message || 'No se pudo realizar el canje.';
      }

    });
  }
}