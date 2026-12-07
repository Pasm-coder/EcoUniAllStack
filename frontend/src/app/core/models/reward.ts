export interface Reward {
  id: number;
  name: string;
  description: string;
  pointsCost: number;
  stock: number;
  active: boolean;
  createdAt: string;
}

export interface RewardRequest {
  name: string;
  description: string;
  pointsCost: number;
  stock: number;
}