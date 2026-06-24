import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IOtp, NewOtp } from '../otp.model';

export type PartialUpdateOtp = Partial<IOtp> & Pick<IOtp, 'id'>;

type RestOf<T extends IOtp | NewOtp> = Omit<T, 'expirationDate'> & {
  expirationDate?: string | null;
};

export type RestOtp = RestOf<IOtp>;

export type NewRestOtp = RestOf<NewOtp>;

export type PartialUpdateRestOtp = RestOf<PartialUpdateOtp>;

@Injectable()
export class OtpsService {
  readonly otpsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly otpsResource = httpResource<RestOtp[]>(() => {
    const params = this.otpsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of otp that have been fetched. It is updated when the otpsResource emits a new value.
   * In case of error while fetching the otps, the signal is set to an empty array.
   */
  readonly otps = computed(() =>
    (this.otpsResource.hasValue() ? this.otpsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/otps');

  protected convertValueFromServer(restOtp: RestOtp): IOtp {
    return {
      ...restOtp,
      expirationDate: restOtp.expirationDate ? dayjs(restOtp.expirationDate) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class OtpService extends OtpsService {
  protected readonly http = inject(HttpClient);

  create(otp: NewOtp): Observable<IOtp> {
    const copy = this.convertValueFromClient(otp);
    return this.http.post<RestOtp>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(otp: IOtp): Observable<IOtp> {
    const copy = this.convertValueFromClient(otp);
    return this.http
      .put<RestOtp>(`${this.resourceUrl}/${encodeURIComponent(this.getOtpIdentifier(otp))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(otp: PartialUpdateOtp): Observable<IOtp> {
    const copy = this.convertValueFromClient(otp);
    return this.http
      .patch<RestOtp>(`${this.resourceUrl}/${encodeURIComponent(this.getOtpIdentifier(otp))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IOtp> {
    return this.http.get<RestOtp>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IOtp[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestOtp[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getOtpIdentifier(otp: Pick<IOtp, 'id'>): number {
    return otp.id;
  }

  compareOtp(o1: Pick<IOtp, 'id'> | null, o2: Pick<IOtp, 'id'> | null): boolean {
    return o1 && o2 ? this.getOtpIdentifier(o1) === this.getOtpIdentifier(o2) : o1 === o2;
  }

  addOtpToCollectionIfMissing<Type extends Pick<IOtp, 'id'>>(otpCollection: Type[], ...otpsToCheck: (Type | null | undefined)[]): Type[] {
    const otps: Type[] = otpsToCheck.filter(isPresent);
    if (otps.length > 0) {
      const otpCollectionIdentifiers = otpCollection.map(otpItem => this.getOtpIdentifier(otpItem));
      const otpsToAdd = otps.filter(otpItem => {
        const otpIdentifier = this.getOtpIdentifier(otpItem);
        if (otpCollectionIdentifiers.includes(otpIdentifier)) {
          return false;
        }
        otpCollectionIdentifiers.push(otpIdentifier);
        return true;
      });
      return [...otpsToAdd, ...otpCollection];
    }
    return otpCollection;
  }

  protected convertValueFromClient<T extends IOtp | NewOtp | PartialUpdateOtp>(otp: T): RestOf<T> {
    return {
      ...otp,
      expirationDate: otp.expirationDate?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestOtp): IOtp {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestOtp[]): IOtp[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
