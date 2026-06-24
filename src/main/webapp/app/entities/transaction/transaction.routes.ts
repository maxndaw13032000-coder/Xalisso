import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import TransactionResolve from './route/transaction-routing-resolve.service';

const transactionRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/transaction').then(m => m.Transaction),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/transaction-detail').then(m => m.TransactionDetail),
    resolve: {
      transaction: TransactionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/transaction-update').then(m => m.TransactionUpdate),
    resolve: {
      transaction: TransactionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/transaction-update').then(m => m.TransactionUpdate),
    resolve: {
      transaction: TransactionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default transactionRoute;
