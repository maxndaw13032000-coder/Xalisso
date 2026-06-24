import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import KycResolve from './route/kyc-routing-resolve.service';

const kycRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/kyc').then(m => m.Kyc),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/kyc-detail').then(m => m.KycDetail),
    resolve: {
      kyc: KycResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/kyc-update').then(m => m.KycUpdate),
    resolve: {
      kyc: KycResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/kyc-update').then(m => m.KycUpdate),
    resolve: {
      kyc: KycResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default kycRoute;
