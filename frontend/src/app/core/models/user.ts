import { UserRole } from './auth';

export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  address: string | null;
  role: UserRole;
  active: boolean;
  createdAt: string;
}

export interface UserUpdateRequest {
  firstName: string;
  lastName: string;
  phone: string | null;
  address: string | null;
}