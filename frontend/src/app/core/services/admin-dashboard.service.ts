import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';

import { UserService } from './user.service';
import { CompanyService } from './company.service';
import { MaterialService } from './material.service';
import { RewardService } from './reward.service';
import { EducationalContentService } from './educational-content.service';

import { AdminDashboard } from '../models/admin-dashboard';

@Injectable({
  providedIn: 'root'
})
export class AdminDashboardService {

  private readonly userService = inject(UserService);

  private readonly companyService = inject(CompanyService);

  private readonly materialService = inject(MaterialService);

  private readonly rewardService = inject(RewardService);

  private readonly contentService = inject(
    EducationalContentService
  );

  getStatistics(): Observable<AdminDashboard> {

    return forkJoin({

      users: this.userService.getAll(),

      companies: this.companyService.getAll(),

      pendingCompanies: this.companyService.getPending(),

      materials: this.materialService.getAll(),

      rewards: this.rewardService.getAll(),

      contents: this.contentService.getAll()

    }).pipe(

      map(data => ({

        totalUsers: data.users.length,

        activeUsers: data.users.filter(
          user => user.active
        ).length,

        citizens: data.users.filter(
          user => user.role === 'USER'
        ).length,

        companyUsers: data.users.filter(
          user => user.role === 'COMPANY'
        ).length,

        administrators: data.users.filter(
          user => user.role === 'ADMIN'
        ).length,

        approvedCompanies: data.companies.filter(
          company =>
            company.active &&
            company.status === 'APPROVED'
        ).length,

        pendingCompanies: data.pendingCompanies.filter(
          company =>
            company.active &&
            company.status === 'PENDING'
        ).length,

        activeMaterials: data.materials.filter(
          material => material.active
        ).length,

        activeRewards: data.rewards.filter(
          reward => reward.active
        ).length,

        activeEducationalContents: data.contents.filter(
          content => content.active
        ).length,

        pendingCompanyList: data.pendingCompanies.filter(
          company =>
            company.active &&
            company.status === 'PENDING'
        )

      }))

    );
  }
}