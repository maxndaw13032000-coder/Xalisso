import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { Login } from 'app/login/login.model';
import { ApplicationConfigService } from '../config/application-config.service';

import { StateStorageService } from './state-storage.service';
import { Verifyotp } from 'app/otp/verifyotp/verifyotp.model';

type JwtToken = {
  id_token: string;
};

@Injectable({ providedIn: 'root' })
export class AuthServerProvider {
  private readonly http = inject(HttpClient);
  private readonly stateStorageService = inject(StateStorageService);
  private readonly applicationConfigService = inject(ApplicationConfigService);

  getToken(): string {
    return this.stateStorageService.getAuthenticationToken() ?? '';
  }

  login(credentials: Login): Observable<void> {
    return this.http
      .post<JwtToken>(this.applicationConfigService.getEndpointFor('api/authenticate'), credentials)
      .pipe(map(response => this.authenticateSuccess(response)));
  }

  otpVerify(verifyOtp: Verifyotp): Observable<void> {
    const params = new HttpParams()
      .set('phoneNumber', verifyOtp.phoneNumber)
      .set('indicative', verifyOtp.indicative)
      .set('code', verifyOtp.otp);
    return this.http
      .post<JwtToken>(this.applicationConfigService.getEndpointFor('api/otp/verify'), null, { params })
      .pipe(map(response => this.authenticateSuccess(response)));
  }

  logout(): Observable<void> {
    return new Observable(observer => {
      this.stateStorageService.clearAuthenticationToken();
      observer.complete();
    });
  }

  private authenticateSuccess(response: JwtToken): void {
    this.stateStorageService.storeAuthenticationToken(response.id_token);
  }
}
