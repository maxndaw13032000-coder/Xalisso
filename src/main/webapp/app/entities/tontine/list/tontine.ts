import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatePipe } from 'app/shared/date';
import { SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { TontineDeleteDialog } from '../delete/tontine-delete-dialog';
import { TontineService } from '../service/tontine.service';
import { ITontine } from '../tontine.model';

@Component({
  selector: 'jhi-tontine',
  templateUrl: './tontine.html',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    FormatMediumDatePipe,
  ],
})
export class Tontine implements OnInit {
  subscription: Subscription | null = null;
  readonly tontines = signal<ITontine[]>([]);

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly tontineService = inject(TontineService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.tontineService.tontinesResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.tontines.set(this.fillComponentAttributesFromResponseBody([...this.tontineService.tontines()]));
    });
  }

  trackId = (item: ITontine): number => this.tontineService.getTontineIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.tontines().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
  }

  delete(tontine: ITontine): void {
    const modalRef = this.modalService.open(TontineDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.tontine = tontine;
    // unsubscribe not needed because closed completes on modal close
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
  }

  load(): void {
    this.queryBackend();
  }

  navigateToWithComponentValues(event: SortState): void {
    this.handleNavigation(event);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
  }

  protected refineData(data: ITontine[]): ITontine[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: ITontine[]): ITontine[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      eagerload: true,
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    this.tontineService.tontinesParams.set(queryObject);
  }

  protected handleNavigation(sortState: SortState): void {
    const queryParamsObj = {
      sort: this.sortService.buildSortParam(sortState),
    };

    this.router.navigate(['./'], {
      relativeTo: this.activatedRoute,
      queryParams: queryParamsObj,
    });
  }
}
