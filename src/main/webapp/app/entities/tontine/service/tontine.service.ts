import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ITontine, NewTontine } from '../tontine.model';

export type PartialUpdateTontine = Partial<ITontine> & Pick<ITontine, 'id'>;

type RestOf<T extends ITontine | NewTontine> = Omit<T, 'startDate' | 'endDate'> & {
  startDate?: string | null;
  endDate?: string | null;
};

export type RestTontine = RestOf<ITontine>;

export type NewRestTontine = RestOf<NewTontine>;

export type PartialUpdateRestTontine = RestOf<PartialUpdateTontine>;

@Injectable()
export class TontinesService {
  readonly tontinesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly tontinesResource = httpResource<RestTontine[]>(() => {
    const params = this.tontinesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of tontine that have been fetched. It is updated when the tontinesResource emits a new value.
   * In case of error while fetching the tontines, the signal is set to an empty array.
   */
  readonly tontines = computed(() =>
    (this.tontinesResource.hasValue() ? this.tontinesResource.value() : []).map(item => this.convertValueFromServer(item)),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/tontines');

  protected convertValueFromServer(restTontine: RestTontine): ITontine {
    return {
      ...restTontine,
      startDate: restTontine.startDate ? dayjs(restTontine.startDate) : undefined,
      endDate: restTontine.endDate ? dayjs(restTontine.endDate) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class TontineService extends TontinesService {
  protected readonly http = inject(HttpClient);

  create(tontine: NewTontine): Observable<ITontine> {
    const copy = this.convertValueFromClient(tontine);
    return this.http.post<RestTontine>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(tontine: ITontine): Observable<ITontine> {
    const copy = this.convertValueFromClient(tontine);
    return this.http
      .put<RestTontine>(`${this.resourceUrl}/${encodeURIComponent(this.getTontineIdentifier(tontine))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(tontine: PartialUpdateTontine): Observable<ITontine> {
    const copy = this.convertValueFromClient(tontine);
    return this.http
      .patch<RestTontine>(`${this.resourceUrl}/${encodeURIComponent(this.getTontineIdentifier(tontine))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<ITontine> {
    return this.http
      .get<RestTontine>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<ITontine[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTontine[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getTontineIdentifier(tontine: Pick<ITontine, 'id'>): number {
    return tontine.id;
  }

  compareTontine(o1: Pick<ITontine, 'id'> | null, o2: Pick<ITontine, 'id'> | null): boolean {
    return o1 && o2 ? this.getTontineIdentifier(o1) === this.getTontineIdentifier(o2) : o1 === o2;
  }

  addTontineToCollectionIfMissing<Type extends Pick<ITontine, 'id'>>(
    tontineCollection: Type[],
    ...tontinesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const tontines: Type[] = tontinesToCheck.filter(isPresent);
    if (tontines.length > 0) {
      const tontineCollectionIdentifiers = tontineCollection.map(tontineItem => this.getTontineIdentifier(tontineItem));
      const tontinesToAdd = tontines.filter(tontineItem => {
        const tontineIdentifier = this.getTontineIdentifier(tontineItem);
        if (tontineCollectionIdentifiers.includes(tontineIdentifier)) {
          return false;
        }
        tontineCollectionIdentifiers.push(tontineIdentifier);
        return true;
      });
      return [...tontinesToAdd, ...tontineCollection];
    }
    return tontineCollection;
  }

  protected convertValueFromClient<T extends ITontine | NewTontine | PartialUpdateTontine>(tontine: T): RestOf<T> {
    return {
      ...tontine,
      startDate: tontine.startDate?.format(DATE_FORMAT) ?? null,
      endDate: tontine.endDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertResponseFromServer(res: RestTontine): ITontine {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestTontine[]): ITontine[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
