import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { PayoutDeleteDialog } from '../delete/payout-delete-dialog';
import { IPayout } from '../payout.model';
import { PayoutService } from '../service/payout.service';

@Component({
  selector: 'jhi-payout',
  templateUrl: './payout.html',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    FormatMediumDatetimePipe,
  ],
})
export class Payout implements OnInit {
  subscription: Subscription | null = null;
  readonly payouts = signal<IPayout[]>([]);

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly payoutService = inject(PayoutService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.payoutService.payoutsResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.payouts.set(this.fillComponentAttributesFromResponseBody([...this.payoutService.payouts()]));
    });
  }

  trackId = (item: IPayout): number => this.payoutService.getPayoutIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.payouts().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
  }

  delete(payout: IPayout): void {
    const modalRef = this.modalService.open(PayoutDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.payout = payout;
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

  protected refineData(data: IPayout[]): IPayout[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: IPayout[]): IPayout[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    this.payoutService.payoutsParams.set(queryObject);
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
