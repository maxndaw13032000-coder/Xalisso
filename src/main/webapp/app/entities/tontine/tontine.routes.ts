import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import TontineResolve from './route/tontine-routing-resolve.service';

const tontineRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/tontine').then(m => m.Tontine),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/tontine-detail').then(m => m.TontineDetail),
    resolve: {
      tontine: TontineResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/tontine-update').then(m => m.TontineUpdate),
    resolve: {
      tontine: TontineResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/tontine-update').then(m => m.TontineUpdate),
    resolve: {
      tontine: TontineResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default tontineRoute;
