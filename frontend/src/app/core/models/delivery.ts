export interface DeliveryItemRequest {
  materialId: number;
  weightKg: number;
}

export interface DeliveryRequest {
  userId: number;
  requestId?: number;
  pointId?: number;
  notes?: string;
  materials: DeliveryItemRequest[];
}

export interface Delivery {
  id: number;
  userId: number;
  companyId: number;
  requestId: number | null;
  pointId: number | null;
  deliveredAt: string;
  notes: string | null;
}

export interface DeliveryPreview {
  estimatedPoints: number;
}

export interface DeliveryMaterial {
  materialId: number;
  materialName: string;
  weightKg: number;
  pointsPerKg: number;
  earnedPoints: number;
}

export interface DeliverySummary {
  deliveryId: number;
  totalPoints: number;
  materials: DeliveryMaterial[];
}