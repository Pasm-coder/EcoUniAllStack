import { Company } from './company';

export interface AdminDashboard {
  totalUsers: number;
  activeUsers: number;
  citizens: number;
  companyUsers: number;
  administrators: number;
  approvedCompanies: number;
  pendingCompanies: number;
  activeMaterials: number;
  activeRewards: number;
  activeEducationalContents: number;
  pendingCompanyList: Company[];
}