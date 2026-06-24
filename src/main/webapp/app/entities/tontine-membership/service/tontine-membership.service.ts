import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ITontineMembership, NewTontineMembership } from '../tontine-membership.model';

export type PartialUpdateTontineMembership = Partial<ITontineMembership> & Pick<ITontineMembership, 'id'>;

type RestOf<T extends ITontineMembership | NewTontineMembership> = Omit<T, 'joinedAt'> & {
  joinedAt?: string | null;
};

export type RestTontineMembership = RestOf<ITontineMembership>;

export type NewRestTontineMembership = RestOf<NewTontineMembership>;

export type PartialUpdateRestTontineMembership = RestOf<PartialUpdateTontineMembership>;

@Injectable()
export class TontineMembershipsService {
  readonly tontineMembershipsParams = signal<
    Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined
  >(undefined);
  readonly tontineMembershipsResource = httpResource<RestTontineMembership[]>(() => {
    const params = this.tontineMembershipsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of tontineMembership that have been fetched. It is updated when the tontineMembershipsResource emits a new value.
   * In case of error while fetching the tontineMemberships, the signal is set to an empty array.
   */
  readonly tontineMemberships = computed(() =>
    (this.tontineMembershipsResource.hasValue() ? this.tontineMembershipsResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/tontine-memberships');

  protected convertValueFromServer(restTontineMembership: RestTontineMembership): ITontineMembership {
    return {
      ...restTontineMembership,
      joinedAt: restTontineMembership.joinedAt ? dayjs(restTontineMembership.joinedAt) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class TontineMembershipService extends TontineMembershipsService {
  protected readonly http = inject(HttpClient);

  create(tontineMembership: NewTontineMembership): Observable<ITontineMembership> {
    const copy = this.convertValueFromClient(tontineMembership);
    return this.http.post<RestTontineMembership>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(tontineMembership: ITontineMembership): Observable<ITontineMembership> {
    const copy = this.convertValueFromClient(tontineMembership);
    return this.http
      .put<RestTontineMembership>(`${this.resourceUrl}/${encodeURIComponent(this.getTontineMembershipIdentifier(tontineMembership))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(tontineMembership: PartialUpdateTontineMembership): Observable<ITontineMembership> {
    const copy = this.convertValueFromClient(tontineMembership);
    return this.http
      .patch<RestTontineMembership>(
        `${this.resourceUrl}/${encodeURIComponent(this.getTontineMembershipIdentifier(tontineMembership))}`,
        copy,
      )
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ITontineMembership> {
    return this.http
      .get<RestTontineMembership>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ITontineMembership[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTontineMembership[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getTontineMembershipIdentifier(tontineMembership: Pick<ITontineMembership, 'id'>): number {
    return tontineMembership.id;
  }

  compareTontineMembership(o1: Pick<ITontineMembership, 'id'> | null, o2: Pick<ITontineMembership, 'id'> | null): boolean {
    return o1 && o2 ? this.getTontineMembershipIdentifier(o1) === this.getTontineMembershipIdentifier(o2) : o1 === o2;
  }

  addTontineMembershipToCollectionIfMissing<Type extends Pick<ITontineMembership, 'id'>>(
    tontineMembershipCollection: Type[],
    ...tontineMembershipsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const tontineMemberships: Type[] = tontineMembershipsToCheck.filter(isPresent);
    if (tontineMemberships.length > 0) {
      const tontineMembershipCollectionIdentifiers = tontineMembershipCollection.map(tontineMembershipItem =>
        this.getTontineMembershipIdentifier(tontineMembershipItem),
      );
      const tontineMembershipsToAdd = tontineMemberships.filter(tontineMembershipItem => {
        const tontineMembershipIdentifier = this.getTontineMembershipIdentifier(tontineMembershipItem);
        if (tontineMembershipCollectionIdentifiers.includes(tontineMembershipIdentifier)) {
          return false;
        }
        tontineMembershipCollectionIdentifiers.push(tontineMembershipIdentifier);
        return true;
      });
      return [...tontineMembershipsToAdd, ...tontineMembershipCollection];
    }
    return tontineMembershipCollection;
  }

  protected convertValueFromClient<T extends ITontineMembership | NewTontineMembership | PartialUpdateTontineMembership>(
    tontineMembership: T,
  ): RestOf<T> {
    return {
      ...tontineMembership,
      joinedAt: tontineMembership.joinedAt?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestTontineMembership): ITontineMembership {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestTontineMembership[]): ITontineMembership[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
