export interface Material {
  id: number;
  name: string;
  description: string;
  pointsPerKg: number;
  active: boolean;
}

export interface MaterialRequest {
  name: string;
  description: string;
  pointsPerKg: number;
}