import { Routes } from '@angular/router';
import sendotpRoute from './sendotp/sendotp.route';
import verifyotpRoute from './verifyotp/verifyotp.route';

const otpRoutes: Routes = [sendotpRoute, verifyotpRoute];

export default otpRoutes;
