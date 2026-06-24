import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import TontineMembershipResolve from './route/tontine-membership-routing-resolve.service';

const tontineMembershipRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/tontine-membership').then(m => m.TontineMembership),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/tontine-membership-detail').then(m => m.TontineMembershipDetail),
    resolve: {
      tontineMembership: TontineMembershipResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/tontine-membership-update').then(m => m.TontineMembershipUpdate),
    resolve: {
      tontineMembership: TontineMembershipResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/tontine-membership-update').then(m => m.TontineMembershipUpdate),
    resolve: {
      tontineMembership: TontineMembershipResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default tontineMembershipRoute;
