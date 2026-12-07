export type CompanyStatus =
  'PENDING' | 'APPROVED' | 'REJECTED';

export interface Company {
  id: number;
  businessName: string;
  nit: string;
  address: string;
  latitude: number;
  longitude: number;
  phone: string;
  contactEmail: string;
  status: CompanyStatus;
  active: boolean;
  validatedAt: string | null;
}

export interface CompanyValidationRequest {
  status: 'APPROVED' | 'REJECTED';
}