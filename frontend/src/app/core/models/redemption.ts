export interface RedemptionRequest {
  rewardId: number;
}

/** Campos supuestos: ajústalos a la respuesta real de /redemptions/mine. */
export interface Redemption {
  id: number;
  rewardId: number;
  rewardName: string;
  spentPoints: number;
  redeemedAt: string;
}