export type RequestStatus =
  'PENDING' | 'ACCEPTED' | 'REJECTED' | 'COMPLETED' | 'CANCELLED';

export interface CollectionRequest {
  id: number;
  userId: number;
  companyId: number;
  pointId: number | null;
  address: string;
  notes: string | null;
  status: RequestStatus;
  requestedAt: string;
  scheduledAt: string | null;
  rejectionReason: string | null;
}

export interface RequestMaterialItem {
  materialId: number;
  estimatedQuantity: number;
}

export interface CollectionRequestCreate {
  companyId: number;
  pointId: number | null;
  address: string;
  notes?: string;
  materials: RequestMaterialItem[];
}

export interface RequestMaterialDetail {
  materialId: number;
  materialName: string;
  estimatedQuantity: number;
}

export interface RequestStatusUpdate {
  status: 'ACCEPTED' | 'REJECTED';
  scheduledAt?: string;
  rejectionReason?: string;
}