import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IPayout, NewPayout } from '../payout.model';

export type PartialUpdatePayout = Partial<IPayout> & Pick<IPayout, 'id'>;

type RestOf<T extends IPayout | NewPayout> = Omit<T, 'createdAt'> & {
  createdAt?: string | null;
};

export type RestPayout = RestOf<IPayout>;

export type NewRestPayout = RestOf<NewPayout>;

export type PartialUpdateRestPayout = RestOf<PartialUpdatePayout>;

@Injectable()
export class PayoutsService {
  readonly payoutsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly payoutsResource = httpResource<RestPayout[]>(() => {
    const params = this.payoutsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of payout that have been fetched. It is updated when the payoutsResource emits a new value.
   * In case of error while fetching the payouts, the signal is set to an empty array.
   */
  readonly payouts = computed(() =>
    (this.payoutsResource.hasValue() ? this.payoutsResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/payouts');

  protected convertValueFromServer(restPayout: RestPayout): IPayout {
    return {
      ...restPayout,
      createdAt: restPayout.createdAt ? dayjs(restPayout.createdAt) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class PayoutService extends PayoutsService {
  protected readonly http = inject(HttpClient);

  create(payout: NewPayout): Observable<IPayout> {
    const copy = this.convertValueFromClient(payout);
    return this.http.post<RestPayout>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(payout: IPayout): Observable<IPayout> {
    const copy = this.convertValueFromClient(payout);
    return this.http
      .put<RestPayout>(`${this.resourceUrl}/${encodeURIComponent(this.getPayoutIdentifier(payout))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(payout: PartialUpdatePayout): Observable<IPayout> {
    const copy = this.convertValueFromClient(payout);
    return this.http
      .patch<RestPayout>(`${this.resourceUrl}/${encodeURIComponent(this.getPayoutIdentifier(payout))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IPayout> {
    return this.http.get<RestPayout>(`${this.resourceUrl}/${encodeURIComponent(id)}`).pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IPayout[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestPayout[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getPayoutIdentifier(payout: Pick<IPayout, 'id'>): number {
    return payout.id;
  }

  comparePayout(o1: Pick<IPayout, 'id'> | null, o2: Pick<IPayout, 'id'> | null): boolean {
    return o1 && o2 ? this.getPayoutIdentifier(o1) === this.getPayoutIdentifier(o2) : o1 === o2;
  }

  addPayoutToCollectionIfMissing<Type extends Pick<IPayout, 'id'>>(
    payoutCollection: Type[],
    ...payoutsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const payouts: Type[] = payoutsToCheck.filter(isPresent);
    if (payouts.length > 0) {
      const payoutCollectionIdentifiers = payoutCollection.map(payoutItem => this.getPayoutIdentifier(payoutItem));
      const payoutsToAdd = payouts.filter(payoutItem => {
        const payoutIdentifier = this.getPayoutIdentifier(payoutItem);
        if (payoutCollectionIdentifiers.includes(payoutIdentifier)) {
          return false;
        }
        payoutCollectionIdentifiers.push(payoutIdentifier);
        return true;
      });
      return [...payoutsToAdd, ...payoutCollection];
    }
    return payoutCollection;
  }

  protected convertValueFromClient<T extends IPayout | NewPayout | PartialUpdatePayout>(payout: T): RestOf<T> {
    return {
      ...payout,
      createdAt: payout.createdAt?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestPayout): IPayout {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestPayout[]): IPayout[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
