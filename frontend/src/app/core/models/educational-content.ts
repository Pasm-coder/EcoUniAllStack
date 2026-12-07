import { Material } from './material';

export interface EducationalContent {
  id: number;
  material: Material;
  title: string;
  description: string;
  instructions: string;
  environmentalImpact: string;
  active: boolean;
  createdAt: string;
}

export interface EducationalContentRequest {
  materialId: number;
  title: string;
  description: string;
  instructions: string;
  environmentalImpact: string;
}