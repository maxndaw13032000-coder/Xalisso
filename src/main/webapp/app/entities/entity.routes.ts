import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'xalissoApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'userManagement.home.title' },
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'user-profile',
    data: { pageTitle: 'xalissoApp.userProfile.home.title' },
    loadChildren: () => import('./user-profile/user-profile.routes'),
  },
  {
    path: 'otp',
    data: { pageTitle: 'xalissoApp.otp.home.title' },
    loadChildren: () => import('./otp/otp.routes'),
  },
  {
    path: 'kyc',
    data: { pageTitle: 'xalissoApp.kyc.home.title' },
    loadChildren: () => import('./kyc/kyc.routes'),
  },
  {
    path: 'tontine',
    data: { pageTitle: 'xalissoApp.tontine.home.title' },
    loadChildren: () => import('./tontine/tontine.routes'),
  },
  {
    path: 'transaction',
    data: { pageTitle: 'xalissoApp.transaction.home.title' },
    loadChildren: () => import('./transaction/transaction.routes'),
  },
  {
    path: 'payout',
    data: { pageTitle: 'xalissoApp.payout.home.title' },
    loadChildren: () => import('./payout/payout.routes'),
  },
  {
    path: 'notification',
    data: { pageTitle: 'xalissoApp.notification.home.title' },
    loadChildren: () => import('./notification/notification.routes'),
  },
  {
    path: 'tontine-membership',
    data: { pageTitle: 'xalissoApp.tontineMembership.home.title' },
    loadChildren: () => import('./tontine-membership/tontine-membership.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
