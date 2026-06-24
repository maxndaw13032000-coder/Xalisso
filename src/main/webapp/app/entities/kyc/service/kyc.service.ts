import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IKyc, NewKyc } from '../kyc.model';

export type PartialUpdateKyc = Partial<IKyc> & Pick<IKyc, 'id'>;

@Injectable()
export class KycsService {
  readonly kycsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(undefined);
  readonly kycsResource = httpResource<IKyc[]>(() => {
    const params = this.kycsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of kyc that have been fetched. It is updated when the kycsResource emits a new value.
   * In case of error while fetching the kycs, the signal is set to an empty array.
   */
  readonly kycs = computed(() => (this.kycsResource.hasValue() ? this.kycsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/kycs');
}

@Injectable({ providedIn: 'root' })
export class KycService extends KycsService {
  protected readonly http = inject(HttpClient);

  create(kyc: NewKyc): Observable<IKyc> {
    return this.http.post<IKyc>(this.resourceUrl, kyc);
  }

  update(kyc: IKyc): Observable<IKyc> {
    return this.http.put<IKyc>(`${this.resourceUrl}/${encodeURIComponent(this.getKycIdentifier(kyc))}`, kyc);
  }

  partialUpdate(kyc: PartialUpdateKyc): Observable<IKyc> {
    return this.http.patch<IKyc>(`${this.resourceUrl}/${encodeURIComponent(this.getKycIdentifier(kyc))}`, kyc);
  }

  find(id: number): Observable<IKyc> {
    return this.http.get<IKyc>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IKyc[]>> {
    const options = createRequestOption(req);
    return this.http.get<IKyc[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getKycIdentifier(kyc: Pick<IKyc, 'id'>): number {
    return kyc.id;
  }

  compareKyc(o1: Pick<IKyc, 'id'> | null, o2: Pick<IKyc, 'id'> | null): boolean {
    return o1 && o2 ? this.getKycIdentifier(o1) === this.getKycIdentifier(o2) : o1 === o2;
  }

  addKycToCollectionIfMissing<Type extends Pick<IKyc, 'id'>>(kycCollection: Type[], ...kycsToCheck: (Type | null | undefined)[]): Type[] {
    const kycs: Type[] = kycsToCheck.filter(isPresent);
    if (kycs.length > 0) {
      const kycCollectionIdentifiers = kycCollection.map(kycItem => this.getKycIdentifier(kycItem));
      const kycsToAdd = kycs.filter(kycItem => {
        const kycIdentifier = this.getKycIdentifier(kycItem);
        if (kycCollectionIdentifiers.includes(kycIdentifier)) {
          return false;
        }
        kycCollectionIdentifiers.push(kycIdentifier);
        return true;
      });
      return [...kycsToAdd, ...kycCollection];
    }
    return kycCollection;
  }
}
