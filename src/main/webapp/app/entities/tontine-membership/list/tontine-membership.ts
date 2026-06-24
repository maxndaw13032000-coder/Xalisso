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
import { TontineMembershipDeleteDialog } from '../delete/tontine-membership-delete-dialog';
import { TontineMembershipService } from '../service/tontine-membership.service';
import { ITontineMembership } from '../tontine-membership.model';

@Component({
  selector: 'jhi-tontine-membership',
  templateUrl: './tontine-membership.html',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    FormatMediumDatetimePipe,
  ],
})
export class TontineMembership implements OnInit {
  subscription: Subscription | null = null;
  readonly tontineMemberships = signal<ITontineMembership[]>([]);

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly tontineMembershipService = inject(TontineMembershipService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.tontineMembershipService.tontineMembershipsResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.tontineMemberships.set(this.fillComponentAttributesFromResponseBody([...this.tontineMembershipService.tontineMemberships()]));
    });
  }

  trackId = (item: ITontineMembership): number => this.tontineMembershipService.getTontineMembershipIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.tontineMemberships().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
  }

  delete(tontineMembership: ITontineMembership): void {
    const modalRef = this.modalService.open(TontineMembershipDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.tontineMembership = tontineMembership;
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

  protected refineData(data: ITontineMembership[]): ITontineMembership[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: ITontineMembership[]): ITontineMembership[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    this.tontineMembershipService.tontineMembershipsParams.set(queryObject);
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
