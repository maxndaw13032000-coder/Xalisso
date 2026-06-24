import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Sendotp } from './sendotp.model';

@Injectable({ providedIn: 'root' })
export class SendOtpService {
  private readonly http = inject(HttpClient);
  sendOtp(sendotp: Sendotp): Observable<{}> {
    const params = new HttpParams().set('phoneNumber', sendotp.phoneNumber).set('indicative', sendotp.indicative);
    return this.http.post('/api/otp/send', null, { params: params });
  }
}
